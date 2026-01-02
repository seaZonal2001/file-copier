import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

class ChunkCopier {
    static void copy(FileChannel src, FileChannel dest, long position, long size) throws IOException {
        long transferred = src.transferTo(position, size, dest);
        if(transferred < size) {
            asyncFallback(src, dest, position + transferred , size - transferred);
        }
    }

    private static void asyncFallback(FileChannel src, FileChannel dest, long position , long size) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocateDirect((int)size);
        src.read(buffer, position);
        buffer.flip();
        dest.write(buffer, position);
    }
}