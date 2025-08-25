package q.x.rtx.nx.mq;

import org.apache.commons.io.input.TailerListenerAdapter;
import java.io.File;
import java.io.RandomAccessFile;

public class PipeTailer  implements Runnable {
    Thread me = null;
    String fileName;
    TailerListenerAdapter handler;
    public PipeTailer(TailerListenerAdapter handler, String fileName) throws Exception {
        this.handler = handler;
        this.fileName = fileName;
        File f_pipe = new File(fileName);
        if (!f_pipe.exists())
            throw new Exception("Named pipe: " + fileName + " does not exist");
        if (!f_pipe.isFile()==false)
            throw new Exception(fileName + " is not a pipee");
        me = new Thread(this);
        me.start();
    }
    public void run() {
        try {
            while (!me.isInterrupted()) {
                File f_pipe = new File(fileName);
                RandomAccessFile raf = new RandomAccessFile(f_pipe, "r");
                String line = null;
                for (; ; ) {
                    line = raf.readLine();
                    if (line != null) {
                        handler.handle(line);
                    } else{break;}
                }
            }
        } catch (Exception e){e.printStackTrace();}
    }
    public void stop(){me.interrupt();}
}
