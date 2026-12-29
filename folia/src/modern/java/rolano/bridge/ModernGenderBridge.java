package rolano.bridge;
import io.papermc.paper.connection.PaperCommonConnection;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import io.papermc.paper.connection.PlayerConnection;
import io.papermc.paper.event.connection.configuration.AsyncPlayerConnectionConfigureEvent;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import java.util.Map;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.bukkit.event.EventHandler;
public final class ModernGenderBridge extends FoliaGenderBridge {
 private static final String HELLO_IN="female_gender_mod:serverbound/hello",HELLO_OUT="female_gender_mod:clientbound/hello";
 private static final byte[] HELLO={1,2},REGISTER=HELLO_IN.getBytes(StandardCharsets.UTF_8);
 private final Map<PlayerConfigurationConnection,CompletableFuture<Boolean>> hello=new ConcurrentHashMap<>();private Field packetListener;
 @Override public void onEnable(){try{packetListener=PaperCommonConnection.class.getDeclaredField("packetListener");if(!packetListener.trySetAccessible())throw new IllegalAccessException("Paper connection");}catch(ReflectiveOperationException e){getLogger().severe("Unsupported server configuration connection: "+e);getServer().getPluginManager().disablePlugin(this);return;}super.onEnable();}
 @Override public void onDisable(){hello.values().forEach(f->f.complete(false));super.onDisable();}
 @EventHandler public void configure(AsyncPlayerConnectionConfigureEvent event){var connection=event.getConnection();var result=new CompletableFuture<Boolean>();hello.put(connection,result);try{if(!connection.getListeningPluginChannels().contains(HELLO_OUT)){var listener=(ServerCommonPacketListenerImpl)packetListener.get(connection);listener.send(new ClientboundCustomPayloadPacket(new DiscardedPayload(Identifier.parse("minecraft:register"),REGISTER.clone())));long until=System.nanoTime()+TimeUnit.MILLISECONDS.toNanos(550);while(connection.isConnected()&&!connection.getListeningPluginChannels().contains(HELLO_OUT)&&System.nanoTime()<until)Thread.sleep(15);}if(connection.isConnected()&&connection.getListeningPluginChannels().contains(HELLO_OUT)){connection.sendPluginMessage(this,HELLO_OUT,HELLO.clone());result.get(1700,TimeUnit.MILLISECONDS);}}catch(InterruptedException e){Thread.currentThread().interrupt();}catch(TimeoutException ignored){}catch(ReflectiveOperationException|ExecutionException|RuntimeException e){getLogger().fine("Gender configuration handshake not completed: "+e.getMessage());}finally{hello.remove(connection);}}
 @Override public void onPluginMessageReceived(String channel,PlayerConnection connection,byte[] message){if(HELLO_IN.equals(channel)&&connection instanceof PlayerConfigurationConnection configuring){var result=hello.get(configuring);if(result!=null)result.complete(message.length==1&&message[0]==2);return;}super.onPluginMessageReceived(channel,connection,message);}
}
