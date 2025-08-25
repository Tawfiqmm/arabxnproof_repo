package q.x.rtx.qps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.*;
import q.x.rtx.filter.blocks.WeightedSelector;
import q.x.rtx.conf.*;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;
import q.x.rtx.format.text.json.openrtb.v25.BidResponse;
import q.x.rtx.probe.Probe;
import q.x.rtx.nx.state.tools.Performance;
import org.apache.commons.lang.mutable.MutableBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CampaignSelector {
	static final Logger logger = LoggerFactory.getLogger(CampaignSelector.class);
	static Random randomGenerator = new Random();
	RTxCF config;
	static CampaignSelector theInstance;
	public static volatile int highWaterMark = 100;
	static ThreadPoolExecutor executor = (ThreadPoolExecutor) Executors.newCachedThreadPool();
	StringBuffer err;
	private CampaignSelector(){}
	public String getErr(){if (err == null)return null;return err.toString();}
	public static CampaignSelector getInstance() {
		if (theInstance == null) {
			synchronized (CampaignSelector.class) {
				if (theInstance == null) {
					theInstance = new CampaignSelector();
					theInstance.config = RTxCF.getInstance();
				}
			}
		}
		return theInstance;
	}
	public BidResponse getMaxConnections(BidRequest br) throws Exception {
		boolean xtest = false;
		if (br.id.equals("123")) {
			xtest = true;
			err = new StringBuffer();
		} else err = null;
		if (br.notABidRequest())return null;
		if (RTx.throttleTime > RTxCF.getInstance().throttle) {
			if (xtest){logger.info("RTx.throttleTime {} > maximum allowed: {}", RTx.throttleTime,
						RTxCF.getInstance().throttle);
				err.append("The bider is throttled");
			}
			return null;
		}
		if (RTxCF.getInstance().getCampaignsList().size() == 0) {
			if (xtest) {
				logger.info("No campaigns are loaded");
				err.append("No campaigns are loaded");
			}
			return null;
		}
		long xtime = System.currentTimeMillis();
		List<Campaign> list = Preshuffle.getInstance().getPreShuffledCampaignList();
		if (list == null) {
			logger.error("No preshuffled campaigns lists");
			if (err != null) err.append("No presuffled campaigns list exists");
			return null;
		}
		List<FrequencyCap> frequencyCap = new ArrayList<FrequencyCap>();
		final List<SelectedCreative> candidates = new ArrayList<SelectedCreative>();
		boolean exchangeIsAdx = br.getExchange().equals("adx");
		int nThreads = RTxCF.concurrency;
		ExecutorService executor = Executors.newFixedThreadPool(nThreads);
		int start, stop;
		int howMany = list.size() / nThreads;
		int remainder = list.size() % nThreads;
		if (list.size() < Performance.getCores()) {
			howMany = list.size();
			remainder = 0;
			nThreads = 1;
		}
		List<SelectionWorker> workers = new ArrayList<SelectionWorker>();
		start = 0;
		MutableBoolean flag = new MutableBoolean(false);
		CountDownLatch latch = new CountDownLatch(nThreads);
		for (int i = 0; i < nThreads; i++) {
			stop = start + howMany;
			if (i == nThreads - 1)
				stop += remainder;
			SelectionWorker w = new SelectionWorker(start, stop, list, br, exchangeIsAdx, flag, xtest, latch);
			start = stop;
			executor.execute(w);
			workers.add(w);
		}

		executor.shutdownNow();
		if (xtest)
			latch.await(300, TimeUnit.SECONDS);
		else
			latch.await(50, TimeUnit.MILLISECONDS);

		for (int i = 0; i < workers.size(); i++) {
			SelectionWorker w = workers.get(i);
			candidates.addAll(w.candidates);
			frequencyCap = w.frequencyCap;
		}
		
		xtime = System.currentTimeMillis() - xtime;

		if (candidates.size() == 0) {
			if (xtest) {
				logger.info("*** No bid candidates ***");
				workers.forEach(w->{
					err.append(w.getErr());
					err.append("|\n");
				});
			}
			return null;
		}

		BidResponse winner;

		if (!br.multibid) {
			SelectedCreative cr = WeightedSelector.applyAlgorithm(br, candidates);
			winner = br.buildNewBidResponse(cr.getImpression(), cr.getCampaign(), cr.getCreative(), cr.getPrice(),
					cr.getDealId(), (int) xtime);
		} else {
			winner = br.buildNewBidResponse(candidates, (int) xtime);
		}

		if (frequencyCap.size() > 0) {
			winner.frequencyCap = frequencyCap;
		}

		if (RTxCF.getInstance().printNoBidReason) {
			for (int i = 0; i < candidates.size(); i++) {
				SelectedCreative cr = candidates.get(i);
				logger.info("Selected winner {}/{}", cr.campaign.name, cr.creative.impid);
			}
		}
		if (RTx.frequencyGoverner != null)
			RTx.frequencyGoverner.add(winner.camp.name, br);

		if (xtest) {
			workers.forEach(w->{
				err.append(w.getErr());
				err.append("\n");
			});
		}
		
		return winner;
	}

}
class SelectionWorker implements Runnable {
	int start = 0;
	int stop = 0;
	List<Campaign> list = new ArrayList<>();
	BidRequest br;
	int count;
	boolean exchangeIsAdx;
	volatile List<SelectedCreative> candidates = new ArrayList<SelectedCreative>();
	static Logger logger = LoggerFactory.getLogger(CampaignSelector.class);
	List<SelectedCreative> select;
	List<FrequencyCap> frequencyCap = new ArrayList<FrequencyCap>();
	Map<String, String> capSpecs = new ConcurrentHashMap<String, String>();
	MutableBoolean flag;
	CountDownLatch latch;
	boolean test;
	StringBuffer err;
	public SelectionWorker(int start, int stop, final List<Campaign> list, final BidRequest br,
			final boolean exchangeIsAdx, MutableBoolean flag, boolean test, CountDownLatch latch) {
		if(test){logger.info("WORKER: {} - {}", start, stop);err = new StringBuffer();}
		this.test = test;
		this.start = start;
		this.stop = stop;
		for (int i = start; i < stop; i++) {this.list.add(list.get(i));}
		this.exchangeIsAdx = exchangeIsAdx;
		count = 0;
		this.br = br;
		this.flag = flag;
		this.latch = latch;
	}	
	public String getErr() {
		if (err == null) return null;
		return err.toString();
	}
	public void run() {
		try {
			Campaign test;
			long time = System.currentTimeMillis();
			while (count < list.size() && !flag.booleanValue()) {
		try {test = list.get(count);} catch (Exception error) {logger.info("Campaign was stale, in the selection list");break;}
				test.encodeIfNeeded();
				if (test.isAdx == exchangeIsAdx) {
					if (test.isGoverned(br)) {
						if (RTxCF.getInstance().printNoBidReason || this.test)
							logger.info("This campaign is governed: {}, spec: {}", test.name, br.synthkey);
						try {
							CampaignProcessor.probe.process(br.getExchange(), test.name, Probe.GLOBAL,
									Probe.FREQUENCY_GOVERNED);
						} catch (Exception e) {
							e.printStackTrace();
						}
					} else {
						CampaignProcessor p = new CampaignProcessor(test, br, null, null);
						p.run();
						select = p.getSelectedCreative();
						if (select != null && select.size() != 0) {
							if (test.isCapped(br, capSpecs)) {
								if (RTxCF.getInstance().printNoBidReason || this.test)
									logger.info("This campaign is capped: {}, spec: {}", test.name,
											capSpecs.get(test.name));
								try {
									CampaignProcessor.probe.process(br.getExchange(), test.name, Probe.GLOBAL,
											Probe.FREQUENCY_CAPPED);
								} catch (Exception error) {
									error.printStackTrace();
								}
							} else {
								if (test.frequencyCap != null) {
									FrequencyCap f = test.frequencyCap.copy();
									f.capKey = capSpecs.get(test.name);
									frequencyCap.add(f);
								}

								for (int ii = 0; ii < select.size(); ii++) {
									candidates.add(select.get(ii));
								}
								if (!(br.multibid || test.weights == null)) {
									flag.setValue(true);
									break;
								}
							}
						}
						if (err != null)
							err.append(p.getErr());
					}

					if (!this.test && (System.currentTimeMillis() - time) > 50) {
				if (this.test)logger.info("WARNING, Worker: {}, stopped at: {} of {}", start, count, list.size());
						return;
					}
				}
				count++;
			}
		} finally{latch.countDown();}
	}
}
