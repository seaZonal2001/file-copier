import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

class ChunkCopier {
    private static final int MAX_ZERO_PROGRESS = 5;
    private static final int BUFFER_SIZE = 5 * 1024 * 1024;

    /**
     * Copy a region from src to dest starting at position for size bytes.
     * Optimistically tries transferTo first, falls back to blocking copy for remaining bytes.
     *
     * @param src      Source FileChannel (must be open for read)
     * @param dest     Destination FileChannel (must be open for write)
     * @param position Starting position
     * @param size     Number of bytes to copy
     * @throws IOException If fallback copy fails
     */
    static void copy(FileChannel src, FileChannel dest, long position, long size) throws IOException {
        long remaining = size;
        long pos = position;

        // --- Optimistic zero-copy with transferTo ---
        while(remaining > 0) {
            long transferred = src.transferTo(pos, remaining, dest);

            // Update position and remaining even if transferred == 0
            pos += transferred;
            remaining -= transferred;

            // Heuristic: if transferTo makes very small progress, break to fallback
            if(transferred == 0 || transferred < 64 * 1024) {
                break;
            }
        }
        // --- Blocking fallback for any remaining bytes ---
        if(remaining > 0) {
            blockingFallback(src, dest, pos , remaining);
        }
    }

    /**
     * Blocking fallback copy using fixed-size buffer.
     * Fails if zero-progress happens repeatedly.
     *
     * @param src      Source FileChannel
     * @param dest     Destination FileChannel
     * @param position Start position
     * @param size     Number of bytes to copy
     * @throws IOException If zero progress occurs or EOF reached unexpectedly
     */
    private static void blockingFallback(FileChannel src, FileChannel dest, long position , long size) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocateDirect((int)Math.min(BUFFER_SIZE, size));
        long remaining = size;
        long pos = position;

        int zeroProgressCount = 0;
        while(remaining > 0) {
            buffer.clear();
            int bytesRead = src.read(buffer, pos);
            if(bytesRead <= 0) {
                zeroProgressCount++;
                if(zeroProgressCount >= MAX_ZERO_PROGRESS) {
                    throw new IOException("Fallback read made zero progress at position " + pos);
                }
                continue; // retry reading
            }
            
            buffer.flip();

            int bytesWrittenTotal = 0;
            while (buffer.hasRemaining()) {
                int bytesWritten = dest.write(buffer, pos + bytesWrittenTotal);
                if (bytesWritten <= 0) {
                    zeroProgressCount++;
                    if (zeroProgressCount >= MAX_ZERO_PROGRESS) {
                        throw new IOException("Fallback write made zero progress at position " + pos);
                    }
                } else {
                    zeroProgressCount = 0; // reset counter on progress
                    bytesWrittenTotal += bytesWritten;
                }
            }

            pos += bytesRead;
            remaining -= bytesRead;
        }
    }
}