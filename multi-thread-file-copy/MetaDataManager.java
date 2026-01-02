import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

class MetaDataManager {
    static Path meta(Path dest) {
        return Paths.get(dest + ".meta");
    }

    static CopyMetaData load(Path dest, long fileSize, int chunkSize, int chunks) throws Exception{
        Path meta = meta(dest);
        if(!Files.exists(meta)) {
            CopyMetaData m = new CopyMetaData();
            m.fileSize = fileSize;
            m.chunkSize = chunkSize;
            m.completed = new boolean[chunks];
            return m;
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(meta))) {
            return (CopyMetaData)ois.readObject();
        }
    }

    static synchronized void save(Path dest, CopyMetaData meta)  throws Exception{
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(meta(dest)))) {
            oos.writeObject(meta);
        }
    }

    static void cleanup(Path dest) throws Exception{
        Files.deleteIfExists(meta(dest));
    }
}