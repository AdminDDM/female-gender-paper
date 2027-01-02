package rolano.bridge;
import io.papermc.paper.event.player.PlayerTrackEntityEvent;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.*;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

public class FoliaGenderBridge extends JavaPlugin implements Listener,PluginMessageListener {
 static final String REQUEST="patpat_fgm_support:request_v1",OPT="patpat_fgm_support:opt_v1",EFFECT="patpat_fgm_support:effect_v1",REDUCED="patpat_fgm_support:reduced_v1";
 private final ConcurrentMap<UUID,Session> sessions=new ConcurrentHashMap<>();
 private final ExecutorService disk=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"FemaleGenderPaper-profile-io");t.setDaemon(true);return t;});
 private volatile boolean stopping;private boolean folia,legacyMigration;protected ProfileCodec codec;
 private ProfileStore store;private NamespacedKey optKey;private Attribute reachAttribute;
 private static final class Session {
  final UUID id;final Player player;volatile byte[] profile,pending;boolean optedOut;long lastProfile,lastGesture;
  final Set<Session> localPeers=Collections.newSetFromMap(new IdentityHashMap<>());
  Session(Player p){player=p;id=p.getUniqueId();}
 }
 @Override public void onEnable(){
  codec=ProfileCodec.forVersion(getServer().getMinecraftVersion());legacyMigration=getServer().getMinecraftVersion().equals("1.19.4");
  try{Class.forName("io.papermc.paper.threadedregions.RegionizedServer");folia=true;}catch(ClassNotFoundException ignored){}
  try{reachAttribute=(Attribute)Attribute.class.getField("ENTITY_INTERACTION_RANGE").get(null);}catch(ReflectiveOperationException ignored){}
  store=new ProfileStore(getDataFolder().toPath().resolve("profiles"),codec);
  optKey=NamespacedKey.fromString("patpatfgmbridge:targeted_pats_disabled");
  var m=getServer().getMessenger();for(String c:List.of(codec.profileIn(),REQUEST,OPT))m.registerIncomingPluginChannel(this,c,this);for(String c:List.of(codec.profileOut(),EFFECT,REDUCED))m.registerOutgoingPluginChannel(this,c);
  if(codec.helloIn()!=null){m.registerIncomingPluginChannel(this,codec.helloIn(),this);m.registerOutgoingPluginChannel(this,codec.helloOut());}
  getServer().getPluginManager().registerEvents(this,this);
  getLogger().info("FGM protocol "+codec+"; "+(folia?"Folia region scheduling":"Paper main-thread scheduling"));
 }
 @Override public void onDisable(){stopping=true;for(Session s:sessions.values())if(s.pending!=null)persist(s.id,s.pending);sessions.clear();disk.shutdown();try{if(!disk.awaitTermination(4,TimeUnit.SECONDS))getLogger().warning("Pending profile writes have not all finished.");}catch(InterruptedException e){Thread.currentThread().interrupt();}}
 private boolean owned(Player p){return !folia?Bukkit.isPrimaryThread():Bukkit.isOwnedByCurrentRegion(p);}
 private boolean current(Session s){return !stopping&&sessions.get(s.id)==s;}
 private Session session(Player p){Session s=sessions.get(p.getUniqueId());return s!=null&&s.player==p?s:null;}
 private void later(Player p,long ticks,Runnable task){if(stopping||!isEnabled())return;Runnable guarded=()->{if(!stopping&&p.isOnline())task.run();};if(folia)p.getScheduler().runDelayed(this,ignored->guarded.run(),null,Math.max(1,ticks));else getServer().getScheduler().runTaskLater(this,guarded,Math.max(1,ticks));}
 @EventHandler public void onJoin(PlayerJoinEvent e){Player p=e.getPlayer();Session s=new Session(p);s.optedOut=p.getPersistentDataContainer().has(optKey,PersistentDataType.BYTE);sessions.put(s.id,s);submit(()->{byte[] data;try{data=store.read(s.id);}catch(IOException ex){logWrite(ex);return;}if(data!=null)later(p,1,()->{if(current(s)&&s.profile==null&&s.pending==null){s.profile=data;broadcast(s);}});});later(p,10,()->{if(current(s))syncViewer(s);});if(folia&&legacyMigration)trackPosition(s);}
 @EventHandler public void onQuit(PlayerQuitEvent e){Session s=session(e.getPlayer());if(s==null)return;if(s.pending!=null){persist(s.id,s.pending);s.pending=null;}sessions.remove(s.id,s);}
 @EventHandler public void onChannel(PlayerRegisterChannelEvent e){if(!codec.profileOut().equals(e.getChannel()))return;Player p=e.getPlayer();later(p,1,()->{Session s=session(p);if(s!=null){syncViewer(s);broadcast(s);}});}
 // Never dereference a player in another Folia region. On approach/visibility changes, deliver the
 // latest immutable profile via a tracking/show event on the viewer's owning tick thread.
 @EventHandler(priority=EventPriority.MONITOR,ignoreCancelled=true) public void track(PlayerTrackEntityEvent e){if(folia&&e.getEntity() instanceof Player p)refresh(e.getPlayer(),p);}
 @EventHandler(priority=EventPriority.MONITOR) public void show(PlayerShowEntityEvent e){if(folia&&e.getEntity() instanceof Player p)refresh(e.getPlayer(),p);}
 private void refresh(Player viewer,Player subject){refresh(viewer,subject,1,3);}
 private void refresh(Player viewer,Player subject,long ticks,int retries){later(viewer,ticks,()->{Session a=session(viewer),b=session(subject);if(a==null||b==null)return;if(owned(subject))sendProfile(a,b);else if(retries>0)refresh(viewer,subject,5,retries-1);});}
 // Early Folia 1.19.4 may omit tracking callbacks during asynchronous cross-region
 // teleports. On each player's owning scheduler, reconcile only changes in local/visible
 // peers once per second; a successful normal send also records that peer to avoid duplicates.
 private void trackPosition(Session s){later(s.player,20,()->{if(!current(s))return;Player p=s.player;
  s.localPeers.removeIf(peer->!current(peer)||!owned(peer.player)||!p.canSee(peer.player));
  for(Session peer:sessions.values())if(peer!=s&&!s.localPeers.contains(peer)&&owned(peer.player))sendProfile(s,peer);
  trackPosition(s);});}
 private void syncViewer(Session viewer){if(!current(viewer)||!viewer.player.getListeningPluginChannels().contains(codec.profileOut()))return;for(Session s:sessions.values())sendProfile(viewer,s);}
 private void broadcast(Session subject){if(!current(subject)||subject.profile==null||!subject.player.getListeningPluginChannels().contains(codec.profileOut()))return;for(Session viewer:sessions.values())sendProfile(viewer,subject);}
 private void sendProfile(Session viewer,Session subject){if(viewer==subject||!current(viewer)||!current(subject)||!owned(viewer.player)||!owned(subject.player))return;byte[] data=subject.profile;if(data!=null&&subject.player.getListeningPluginChannels().contains(codec.profileOut())&&viewer.player.getListeningPluginChannels().contains(codec.profileOut())&&viewer.player.canSee(subject.player)){viewer.player.sendPluginMessage(this,codec.profileOut(),codec.wire(subject.id,data));if(folia&&legacyMigration)viewer.localPeers.add(subject);}}
 @Override public void onPluginMessageReceived(String channel,Player sender,byte[] msg){if(stopping||msg.length>512)return;if(!owned(sender)){byte[] copy=msg.clone();later(sender,1,()->handle(channel,sender,copy));return;}handle(channel,sender,msg);}
 private void handle(String channel,Player sender,byte[] msg){if(stopping||!sender.isOnline())return;Session s=session(sender);if(s==null||!current(s))return;
  if(channel.equals(codec.profileIn())){if(!sender.getListeningPluginChannels().contains(codec.profileOut()))return;byte[] body=codec.decode(s.id,msg);if(body!=null)accept(s,body);}
  else if(channel.equals(OPT)){if(msg.length!=1||(msg[0]!=0&&msg[0]!=1)||!sender.getListeningPluginChannels().contains(EFFECT))return;boolean disabled=msg[0]==0;if(disabled==s.optedOut)return;s.optedOut=disabled;if(disabled)sender.getPersistentDataContainer().set(optKey,PersistentDataType.BYTE,(byte)1);else sender.getPersistentDataContainer().remove(optKey);}
  else if(channel.equals(REQUEST))gesture(s,msg);
  else if(codec==ProfileCodec.VARIABLE&&channel.equals(codec.helloIn())&&msg.length==1&&msg[0]==1&&sender.getListeningPluginChannels().contains(codec.helloOut()))sender.sendPluginMessage(this,codec.helloOut(),new byte[]{1});
 }
 // Preserve the most recent valid setting even if the player disconnects during coalescing.
 private void accept(Session s,byte[] body){if(s.pending!=null){s.pending=body;return;}long now=System.nanoTime();if(s.lastProfile==0||now-s.lastProfile>=TimeUnit.MILLISECONDS.toNanos(150)){apply(s,body);return;}s.pending=body;later(s.player,3,()->{if(!current(s)||s.pending==null)return;byte[] latest=s.pending;s.pending=null;apply(s,latest);});}
 private void apply(Session s,byte[] body){s.lastProfile=System.nanoTime();if(Arrays.equals(s.profile,body))return;s.profile=body;persist(s.id,body);broadcast(s);}
 private void gesture(Session actor,byte[] msg){Player sender=actor.player;if(msg.length!=5||(msg[4]!=0&&msg[4]!=1)||sender.isDead()||sender.getGameMode()==GameMode.SPECTATOR||!sender.getListeningPluginChannels().contains(EFFECT))return;long now=System.nanoTime(),delay=TimeUnit.MILLISECONDS.toNanos((codec==ProfileCodec.LEGACY||codec==ProfileCodec.LEGACY_18)?200:180);if(actor.lastGesture!=0&&now-actor.lastGesture<delay)return;actor.lastGesture=now;int id=ByteBuffer.wrap(msg).getInt();
  for(Session s:sessions.values()){Player subject=s.player;if(s==actor||!current(s)||!owned(subject)||subject.getEntityId()!=id)continue;
   if(subject.isDead()||subject.getGameMode()==GameMode.SPECTATOR||sender.getWorld()!=subject.getWorld()||!sender.canSee(subject)||!inReach(sender,subject)||!sender.hasLineOfSight(subject)||!subject.getListeningPluginChannels().contains(codec.profileOut())||!codec.eligible(s.profile))return;
   if(s.optedOut){if(sender.getListeningPluginChannels().contains(REDUCED))sender.sendPluginMessage(this,REDUCED,ByteBuffer.allocate(4).putInt(id).array());return;}
   var location=subject.getLocation();for(Session v:sessions.values()){Player p=v.player;if(!current(v)||!owned(p)||p.getWorld()!=location.getWorld())continue;if(p.getLocation().distanceSquared(location)<=48*48&&p.canSee(subject)&&p.canSee(sender)&&p.getListeningPluginChannels().contains(EFFECT))p.sendPluginMessage(this,EFFECT,msg);}return;
  }
 }
 private boolean inReach(Player from,Player to){if(codec!=ProfileCodec.LEGACY&&codec!=ProfileCodec.LEGACY_18){var a=reachAttribute==null?null:from.getAttribute(reachAttribute);double reach=a==null?3.5:Math.min(8,a.getValue()+0.75);return from.getLocation().distanceSquared(to.getLocation())<=reach*reach;}Vector eye=from.getEyeLocation().toVector();BoundingBox b=to.getBoundingBox();double reach=(from.getGameMode()==GameMode.CREATIVE?6.0:3.0)+0.5;Vector nearest=new Vector(clamp(eye.getX(),b.getMinX(),b.getMaxX()),clamp(eye.getY(),b.getMinY(),b.getMaxY()),clamp(eye.getZ(),b.getMinZ(),b.getMaxZ()));return eye.distanceSquared(nearest)<=reach*reach;}
 private static double clamp(double value,double min,double max){return Math.max(min,Math.min(max,value));}
 private void submit(Runnable r){try{disk.execute(r);}catch(RejectedExecutionException e){if(!disk.isShutdown())throw e;}}
 private void persist(UUID id,byte[] b){submit(()->{try{store.write(id,b);}catch(IOException e){logWrite(e);}});}
 private void logWrite(IOException e){getLogger().warning("Could not access a gender profile: "+e.getMessage());}
}
