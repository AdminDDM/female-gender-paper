import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.UUID;
import io.netty.buffer.Unpooled;
import net.minecraft.class_2540;
import com.wildfire.main.networking.PacketSendGenderInfo;
import com.wildfire.main.networking.PacketSync;

public class CodecCheck {
    public static void main(String[] args) {
        UUID id=UUID.fromString("4005d07f-aebe-3e33-995d-5bfe5d5ec7b5");
        for (int gender=0;gender<3;gender++) {
            byte[] expected=ByteBuffer.allocate(49)
                .putLong(id.getMostSignificantBits()).putLong(id.getLeastSignificantBits())
                .put((byte)gender).putFloat(.6f).put((byte)1).put((byte)0).put((byte)1)
                .putFloat(.34f).putFloat(.95f).putFloat(0).putFloat(0).putFloat(0)
                .put((byte)1).putFloat(.05f).array();
            var incoming=new class_2540(Unpooled.wrappedBuffer(expected));
            var original=new PacketSendGenderInfo(incoming);
            if(incoming.readableBytes()!=0)throw new AssertionError("C2S bytes remaining");
            var out=new class_2540(Unpooled.buffer()); original.encode(out);
            byte[] got=new byte[out.readableBytes()];out.readBytes(got);
            if(!Arrays.equals(got,expected))throw new AssertionError("C2S codec mismatch");
            var syncBuf=new class_2540(Unpooled.wrappedBuffer(got));
            var sync=new PacketSync(syncBuf);
            if(syncBuf.readableBytes()!=0)throw new AssertionError("S2C bytes remaining");
            var encoded=new class_2540(Unpooled.buffer());sync.encode(encoded);
            byte[] roundtrip=new byte[encoded.readableBytes()];encoded.readBytes(roundtrip);
            if(!Arrays.equals(roundtrip,expected))throw new AssertionError("S2C mismatch");
            System.out.println("PASS original FGM codec both directions, gender "+gender+", "+got.length+" bytes");
        }
    }
}
