package q.x.rtx.nx.mq;

import java.io.*;

public class AppendToFile {
	public static void item(String fileName, StringBuilder sb) throws Exception{
		BufferedWriter bw = null;
		bw = new BufferedWriter(new FileWriter(fileName, true));
		bw.append(sb);
		bw.flush();
		bw.close();
	}
} 
