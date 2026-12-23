package rolano.bridge;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.*;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

public final class PaperGenderBridge extends JavaPlugin implements Listener,PluginMessageListener {
    static final String PROFILE_IN="wildfire_gender:send_gender_info";
    static final String PROFILE_OUT="wildfire_gender:sync";
    static final String REQUEST="patpat_fgm_support:request_v1";
    static final String OPT="patpat_fgm_support:opt_v1";
    static final String EFFECT="patpat_fgm_support:effect_v1";
    static final String REDUCED="patpat_fgm_support:reduced_v1";
    private final Set<UUID> optedOut=new HashSet<>();
    private final Map<UUID,Long> profileRate=new HashMap<>(),gestureRate=new HashMap<>();
    private final Map<UUID,byte[]> profiles=new HashMap<>();
    private final Map<UUID,PendingProfile> pendingProfiles=new HashMap<>();
    private static final class PendingProfile {
        byte[] body;
        PendingProfile(byte[] body){this.body=body;}
    }
    private final ExecutorService disk=Executors.newSingleThreadExecutor();
    private Profiles store;
    private NamespacedKey optKey;

    @Override public void onEnable(){
        store=new Profiles(getDataFolder().toPath().resolve("profiles"));
        optKey=NamespacedKey.fromString("patpatfgmbridge:targeted_pats_disabled");
        var messenger=getServer().getMessenger();
        for(String in:List.of(PROFILE_IN,REQUEST,OPT))messenger.registerIncomingPluginChannel(this,in,this);
        for(String out:List.of(PROFILE_OUT,EFFECT,REDUCED))messenger.registerOutgoingPluginChannel(this,out);
        getServer().getPluginManager().registerEvents(this,this);
    }

    @Override public void onDisable(){
        // Preserve the last accepted profile even if the server stops during coalescing.
        for(var entry:pendingProfiles.entrySet())persist(entry.getKey(),entry.getValue().body);
        pendingProfiles.clear();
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
                if(getServer().getPlayer(id)==p&&profiles.putIfAbsent(id,data)==null&&p.getListeningPluginChannels().contains(PROFILE_OUT))sendToViewers(p,data);
            });
        });
        getServer().getScheduler().runTaskLater(this,()->syncViewer(p),10L);
    }

    @EventHandler public void onChannel(PlayerRegisterChannelEvent event){
        if(PROFILE_OUT.equals(event.getChannel()))
            getServer().getScheduler().runTask(this,()->{
                Player p=event.getPlayer();
                syncViewer(p);
                byte[] data=profiles.get(p.getUniqueId());
                if(p.isOnline()&&data!=null&&p.getListeningPluginChannels().contains(PROFILE_OUT))sendToViewers(p,data);
            });
    }

    @EventHandler public void onQuit(PlayerQuitEvent event){
        var id=event.getPlayer().getUniqueId();
        var pending=pendingProfiles.remove(id);
        if(pending!=null)persist(id,pending.body);
        profiles.remove(id);optedOut.remove(id);profileRate.remove(id);gestureRate.remove(id);
    }

    private void syncViewer(Player viewer){
        if(!viewer.isOnline()||!viewer.getListeningPluginChannels().contains(PROFILE_OUT))return;
        for(Player subject:getServer().getOnlinePlayers()){
            byte[] data=profiles.get(subject.getUniqueId());
            if(data!=null&&subject.getListeningPluginChannels().contains(PROFILE_OUT)&&viewer!=subject&&viewer.canSee(subject))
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
            case PROFILE_IN -> {
                if(message.length!=16+Profiles.BODY_BYTES)return;
                var wire=ByteBuffer.wrap(message);
                if(wire.getLong()!=id.getMostSignificantBits()||wire.getLong()!=id.getLeastSignificantBits())return;
                var owned=Arrays.copyOfRange(message,16,message.length);
                if(!sender.getListeningPluginChannels().contains(PROFILE_OUT)||!Profiles.valid(owned))return;
                acceptProfile(sender,owned);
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

    // Coalesce rapid settings changes without losing the final valid update.
    private void acceptProfile(Player sender,byte[] body){
        UUID id=sender.getUniqueId();
        var pending=pendingProfiles.get(id);
        if(pending!=null){pending.body=body;return;}
        if(rate(profileRate,id,150)){applyProfile(sender,body);return;}
        var queued=new PendingProfile(body);
        pendingProfiles.put(id,queued);
        getServer().getScheduler().runTaskLater(this,()->{
            if(!pendingProfiles.remove(id,queued))return;
            profileRate.put(id,System.nanoTime());
            if(sender.isOnline()&&sender.getListeningPluginChannels().contains(PROFILE_OUT))
                applyProfile(sender,queued.body);
            else persist(id,queued.body);
        },3L);
    }

    private void applyProfile(Player sender,byte[] body){
        UUID id=sender.getUniqueId();
        if(Arrays.equals(profiles.put(id,body),body))return;
        persist(id,body);
        sendToViewers(sender,body);
    }

    private void persist(UUID id,byte[] body){
        disk.execute(()->{try{store.write(id,body);}catch(IOException e){logWrite(e);}});
    }

    private void gesture(Player sender,byte[] message){
        if(message.length!=5||(message[4]!=0&&message[4]!=1)||sender.isDead()||sender.getGameMode()==GameMode.SPECTATOR
           ||!sender.getListeningPluginChannels().contains(EFFECT)||!rate(gestureRate,sender.getUniqueId(),200))return;
        int targetId=ByteBuffer.wrap(message).getInt();
        var world=sender.getWorld();
        for(Player subject:world.getPlayers()){
            if(subject.getEntityId()!=targetId)continue;
            var targetUuid=subject.getUniqueId();
            if(subject==sender||subject.isDead()||subject.getGameMode()==GameMode.SPECTATOR||!sender.canSee(subject)
               ||!inReach(sender,subject)||!sender.hasLineOfSight(subject)
               ||!subject.getListeningPluginChannels().contains(PROFILE_OUT)||!Profiles.eligible(profiles.get(targetUuid)))return;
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

    // Match the Fabric 1.20.1 relay: nearest point of the target hitbox.
    private static boolean inReach(Player from,Player to){
        Vector eye=from.getEyeLocation().toVector();
        BoundingBox box=to.getBoundingBox();
        double reach=(from.getGameMode()==GameMode.CREATIVE?6.0:3.0)+0.5;
        Vector nearest=new Vector(clamp(eye.getX(),box.getMinX(),box.getMaxX()),
            clamp(eye.getY(),box.getMinY(),box.getMaxY()),clamp(eye.getZ(),box.getMinZ(),box.getMaxZ()));
        return eye.distanceSquared(nearest)<=reach*reach;
    }

    private static double clamp(double value,double min,double max){
        return Math.max(min,Math.min(max,value));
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
