package q.x.rtx.qps;

import q.x.rtx.commands.StartBidder;
import q.x.rtx.conf.RTxCF;
import q.x.rtx.nx.cache.shared.BidCachePool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeadmanSwitch implements Runnable {
	Thread me;
	String key;
	boolean sentStop = false;
	public static boolean testmode = false;
	static final Logger logger = LoggerFactory.getLogger(DeadmanSwitch.class);
	public DeadmanSwitch(String key) {
		this.key = key;
	}
	public void start() {
        me = new Thread(this);
        me.start();
    }
	@Override
	public void run() {
		
		while (true) {
			try {
				if (canRun() == false) {
					if (sentStop == false) {
						try {
							if (!testmode) {
								logger.warn("DeadmanSwitch, Switch error: {} does not exist, no bidding allowed!",key);
							} else {
								System.out.println("Deadman Switch is thrown");
							}
						} catch (Exception e) {
							e.printStackTrace();
						}
					}
					sentStop = true;
				} else {
					if (sentStop) {
						sentStop = false;
						if (RTx.isStopped()) {
							RTx.startBidder();
							StartBidder cmd = new StartBidder();
							cmd.from = RTxCF.getInstance().instanceName;
							try {
								Controller.getInstance().startBidder(cmd);
							} catch (Exception e) {
								e.printStackTrace();
							}
						}
					}
				}
				Thread.sleep(60000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}

	}
	public void deleteKey() throws Exception {
		BidCachePool.getInstance(RTx.getSharedInstance()).del(key);
	}
	public Object getKey() throws Exception {
		return BidCachePool.getInstance(RTx.getSharedInstance()).get(key);
	}
	public void updateKey(String value) throws Exception {
		BidCachePool.getInstance(RTx.getSharedInstance()).set(key,value,60000);
    }
	public boolean canRun() {
		String value = null;
		try {
			value = (String)BidCachePool.getInstance(RTx.getSharedInstance()).get(key);
			if (value == null)
				Thread.sleep(2000);
			value = (String)BidCachePool.getInstance(RTx.getSharedInstance()).get(key);
		} catch (Exception error) {
			System.out.println("*** Error retrieving deadman switch");
		}
		if(value == null){return false;}
		return true;
	}
}
