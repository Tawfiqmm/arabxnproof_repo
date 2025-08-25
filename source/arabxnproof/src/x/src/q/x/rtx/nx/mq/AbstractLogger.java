package q.x.rtx.nx.mq;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentLinkedQueue;

public abstract class AbstractLogger implements Runnable {
	public int LOG_INTERVAL = 60000;
	ConcurrentLinkedQueue<LogObject> queue = new ConcurrentLinkedQueue<LogObject>();
	Thread me;
	Map mapper = new HashMap();
	Set<List> setOfLists = new HashSet();
	public AbstractLogger(int interval) {
		LOG_INTERVAL = interval;
		me = new Thread(this);
		me.start();
	}
	public void run() {
		long time = System.currentTimeMillis() + LOG_INTERVAL;
		while (true) {
			if (System.currentTimeMillis() > time) {
				time = System.currentTimeMillis() + LOG_INTERVAL;
				hammerTime();
			}
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}
	public void hammerTime() {
		Set<Entry> entries = mapper.entrySet();
		for (Entry e : entries) {
			String name = (String) e.getKey();
			List<String> values = (List) e.getValue();
			execute(name, values);
			values.clear();
		}
		LogObject o = null;
		while((o = queue.poll()) != null) {
			List list = (List) mapper.get(o.name);
			if (list == null) {
				list = new ArrayList<String>();
				mapper.put(o.name, list);
			}
			list.add(o.content);
		}
		try {
			Thread.sleep(1);
		} catch (InterruptedException e){e.printStackTrace();}
	}
	public void offer(LogObject offering){queue.offer(offering);}
	public abstract void execute(String name, List<String> values);
}
