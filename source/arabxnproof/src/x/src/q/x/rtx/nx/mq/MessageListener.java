package q.x.rtx.nx.mq;

public interface MessageListener<M>{
    public void onMessage(String channel, M msg);
}
