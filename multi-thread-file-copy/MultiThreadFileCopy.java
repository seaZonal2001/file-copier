import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MultiThreadFileCopy {
    public static void copy(Path src, Path dest) throws Exception {
        long size = Files.size(src);
        int chunkSize = adaptiveChunkSize(size);
        int chunks = (int) Math.ceil((double)size/chunkSize);

        CopyMetaData meta = MetaDataManager.load(src, size, chunkSize, chunks);

        ExecutorService pool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

        try (FileChannel srcCh = FileChannel.open(src,StandardOpenOption.READ);
            FileChannel destCh = FileChannel.open(dest, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
                destCh.truncate(size);
                ProgressTracker.start(size);
                for(int i = 0 ; i < chunks ; i++) {
                    if(meta.completed[i]) continue;
                    int idx = i;
                    long pos = (long) i *chunkSize;
                    long len = Math.min(chunkSize, size-pos);

                    pool.submit(() -> {
                        try {
                            ChunkCopier.copy(srcCh, destCh, pos, len);
                            meta.completed[idx] = true;
                            ProgressTracker.copied.addAndGet(len);
                            MetaDataManager.save(dest, meta);
                        } catch (Exception ex) {
                            throw new RuntimeException(ex);
                        }
                    });
                }
                pool.shutdown();
                pool.awaitTermination(1, TimeUnit.HOURS);
            }
            MetaDataManager.cleanup(dest);
            System.out.println("Copy Completed Successfully!");
    }

    static int adaptiveChunkSize(long size) {
        if (size < 100L * 1024 * 1024) return 1 * 1024 * 1024;
        if (size < 1L * 1024 * 1024 * 1024) return 4 * 1024 * 1024;
        return 16 * 1024 * 1024;
    }

    public static void main(String[] args) throws Exception{
        copy(Paths.get("F:\\SDE_2025\\system design practice\\parallel file copy\\resources\\input_buffer.txt"),
         Paths.get("F:\\SDE_2025\\system design practice\\parallel file copy\\resources\\output_buffer.txt"));
    }
}