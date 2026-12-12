package rolano.bridge;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.UUID;

final class Profiles {
    static final int BODY_BYTES=37;
    private final Path directory;
    Profiles(Path directory){this.directory=directory;}

    byte[] read(UUID player)throws IOException {
        var path=directory.resolve(player+".bin");
        if(!Files.isRegularFile(path)||Files.size(path)!=BODY_BYTES)return null;
        var data=Files.readAllBytes(path);
        return valid(data)?data:null;
    }

    void write(UUID player,byte[] data)throws IOException {
        Files.createDirectories(directory);
        var file=directory.resolve(player+".bin");
        var tmp=Files.createTempFile(directory,player+"-",".tmp");
        try {
            Files.write(tmp,data);
            try { Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING); }
            catch(AtomicMoveNotSupportedException ignored){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
        } finally {Files.deleteIfExists(tmp);}
    }

    byte[] wire(UUID player,byte[] body){
        return ByteBuffer.allocate(16+body.length).putLong(player.getMostSignificantBits())
            .putLong(player.getLeastSignificantBits()).put(body).array();
    }

    static boolean female(byte[] data){
        return data!=null&&data.length==BODY_BYTES&&data[0]==0;
    }

    static boolean valid(byte[] data){
        if(data.length!=BODY_BYTES)return false;
        try{
            var b=ByteBuffer.wrap(data);
            int gender=b.get()&255;
            if(gender>2)return false;
            decimal(b);
            bool(b);
            decimal(b);
            bool(b);bool(b);
            decimal(b);decimal(b);
            decimal(b);decimal(b);decimal(b);
            bool(b);decimal(b);
            return !b.hasRemaining();
        }catch(IllegalArgumentException e){return false;}
    }

    private static void bool(ByteBuffer b){
        if((b.get()&255)>1)throw new IllegalArgumentException();
    }

    private static void decimal(ByteBuffer b){
        float f=b.getFloat();
        if(!Float.isFinite(f)||Math.abs(f)>16)throw new IllegalArgumentException();
    }
}
