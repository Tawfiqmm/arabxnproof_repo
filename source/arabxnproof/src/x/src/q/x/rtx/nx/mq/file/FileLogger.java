package q.x.rtx.nx.mq;

import java.util.List;

public class FileLogger extends AbstractLogger {
	public FileLogger(int interval){super(interval);}
	public void execute(String name, List<String> values) {
		StringBuilder sb = new StringBuilder();
		for (String contents : values) {
			sb.append(contents);
			sb.append("\n");
		}
		if (sb.length() > 0)
			try {
				AppendToFile.item(MSubscriber.logDir + "/" + name, sb);
			} catch (Exception e1){e1.printStackTrace();
			}
	}
}
