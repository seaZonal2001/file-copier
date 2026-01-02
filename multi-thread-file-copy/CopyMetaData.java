import java.io.Serializable;

public class CopyMetaData implements Serializable{
    public long fileSize;
    public int chunkSize;
    public boolean[] completed;
}