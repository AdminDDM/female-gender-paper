package rolano.bridge;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.UUID;

final class Profiles {
    private static final int MAX_BYTES=256;
    private final Path directory;
    Profiles(Path directory){this.directory=directory;}

    byte[] read(UUID player)throws IOException {
        var path=directory.resolve(player+".bin");
        if(!Files.isRegularFile(path)||Files.size(path)>MAX_BYTES)return null;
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
        return data!=null&&data.length>=2&&data[0]==1&&data[1]==0;
    }

    static boolean valid(byte[] data){
        if(data.length==0||data.length>MAX_BYTES)return false;
        try{
            var b=ByteBuffer.wrap(data);
            if(!bool(b))return !b.hasRemaining();
            int gender=number(b);
            if(gender!=0&&gender!=2)return false;
            range(b,-1,1);range(b,-1,1);range(b,-1,0);range(b,0,0.8f);range(b,0,0.1f);
            if(bool(b)){bool(b);range(b,0,0.5f);range(b,0.25f,1);}
            for(int layer=0;layer<4;layer++){
                int length=number(b),seen=0;
                if(length<0||length>5)return false;
                for(int face=0;face<length;face++){
                    int side=number(b);
                    if(side<0||side>=5||(seen&(1<<side))!=0)return false;
                    seen|=1<<side;
                    for(int i=0;i<4;i++){int coord=number(b);if(coord<-256||coord>256)return false;}
                }
            }
            bool(b);range(b,0.8f,1.2f);bool(b);
            return !b.hasRemaining();
        }catch(RuntimeException e){return false;}
    }

    private static boolean bool(ByteBuffer b){
        int n=b.get()&255;
        if(n>1)throw new IllegalArgumentException();
        return n==1;
    }

    private static void range(ByteBuffer b,float min,float max){
        float f=b.getFloat();
        if(!(f>=min&&f<=max))throw new IllegalArgumentException();
    }

    private static int number(ByteBuffer b){
        int value=0;
        for(int shift=0;shift<=28;shift+=7){
            int octet=b.get()&255;
            if(shift==28&&(octet&0xf0)!=0)throw new IllegalArgumentException();
            value|=(octet&127)<<shift;
            if((octet&128)==0)return value;
        }
        throw new IllegalArgumentException();
    }
}

