package q.x.rtx.nx.mq;

public interface SubscriberIF {
	public void close();
	public void shutdown();
	public void  subscribe(String topic);
}
