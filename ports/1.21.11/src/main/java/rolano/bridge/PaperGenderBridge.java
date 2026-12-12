package rolano.bridge;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.*;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

public final class PaperGenderBridge extends JavaPlugin implements Listener,PluginMessageListener {
    static final String HELLO_IN="wildfire_gender:serverbound/hello";
    static final String HELLO_OUT="wildfire_gender:clientbound/hello";
    static final String PROFILE_IN="wildfire_gender:send_gender_info";
    static final String PROFILE_OUT="wildfire_gender:sync";
    static final String REQUEST="patpat_fgm_support:request_v1";
    static final String OPT="patpat_fgm_support:opt_v1";
    static final String EFFECT="patpat_fgm_support:effect_v1";
    static final String REDUCED="patpat_fgm_support:reduced_v1";
    static final byte[] HELLO={1};
    private final Set<UUID> optedOut=new HashSet<>();
    private final Map<UUID,Long> profileRate=new HashMap<>(),gestureRate=new HashMap<>();
    private final Map<UUID,byte[]> profiles=new HashMap<>();
    private final ExecutorService disk=Executors.newSingleThreadExecutor();
    private Profiles store;
    private NamespacedKey optKey;

    @Override public void onEnable(){
        store=new Profiles(getDataFolder().toPath().resolve("profiles"));
        optKey=NamespacedKey.fromString("patpatfgmbridge:targeted_pats_disabled");
        var messenger=getServer().getMessenger();
        for(String in:List.of(HELLO_IN,PROFILE_IN,REQUEST,OPT))messenger.registerIncomingPluginChannel(this,in,this);
        for(String out:List.of(HELLO_OUT,PROFILE_OUT,EFFECT,REDUCED))messenger.registerOutgoingPluginChannel(this,out);
        getServer().getPluginManager().registerEvents(this,this);
    }

    @Override public void onDisable(){
        disk.shutdown();
        try{if(!disk.awaitTermination(4,TimeUnit.SECONDS))getLogger().warning("Pending profile writes have not all finished.");}
        catch(InterruptedException e){Thread.currentThread().interrupt();}
    }

    @EventHandler public void onJoin(PlayerJoinEvent event){
        var p=event.getPlayer();
        if(p.getPersistentDataContainer().has(optKey,PersistentDataType.BYTE))optedOut.add(p.getUniqueId());
        var id=p.getUniqueId();
        disk.execute(()->{
            byte[] data;
            try{data=store.read(id);}catch(IOException e){logWrite(e);return;}
            if(data!=null) getServer().getScheduler().runTask(this,()->{
                if(p.isOnline()&&profiles.putIfAbsent(id,data)==null)sendToViewers(p,data);
            });
        });
        getServer().getScheduler().runTaskLater(this,()->syncViewer(p),10L);
    }

    @EventHandler public void onChannel(PlayerRegisterChannelEvent event){
        if(PROFILE_OUT.equals(event.getChannel()))
            getServer().getScheduler().runTask(this,()->syncViewer(event.getPlayer()));
    }

    @EventHandler public void onQuit(PlayerQuitEvent event){
        var id=event.getPlayer().getUniqueId();
        profiles.remove(id);optedOut.remove(id);profileRate.remove(id);gestureRate.remove(id);
    }

    private void syncViewer(Player viewer){
        if(!viewer.isOnline()||!viewer.getListeningPluginChannels().contains(PROFILE_OUT))return;
        for(Player subject:getServer().getOnlinePlayers()){
            byte[] data=profiles.get(subject.getUniqueId());
            if(data!=null&&viewer!=subject&&viewer.canSee(subject))
                viewer.sendPluginMessage(this,PROFILE_OUT,store.wire(subject.getUniqueId(),data));
        }
    }

    private void sendToViewers(Player subject,byte[] data){
        byte[] wire=store.wire(subject.getUniqueId(),data);
        for(Player viewer:getServer().getOnlinePlayers())
            if(viewer!=subject&&viewer.canSee(subject)&&viewer.getListeningPluginChannels().contains(PROFILE_OUT))
                viewer.sendPluginMessage(this,PROFILE_OUT,wire);
    }

    @Override public void onPluginMessageReceived(String channel,Player sender,byte[] message){
        if(!sender.isOnline())return;
        UUID id=sender.getUniqueId();
        switch(channel){
            case HELLO_IN -> {
                if(message.length==1&&message[0]==1&&sender.getListeningPluginChannels().contains(HELLO_OUT))
                    sender.sendPluginMessage(this,HELLO_OUT,HELLO.clone());
            }
            case PROFILE_IN -> {
                if(message.length<=16||message.length>16+Profiles.MAX_BYTES||!rate(profileRate,id,150)||!sender.getListeningPluginChannels().contains(PROFILE_OUT))return;
                var owned=Arrays.copyOfRange(message,16,message.length);
                if(!Profiles.valid(owned))return;
                if(Arrays.equals(profiles.put(id,owned),owned))return;
                disk.execute(()->{try{store.write(id,owned);}catch(IOException e){logWrite(e);}});
                sendToViewers(sender,owned);
            }
            case OPT -> {
                if(message.length!=1||(message[0]!=0&&message[0]!=1)||!sender.getListeningPluginChannels().contains(EFFECT))return;
                if(message[0]==0&&optedOut.add(id))sender.getPersistentDataContainer().set(optKey,PersistentDataType.BYTE,(byte)1);
                if(message[0]==1&&optedOut.remove(id))sender.getPersistentDataContainer().remove(optKey);
            }
            case REQUEST -> gesture(sender,message);
            default -> {}
        }
    }

    private void gesture(Player sender,byte[] message){
        if(message.length!=5||(message[4]!=0&&message[4]!=1)||sender.isDead()||sender.getGameMode()==GameMode.SPECTATOR
           ||!sender.getListeningPluginChannels().contains(EFFECT)||!rate(gestureRate,sender.getUniqueId(),180))return;
        int targetId=ByteBuffer.wrap(message).getInt();
        var world=sender.getWorld();
        for(Player subject:world.getPlayers()){
            if(subject.getEntityId()!=targetId)continue;
            var targetUuid=subject.getUniqueId();
            var reachAttribute=sender.getAttribute(Attribute.ENTITY_INTERACTION_RANGE);
            double reach=reachAttribute==null?3.5:Math.min(8,reachAttribute.getValue()+0.75);
            if(subject==sender||subject.isDead()||subject.getGameMode()==GameMode.SPECTATOR||!sender.canSee(subject)
               ||sender.getLocation().distanceSquared(subject.getLocation())>reach*reach||!sender.hasLineOfSight(subject)
               ||!Profiles.female(profiles.get(targetUuid)))return;
            if(optedOut.contains(targetUuid)){
                if(sender.getListeningPluginChannels().contains(REDUCED))
                    sender.sendPluginMessage(this,REDUCED,ByteBuffer.allocate(4).putInt(targetId).array());
                return;
            }
            for(Player viewer:world.getPlayers()){
                if(viewer.getLocation().distanceSquared(subject.getLocation())<=48*48&&viewer.canSee(subject)
                   &&viewer.canSee(sender)&&viewer.getListeningPluginChannels().contains(EFFECT))
                    viewer.sendPluginMessage(this,EFFECT,message);
            }
            return;
        }
    }

    private static boolean rate(Map<UUID,Long> last,UUID id,long millis){
        long now=System.nanoTime();
        Long old=last.get(id);
        if(old!=null&&now-old<TimeUnit.MILLISECONDS.toNanos(millis))return false;
        last.put(id,now);
        return true;
    }

    private void logWrite(IOException e){getLogger().warning("Could not access a gender profile: "+e.getMessage());}
}
