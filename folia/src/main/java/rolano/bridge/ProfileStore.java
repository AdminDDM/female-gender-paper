package rolano.bridge;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;
final class ProfileStore {
 private final Path directory;private final ProfileCodec codec;
 ProfileStore(Path path,ProfileCodec codec){directory=path;this.codec=codec;}
 byte[] read(UUID id)throws IOException{var path=directory.resolve(id+".bin");if(!Files.isRegularFile(path)||Files.size(path)>256)return null;var b=Files.readAllBytes(path);return codec.valid(b)?b:null;}
 void write(UUID id,byte[] b)throws IOException{Files.createDirectories(directory);var path=directory.resolve(id+".bin");var tmp=Files.createTempFile(directory,id+"-",".tmp");try{Files.write(tmp,b);try{Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException ignored){Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);}}finally{Files.deleteIfExists(tmp);}}
}
