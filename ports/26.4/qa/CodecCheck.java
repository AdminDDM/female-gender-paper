package rolano.bridge;
import com.wildfire.common.entities.avatars.AvatarConfig;
import com.wildfire.common.networking.packets.sync.*;
import com.wildfire.api.Gender;
import io.netty.buffer.Unpooled;
import java.util.HexFormat;
public class CodecCheck {
 public static void main(String[] args) throws Exception {Class.forName("com.wildfire.common.WildfireGender");
  net.minecraft.SharedConstants.tryDetectVersion();
  for(var gender:Gender.values()){
   var a=AvatarConfig.createDefault();a.gender.update(gender);
   var b=Unpooled.buffer();ServerboundSyncPacket.STREAM_CODEC.encode(b,new ServerboundSyncPacket(a));
   byte[] bytes=new byte[b.readableBytes()];b.readBytes(bytes);
   System.out.println(gender+" "+HexFormat.of().formatHex(bytes)+" valid="+Profiles.valid(bytes));
   if(!Profiles.valid(bytes))throw new AssertionError(gender);
   var encoded=Unpooled.wrappedBuffer(new Profiles(java.nio.file.Path.of(".")).wire(new java.util.UUID(1,2),bytes));
   System.out.println("decoded="+ClientboundSyncPacket.STREAM_CODEC.decode(encoded)+" remaining="+encoded.readableBytes());
   if(encoded.isReadable())throw new AssertionError("trailing bytes");
  }
 }
}
