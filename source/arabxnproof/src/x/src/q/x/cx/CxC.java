package q.x.cx;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.hazelcast.topic.ITopic;
import com.hazelcast.topic.Message;
import com.hazelcast.topic.MessageListener;
import q.x.px.PxC;
import q.x.rtx.qps.RTx;
import q.x.rtx.filter.blocks.SelfExpiringHashMap;

public enum CxC{
	INSTANCE;
	static final Logger l = LoggerFactory.getLogger(CxC.class);
	static SelfExpiringHashMap<String, PxC> hm = new SelfExpiringHashMap<String, PxC>();
	static SelfExpiringHashMap<String, PxC> m = new SelfExpiringHashMap<String, PxC>();
	static ITopic<PxC> t, it;
	public static CxC getInstance(){
		if(t == null){
		      t = RTx.getSharedInstance().getTopic("commands");t.addMessageListener(new C());
		      it = RTx.getSharedInstance().getTopic("responses");it.addMessageListener(new R());
		}
		return INSTANCE;
	}
	public PxC sc(PxC p, int to) throws Exception{
		String s = p.s;
		PxC r = null;
		if(to == 0)return null;
		if(s == null){p.s = s = UUID.randomUUID().toString();}
		t.publish(p);
		m.put(s, p);
while(System.currentTimeMillis() < System.currentTimeMillis() + to){if((r = hm.get(s)) != null)return r;Thread.sleep(250);}
		return null;
	}
}
class C implements MessageListener<PxC>{
    public void onMessage(Message<PxC> m){
    	PxC r = m.getMessageObject();
    	try{CxC.l.info("Commands Received: {}", r.toJson());}catch(Exception e){e.printStackTrace();}
    	r.execute();
    	CxC.it.publish(r);
    }
}
class R implements MessageListener<PxC>{
    public void onMessage(Message<PxC> m){
    	PxC r = m.getMessageObject();
    	CxC.l.info("Responses Received: {}", r);   	
    	CxC.hm.put(r.s, r, 30000);
    	CxC.m.remove(r.s);		
    }
}
