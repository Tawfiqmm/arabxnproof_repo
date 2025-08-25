package q.x.rtx.qps;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import edu.emory.mathcs.backport.java.util.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.RTxCF;
import q.x.rtx.conf.Creative;
import q.x.rtx.conf.Node;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;
import q.x.rtx.probe.Probe;

public class CampaignProcessor implements Runnable {
	static Random randomGenerator = new Random();
	public static Probe probe = new Probe();
	Campaign camp;
	BidRequest br;
	UUID uuid = UUID.randomUUID();
	List<SelectedCreative> selected = new ArrayList<SelectedCreative>();
	boolean done = false;
	AbortableCountDownLatch latch;
	CountDownLatch flag;
	static final Logger logger = LoggerFactory.getLogger(CampaignProcessor.class);
	StringBuilder err;
	public CampaignProcessor(Campaign camp, BidRequest br, CountDownLatch flag,
			AbortableCountDownLatch latch) {
		this.camp = camp;
		this.br = br;
		this.latch = latch;
		this.flag = flag;
		if (latch != null)
			start();
	}
	public String getErr() {
		if (err == null)
			return null;
		return err.toString();
	}
	public void start(){}
	public void run() {
		try {
			boolean printNoBidReason = RTxCF.getInstance().printNoBidReason;
			err = new StringBuilder();
			if (printNoBidReason || br.id.equals("123")) {
				if (br.id.equals("123")) {
					printNoBidReason = true;
				}
			}
			if (flag != null) {
				try {
					flag.await();
				} catch (InterruptedException e1) {
					e1.printStackTrace();
					if (latch != null)
						latch.countNull();
					done = true;
					return;
				}
			}
			if (camp == null) {
				if (latch != null)
					latch.countNull();
				done = true;
				return;
			}
			Node n = null;
			try {
				for (int i = 0; i < camp.attributes.size(); i++) {
					n = camp.attributes.get(i);
					if (n.test(br,null,null,null,null,null,null) == false) {
						if (n.hierarchy == null || n.hierarchy.length()==0) {
							probe.process(br.getExchange(), camp.name, Probe.GLOBAL, Probe.SITE_OR_APP_DOMAIN);
							err.append(Probe.SITE_OR_APP_DOMAIN);
						} else {
							probe.process(br.getExchange(), camp.name, Probe.GLOBAL, n.hierarchy);
							err.append(Probe.WRONG_EXCHANGE);
						}
						if (printNoBidReason)
							logger.info("camp.adId {} doesnt match the hierarchy: {}", camp.name, n.hierarchy);
						done = true;
						if (latch != null)
							latch.countNull();
						selected = null;
						return;
					}
				}
			} catch (Exception error) {
				logger.error("Campaign: {}, Node {} error, hierarchy: {}, error: {}",camp.name, n.name,n.hierarchy,error.toString());
				System.out.println(br.toString());
				error.printStackTrace();
				err.append(error.toString());
				selected = null;
				done = true;
				if (latch != null)
					latch.countNull();
				return;
			}
			List<Creative> creatives = new ArrayList<Creative>(camp.creatives);
			Collections.shuffle(creatives);
			StringBuilder xerr = new StringBuilder();
			for (int i=0; i<creatives.size();i++) {
			    Creative create = creatives.get(i);
				SelectedCreative sc = null;
				if ((sc = create.process(br, camp.name, err, probe)) != null) {
					sc.campaign = this.camp;
					probe.process(br.getExchange(), camp.name, sc.impid);
					selected.add(sc);
					if (camp.algorithm == null && camp.weights == null)break;
				} else {
					probe.process(br.getExchange(),camp.name,"Global",err.toString());
					if (printNoBidReason) {
						xerr.append(camp.name);
						xerr.append("/");
						xerr.append(create.impid);
						xerr.append(" ===> ");
						xerr.append(err);
						xerr.append("\n");
					}
					if (err != null)
					    err.setLength(0);
				}
			}
			probe.incrementTotal(br.getExchange(), camp.name);
			err = xerr;
			if (selected.size() == 0) {
				if (latch != null)
					latch.countNull();
				if (printNoBidReason)
					try {
						logger.info("nothing matches: {}", err.toString());
					} catch (Exception e) {
						e.printStackTrace();
					}
				done = true;
				return;
			}
			if (latch != null)latch.countDown();
			probe.incrementBid(br.getExchange(), camp.name);
			done = true;
		}catch(Exception e){e.printStackTrace();}
	}
	public boolean isDone(){return done;}
	public void cancel(boolean c){}
	public List<SelectedCreative> getSelectedCreative(){return selected;}
	public List<SelectedCreative> call() {
		while (true) {
			if (isDone())
				return selected;
			try {
				Thread.sleep(1);
			} catch (InterruptedException e) {
				e.printStackTrace();
				return null;
			}
		}
	}
}
