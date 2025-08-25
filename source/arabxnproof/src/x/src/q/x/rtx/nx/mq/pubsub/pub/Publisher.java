package q.x.rtx.nx.mq;

import org.zeromq.ZMQ;
import org.zeromq.ZMQ.Context;
import org.zeromq.ZMQ.Socket;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Publisher {
	Socket publisher = null;
	Context context = JMQContext.getInstance();
	boolean running = false;
	String topicName = null;
	ObjectMapper mapper = new ObjectMapper();
	public static void main(String[] args) throws Exception {
		Publisher s = new Publisher("tcp://*:5570", "test");
		for (int i = 0; i < 100; i++) {
			s.publish("Hello");
		}
		s.shutdown();
	}
	public Publisher(){}
	public Publisher(String binding, String topicName) throws Exception {
		mapper.setSerializationInclusion(Include.NON_NULL);
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		context = ZMQ.context(1);
		publisher = context.socket(ZMQ.PUB);
		if (binding.contains("*"))
			publisher.bind(binding);
		else
			publisher.connect(binding);
		Thread.sleep(100);
		publisher.setIdentity("B".getBytes());
		publisher.setLinger(5000);
		publisher.setHWM(100000);

		this.topicName = topicName;
	}
	public void publish(String topic, Object message) {
		publisher.sendMore(topic);
		String msg = Tools.serialize(mapper, message);
		if (msg != null)
			publisher.send(msg);
		else
			System.err.println("No publish:" + message);
	}
    public void publishString(String topic, String message) {
        publisher.sendMore(topic);
        if (message != null)
            publisher.send(message);
        else
            System.err.println("No publish:" + message);
    }
	public void publish(Object message)  {
		try {
			publisher.sendMore(topicName);
			String msg = Tools.serialize(mapper, message);
			if (msg != null)
				publisher.send(msg);
			else
				System.err.println("No publish:" + message);
		} catch (Exception error) {
			System.out.println("ERROR SENDING TOPIC: " + topicName + " and message="+ message);
			error.printStackTrace();
		}
	}
	public void publishAsync(Object message)  {
		Runnable u = () -> {
			publisher.sendMore(topicName);
			String msg = Tools.serialize(mapper,message);
			publisher.send(msg);
		};
		Thread nthread = new Thread(u);
		nthread.start();
	}
	public void shutdown(){publisher.close();}
}
