package q.x.rtx.nx.mq;

import java.util.*;
import org.zeromq.ZMQ.Context;

public class MSubscriber implements Runnable, EventIF, SubscriberIF{
	Thread me = null;
	Context context = null;
	volatile List<Subscriber> workers = new ArrayList<Subscriber>();
	public EventIF handler = null;
	String topic;
	public static String logDir;
	public MSubscriber(EventIF handler, String address, String topic) throws Exception {
		this.topic = topic;
		this.handler = handler;
		if (address.contains("kafka://")==false) {
			Subscriber w = new Subscriber(this,address);
			w.subscribe(topic);
			workers.add(w);
			return;
		} else {
			KafkaConfig c = new KafkaConfig(address);
			Subscriber w = new Subscriber(this, c.getProperties(), c.getTopic());
			workers.add(w);
		}
		me = new Thread(this);
		me.start();
	}
	public void subscribe(String topic) {
		for (Subscriber w : workers) {
			w.subscribe(topic);
		}
	}
	@Override
	public void run() {
		try {
			while (!me.isInterrupted()) {
				Thread.sleep(1);
			}

		} catch (Exception e){e.printStackTrace();}
	}

	public void handleMessage(String key, String message) {
		if (key.equals(topic)==false)
			return;
		if (message != null && message.contains("rtb.jmq.Ping\"}"))
			return;
		if (handler != null)
			handler.handleMessage(key, message);
	}

	public void close() {
		shutdown();
	}

	public void shutdown() {
		for (Subscriber w : workers) {
			w.shutdown();
		}
		me.interrupt();
		if (handler != null)
			handler.shutdown();
	}
}
