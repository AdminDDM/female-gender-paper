package rolano.bridge;
import com.wildfire.common.entities.avatars.AvatarConfig;
import com.wildfire.common.networking.packets.sync.*;
import com.wildfire.api.Gender;
import io.netty.buffer.Unpooled;
import java.util.HexFormat;
import java.util.UUID;
/** Exercise the real published FGM codec rather than reproducing it in Java. */
public class CodecCheck26 {
 public static void main(String[] args) throws Exception {
  Class.forName("com.wildfire.common.WildfireGender");
  net.minecraft.SharedConstants.tryDetectVersion();
  var codec=ProfileCodec.MODERN;var id=new UUID(1,2);
  for(var gender:Gender.values()){
   var avatar=AvatarConfig.createDefault();avatar.gender.update(gender);
   var b=Unpooled.buffer();ServerboundSyncPacket.STREAM_CODEC.encode(b,new ServerboundSyncPacket(avatar));
   byte[] bytes=new byte[b.readableBytes()];b.readBytes(bytes);
   byte[] validated=codec.decode(id,bytes);
   if(validated==null||!java.util.Arrays.equals(bytes,validated))throw new AssertionError(gender);
   var outbound=Unpooled.wrappedBuffer(codec.wire(id,validated));
   var decoded=ClientboundSyncPacket.STREAM_CODEC.decode(outbound);
   if(outbound.isReadable())throw new AssertionError("trailing bytes");
   System.out.println("PASS "+gender+" "+HexFormat.of().formatHex(bytes)+" decoded="+decoded+" remaining="+outbound.readableBytes());
  }
 }
}
