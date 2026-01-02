import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class SingleThreadFileCopy {

    private static final boolean TRUE = true;
    private static final boolean FALSE = false;
    
    private static boolean copyFileUsingStreams(String source, String destination) {
        try (InputStream in = new FileInputStream(source); OutputStream os = new FileOutputStream(destination)) {
            byte[] buffer = new byte[8*1024]; // 8KB buffer
            int bytesRead;

            while((bytesRead = in.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            return TRUE;
        } catch (Exception ex) {
            ex.printStackTrace();
            return FALSE;
        }
    }

    private static boolean copyFileUsingNIO(String source, String destination) {
        try {
            Files.copy(Path.of(source), Path.of(destination), StandardCopyOption.REPLACE_EXISTING);
            return TRUE;
        } catch (Exception ex) {
            ex.printStackTrace();
            return FALSE;
        }
    }

    private static boolean copyFileUsingNIOChannel(String source, String destination) {
        try (FileInputStream fis = new FileInputStream(source); FileOutputStream fos = new FileOutputStream(destination);
            FileChannel src = fis.getChannel(); FileChannel dest = fos.getChannel()) {
            long size = src.size();
            long position = 0;

            while(position < size) {
                position += src.transferTo(position, size-position, dest);
            }
            return TRUE;
        } catch (Exception ex) {
            ex.printStackTrace();
            return FALSE;
        }
    }

    private static void printResponse(boolean response) {
        if(response) {
            System.out.println("File Copy Successful.");
        } else {
            System.out.println("File Copy Failed.");
        }
    }

    public static void main(String[] args) {
        System.out.println("File Copy Started Using Streams");
        printResponse(copyFileUsingStreams("resources\\input_buffer.txt", "resources\\output_buffer.txt"));
        System.out.println("File Copy Started Using NIO");
        printResponse(copyFileUsingNIO("resources\\input_buffer.txt", "resources\\output_buffer.txt"));
        System.out.println("File Copy Started Using NIO Channel");
        printResponse(copyFileUsingNIOChannel("resources\\input_buffer.txt", "resources\\output_buffer.txt"));
    }
}