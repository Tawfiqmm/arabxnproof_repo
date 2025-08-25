package q.x.rtx.nx.cache.shared;

import java.util.concurrent.TimeUnit;
import q.x.rtx.qps.Controller;
import q.x.rtx.qps.RTx;

public enum SharedTimer implements Runnable, WatchInterface {
	INSTANCE;
	String key;
	Long value;
	int interval;
	Thread me;
	public static SharedTimer getInstance(String key, int interval) {
		INSTANCE.key = key;
		INSTANCE.interval = interval;
		INSTANCE.start();
		return INSTANCE;
	}
	public static SharedTimer getInstance(){return INSTANCE;}
	public void start() {
		try {
			BidCachePool.getInstance().addWatch(BidCachePool.MISC, key, this);
		} catch (Exception e){e.printStackTrace();}
		me = new Thread(this);
		me.start();
	}
	public long getValue(){return value;}
	@Override
	public void run() {
		try {
			while (BidCachePool.getInstance() == null)Thread.sleep(1000);
			Thread.sleep(1000);
			bump();
			value = BidCachePool.getInstance().getAsNumber(key);
			Controller.getInstance().setMemberStatus();
			while (true){TimeUnit.MILLISECONDS.sleep(interval);}
		} catch (Exception e){e.printStackTrace();}
	}
	@Override
	public void callback(String category, String key) {
		try{
			Controller.getInstance().setMemberStatus();
			bump();
		}catch (Exception e){e.printStackTrace();}
	}
	public void bump(){
		if (RTx.isLeader()) {
			Long newValue = System.currentTimeMillis();
			BidCachePool.getInstance().set(key, newValue, interval);
		}
	}
}
