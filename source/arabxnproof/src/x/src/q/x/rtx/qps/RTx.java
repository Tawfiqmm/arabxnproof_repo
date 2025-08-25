package q.x.rtx.qps;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import jakarta.servlet.MultipartConfigElement;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.eclipse.jetty.server.Connector;
import org.eclipse.jetty.server.HttpConfiguration;
import org.eclipse.jetty.server.HttpConnectionFactory;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.SecureRequestCustomizer;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.server.SslConnectionFactory;
import org.eclipse.jetty.server.handler.AbstractHandler;
import org.eclipse.jetty.server.session.SessionHandler;
import org.eclipse.jetty.util.ssl.SslContextFactory;
import org.eclipse.jetty.util.thread.QueuedThreadPool;
import com.hazelcast.config.Config;
import com.hazelcast.config.JoinConfig;
import com.hazelcast.config.NetworkConfig;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import q.x.cx.Cx;
import q.x.rtx.commands.Echo;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.RTxCF;
import q.x.rtx.conf.SSL;
import q.x.rtx.conf.MimeTypes;
import q.x.rtx.filter.fraud.ForensiqClient;
import q.x.rtx.format.text.json.openrtb.v25.*;
import q.x.rtx.nx.cache.AtomicBigDecimal;
import q.x.rtx.nx.cache.shared.AccountingCache;
import q.x.rtx.nx.cache.shared.BidCachePool;
import q.x.rtx.nx.cache.shared.FrequencyGoverner;
import q.x.rtx.nx.cache.shared.SharedTimer;
import q.x.rtx.nx.state.tools.ChattyErrors;
import q.x.rtx.nx.state.tools.DbTools;
import q.x.rtx.nx.state.tools.Env;
import q.x.rtx.nx.state.tools.Performance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RTx implements Runnable {
	protected static final Logger l = LoggerFactory.getLogger(RTx.class);
	private static volatile HazelcastInstance hz = null;
	public static final int TEN_YEARS = 315360000;
	public static int strategy = RTxCF.STRATEGY_MAX_CONNECTIONS;
	public static final int BID_CODE = 200;
	public static final int NOBID_CODE = 204;
	public static AtomicLong percentage = new AtomicLong(100);
	public static volatile boolean GDPR_MODE = false;
	public volatile static long cidrblocked = 0;
	private static volatile boolean stopped = false;
	private static volatile Object stopFlag = new Object();
	public static int threads = 1024;
	public static volatile long request = 0;
	public static volatile long bid = 0;
	public static volatile long nobid = 0;
	public static volatile long error = 0;
	public static volatile long handled = 0;
	public static volatile long unknown = 0;
	public static RTxCF config;
	public volatile static long win = 0;
	public volatile static long clicks = 0;
	public volatile static long pixels = 0;
	public volatile static long avgBidTime;
	public volatile static long avgNoBidTime;
	public volatile static long throttleTime = 0;
	public volatile static long fraud = 0;
	public volatile static long xtime = 0;
	public static volatile long videoevent = 0;
	public static volatile long postbackevent = 0;
	public static volatile double adspend;
	public static volatile FrequencyGoverner frequencyGoverner;
	boolean ready;
	static long deltaTime = 0, deltaWin = 0, deltaClick = 0, deltaPixel = 0, deltaNobid = 0, deltaBid = 0;
	static volatile double qps = 0;
	static double avgx = 0;
	static AtomicLong totalBidTime = new AtomicLong(0);
	static AtomicLong totalNoBidTime = new AtomicLong(0);
	static AtomicLong bidCountWindow = new AtomicLong(0);
	static AtomicLong nobidCountWindow = new AtomicLong(0);
	public static volatile List<Map<String,String>> events = new ArrayList<Map<String,String>>();
	public static Server server;
	static UX ux;
	public static volatile int biddersCount = 1;
	Thread me;
	CountDownLatch startedLatch = null;
	static volatile CampaignSelector campaigns;
	public static Map<String, BidRequest> exchanges = new HashMap<String, BidRequest>();
	public static volatile boolean trace = false;
	public static void main(String[] args){
		String fileName = null;
		String exchanges = null;
		String shard = "";
		if(args.length == 1) fileName = args[0];
		else{
			int i = 0;
			while (i < args.length) {
				switch (args[i]) {
				case "-s": i++; shard = args[i]; i++; break;
				case "-e": i++;	exchanges = args[i]; i++; break;
				default: System.out.println("CONFIG FILE: " + args[i]); fileName = args[i]; i++; break;
				}
			}
		}
System.out.println("*** CONFIG FILE printing***");		
if(fileName == null){if (Env.GetEnvironment("AWSACCESKEY", null)==null) fileName = "./bin/config/x.json"; else fileName =  "s3://config/x.json";}
		try{new RTx(fileName, shard, exchanges);}catch (Exception e){e.printStackTrace();System.exit(0);}}
	public static HazelcastInstance getSharedInstance(){
	//System.out.println("*** public static HazelcastInstance getSharedInstance(){ ***");
		if (hz == null){
			Config config = new Config();
			NetworkConfig networkConfig = config.getNetworkConfig();
            JoinConfig join = networkConfig.getJoin();
            Map hzConfig = RTxCF.getInstance().hzConfig;
            if (hzConfig != null){
                String clusterName = (String) hzConfig.get("clusterName");
                config.setClusterName(clusterName);
                String networkType = (String) hzConfig.get("networkType");
                ArrayList<Map<String,String>> props =  (ArrayList)hzConfig.get("properties");
                if ("kubernetes".equals(networkType)) {
                    join.getMulticastConfig().setEnabled(false);
                    join.getKubernetesConfig().setEnabled(true);
                    Iterator<Map<String,String>> kvIterator = props.iterator();
                    while(kvIterator.hasNext()){
                        Map<String,String> kv = kvIterator.next();
                        String key = kv.get("key");
                        String value = kv.get("value");
                        boolean noLoad = "false".equalsIgnoreCase(kv.get("load"));
                        System.out.println("key=>" + key + " value=>" + value + " noLoad=>" +  noLoad);
                        if(!noLoad) {join.getKubernetesConfig().setProperty(key, value);}
                    }

                }
            }
			Echo.registerWithHazelCast(config);
			Campaign.registerWithHazelCast(config);
			AtomicBigDecimal.registerWithHazelCast(config);
			hz = Hazelcast.newHazelcastInstance(config);
			AccountingCache.getInstance(hz);
			BidCachePool.getInstance(hz);
			if (l != null)l.info("*** Server STARTING, Leader: {} ***", isLeader());
			try{System.out.println("*** Server STARTING, Leader: " + isLeader() + " ***");} catch (Exception e){e.printStackTrace();}
		}
		return hz;
	}
static volatile Map<String, Long> spurious = new ConcurrentHashMap<String, Long>();
	public static boolean spurious(String key, int value) {
		Long v = null;
		if ((v = spurious.get(key)) == null){spurious.put(key, System.currentTimeMillis());return false;}
		v = System.currentTimeMillis() - v;
		v /= 1000;
		if (v > value){spurious.put(key, System.currentTimeMillis());return false;}
		return true;
	}
	public static boolean isLeader() {
		if (hz== null || hz.getLifecycleService() == null)return false;
		if (!hz.getLifecycleService().isRunning())return false;
		return hz.getCluster().getMembers().iterator().next().localMember();
	}
	public RTx(String fileName, String shard, String exchanges) throws Exception {
		try{
System.out.println("*** RTx(String fileName, String shard, String exchanges) ***");		
			RTxCF.reset();
System.out.println("*** RTxCF.reset() ***");								
			RTxCF.getInstance(fileName, shard, exchanges);
System.out.println("*** RTxCF.getInstance(fileName, shard, exchanges);  ***");					
			RTXstop hook = new RTXstop();
			hook.rtxstop();
			campaigns = CampaignSelector.getInstance();
			kickStart();
System.out.println("*** kickStart();  ***");								
		}catch(Exception e) {throw new Exception(e);}
	}
	private void kickStart(){startedLatch = new CountDownLatch(1); me = new Thread(this); me.start();}
	public boolean isReady() {return ready;}
	public static void rtxstop() {
		try{l.error("rtxstop", "Bidder is shutting down *** NOW ****"); Thread.sleep(100); Controller.getInstance().sendShutdown();}
		catch(Exception e){e.printStackTrace();} catch(Error x){x.printStackTrace();}
		try {hz.getCluster().shutdown();} catch (Exception error) {l.warn("Hazelcast cluser already shut down");}
	}
	public static void setSummaryStats() {
		if (xtime == 0)avgx = 0;
		else avgx = (nobid + bid) / (double) xtime;
		if (System.currentTimeMillis() - deltaTime < 30000)return;
		deltaWin = win - deltaWin;
		deltaClick = clicks - deltaClick;
		deltaPixel = pixels - deltaPixel;
		deltaBid = bid - deltaBid;
		deltaNobid = nobid - deltaNobid;
		qps = (deltaWin + deltaClick + deltaPixel + deltaBid + deltaNobid);
		long secs = (System.currentTimeMillis() - deltaTime) / 1000;
		qps = qps / secs;
		deltaTime = System.currentTimeMillis();
		deltaWin = win;
		deltaClick = clicks;
		deltaPixel = pixels;
		deltaBid = bid;
		deltaNobid = nobid;
		BidRequest.getExchangeCounts();
	}
	public static void stopBidder(){synchronized(stopFlag){stopped = true;}}
	public static void startBidder(){synchronized(stopFlag){stopped = false;}}
	public static boolean isStopped(){synchronized(stopFlag){return stopped;}}
	public static void setState(boolean t){synchronized(stopFlag){stopped = t;}}
	public static String getSummary() throws Exception {
		setSummaryStats();
		Map<String, Object> m = new HashMap<String, Object>();
		m.put("instance", RTxCF.getInstance());
		m.put("stopped", stopped);
		m.put("loglevel", RTxCF.getInstance().logLevel);
		m.put("n-campaigns", RTxCF.getInstance().getCampaignsListReal().size());
		m.put("e-campaigns", RTxCF.getInstance().getCampaignsList().size());
		m.put("qps", qps);
		m.put("deltax", avgx);
		m.put("nobidreason", RTxCF.getInstance().printNoBidReason);
		m.put("cpu", Performance.getCpuPerfAsString());
		m.put("memUsed", Performance.getMemoryUsed());
		m.put("cores", Performance.getCores());
		m.put("diskFree", Performance.getPercFreeDisk());
		m.put("openfiles", Performance.getOpenFileDescriptorCount());
		m.put("exchanges", BidRequest.getExchangeCounts());
		m.put("lowonthreads", server.getThreadPool().isLowOnThreads());
		m.put("instance", RTxCF.instanceName);
		m.put("avgbidtime", avgBidTime);
		m.put("avgnobidtime", avgNoBidTime);
		return DbTools.mapper.writeValueAsString(m);
	}
	@Override
	public void run() {
		SSL ssl = RTxCF.getInstance().ssl;
		if (RTxCF.getInstance().port == 0 && ssl == null) {
			try {l.error("Neither HTTP or HTTPS configured, error, stop");} 
			catch (Exception e){e.printStackTrace();}
			return;
		}
		QueuedThreadPool threadPool = new QueuedThreadPool(threads, 50);
		server = new Server(threadPool);
		ServerConnector connector = null;
		if (RTxCF.getInstance().port != 0) {
			connector = new ServerConnector(server);
			connector.setPort(RTxCF.getInstance().port);
			connector.setIdleTimeout(60000);
		}
		if (RTxCF.getInstance().ssl != null) {
			HttpConfiguration https = new HttpConfiguration();
			https.addCustomizer(new SecureRequestCustomizer());
                        SslContextFactory.Server sslContextFactory = new SslContextFactory.Server();
			sslContextFactory.setKeyStorePath(ssl.setKeyStorePath);
			sslContextFactory.setKeyStorePassword(ssl.setKeyStorePassword);
			sslContextFactory.setKeyManagerPassword(ssl.setKeyManagerPassword);
ServerConnector sslConnector = new ServerConnector(server, new SslConnectionFactory(sslContextFactory, "http/1.1"), new HttpConnectionFactory(https));
			sslConnector.setPort(RTxCF.getInstance().sslPort);
			if (connector != null) server.setConnectors(new Connector[] { connector, sslConnector });
			else server.setConnectors(new Connector[] { sslConnector });
			try {l.info("SSL configured on port {}", RTxCF.getInstance().sslPort);} 
			catch (Exception e){e.printStackTrace();}
		} else server.setConnectors(new Connector[] { connector });
		PX px = new PX();
		try {
			BidRequest.compile();
			SessionHandler sh = new SessionHandler();
			sh.setHandler(px);
			server.setHandler(sh);
			server.start();
			Thread.sleep(500);
			ready = true;
			deltaTime = System.currentTimeMillis();
			if (Controller.responseQueue != null) Controller.responseQueue.add(getStatus());
			l.info("System start on port: {}", RTxCF.getInstance().port);
System.out.println("RTx Port : "+RTxCF.getInstance().port);					
			startPeridocLogger();
			startedLatch.countDown();
			Runnable admin = () -> {
			try{startSeparateAdminServer();}catch (Exception error) {l.error("Error: {}", error); error.printStackTrace(); return;}
			};
			Thread nthread = new Thread(admin);
			nthread.start();
			SharedTimer.getInstance("timebase",60);
			Thread.sleep(1000);
			int count = BidCachePool.getInstance(getSharedInstance()).getMembersSize();
			                        System.out.println("prefix Cx.getInstance();");
			Cx.getInstance();
			                        System.out.println("postfix Cx.getInstance();");
if(count > 1){if(RTxCF.getInstance().deadmanSwitch != null){if(RTxCF.getInstance().deadmanSwitch.canRun() == false) {RTx.stopBidder();}}}
			server.join();
		} catch (Exception error) {
			String reason = error.getMessage();
			error.printStackTrace();
			if (error.toString().contains("Interrupt"))
			try{l.error("HALT: : {}", reason);}catch (Exception e) {e.printStackTrace();}
			else l.error("HALT: : {}", reason);
			System.exit(1);
		}
	}
	void startSeparateAdminServer() throws Exception {
		SSL ssl = RTxCF.getInstance().ssl;
		QueuedThreadPool threadPool = new QueuedThreadPool(threads, 50);
		Server server = new Server(threadPool);
		ServerConnector connector;
		if (RTxCF.getInstance().adminPort == 0) return;
		l.info("Admin functions are available on port: {}", RTxCF.getInstance().adminPort);
		if (!RTxCF.getInstance().adminSSL) { // adminPort
			connector = new ServerConnector(server);
			connector.setPort(RTxCF.getInstance().adminPort);
			connector.setIdleTimeout(60000);
			server.setConnectors(new Connector[] { connector });
		} else {
			if (config.ssl == null) {throw new Exception("Admin port set to SSL but no SSL credentials are configured.");}
			l.info("Admin functions are available by SSL only");
			HttpConfiguration https = new HttpConfiguration();
			https.addCustomizer(new SecureRequestCustomizer());
                        SslContextFactory.Server sslContextFactory = new SslContextFactory.Server();
			sslContextFactory.setKeyStorePath(ssl.setKeyStorePath);
			sslContextFactory.setKeyStorePassword(ssl.setKeyStorePassword);
			sslContextFactory.setKeyManagerPassword(ssl.setKeyManagerPassword);
ServerConnector sslConnector = new ServerConnector(server, new SslConnectionFactory(sslContextFactory, "http/1.1"), new HttpConnectionFactory(https));
			sslConnector.setPort(RTxCF.getInstance().adminPort);
			server.setConnectors(new Connector[] { sslConnector });
		}
		ux = new UX();
		SessionHandler sh = new SessionHandler();
		sh.setHandler(ux);
		server.setHandler(sh);
		server.start();
		server.join();
	}
	private void startPeridocLogger() throws Exception {
		Runnable statusUpdater;
		statusUpdater = () -> {
			try {
				while (true) {
					Controller.getInstance().setMemberStatus();
					try {
						Controller.getInstance().reportNoBidReasons();
						CampaignProcessor.probe.reset();
					} catch (Exception error) {
						l.warn("Error in the probe processing: {}",error.getMessage());
						error.printStackTrace();
					}
					int count = BidCachePool.getInstance(getSharedInstance()).getMembersSize();
if (biddersCount != count) {l.info("Recalculating spend rates, old number of bidders: {}, new number: {}",biddersCount, count);
						biddersCount = count;}
					Thread.sleep(15000);
				}
			} catch (Exception e) {e.printStackTrace();}
		};
		Thread nthread = new Thread(statusUpdater);
		nthread.start();
		Runnable task = () -> {
			long count = 0;
			while (true) {
				try {
					long deltaRequests = 0;
					avgBidTime = totalBidTime.get();
					avgNoBidTime = totalNoBidTime.get();
					double davgBidTime = avgBidTime;
					double davgNoBidTime = avgNoBidTime;
					double window = bidCountWindow.get();
					double nowindow = nobidCountWindow.get();
					if (window == 0)window = 1;
					if (nowindow == 0)nowindow = 1;
					davgBidTime /= window;
					davgNoBidTime /= nowindow;
					String sqps = String.format("%.2f", qps);
					String savgbidtime = String.format("%.2f", davgBidTime);
					String savgnobidtime = String.format("%.2f", davgNoBidTime);
					long a = ForensiqClient.forensiqXtime.get();
					long b = ForensiqClient.forensiqCount.get();
					ForensiqClient.forensiqXtime.set(0);
					ForensiqClient.forensiqCount.set(0);
					totalBidTime.set(0);
					totalNoBidTime.set(0);
					bidCountWindow.set(0);
					nobidCountWindow.set(0);
					server.getThreadPool().isLowOnThreads();
					if (b == 0)b = 1;
					String perf = Performance.getCpuPerfAsString();
					int threads = Performance.getThreadCount();
					String pf = Performance.getPercFreeDisk();
					String mem = Performance.getMemoryUsed();
					long of = Performance.getOpenFileDescriptorCount();
					List exchangeCounts = BidRequest.getExchangeCounts();
					int members = BidCachePool.getInstance(getSharedInstance()).getMembersSize();
					String msg = "members: " + members + ", leader: " + RTx.isLeader() + ", total-errors=" + RTx.error
							+ ", openfiles=" + of + ", cpu=" + perf + "%, mem=" + mem + ", freedsk=" + pf
							+ "%, threads=" + threads + ", low-on-threads= " + server.getThreadPool().isLowOnThreads()
							+ ", qps=" + sqps + ", avgBidTime=" + savgbidtime + "ms, avgNoBidTime=" + savgnobidtime
							+ "ms, total=" + handled + ", requests=" + request + ", bids=" + bid + ", nobids=" + nobid
							+ ", fraud=" + fraud + ", cidrblocked=" + cidrblocked + ", wins=" + win + ", pixels="
							+ pixels + ", clicks=" + clicks + ", exchanges= " + exchangeCounts + ", stopped=" + stopped
							+ ", campaigns=" + RTxCF.getInstance().getCampaignsList().size();
if(RTx.isLeader()){msg = Cx.info + msg;}
					Map m = new HashMap();
					m.put("timestamp", System.currentTimeMillis());
					m.put("hostname", RTxCF.getInstance().instanceName);
					m.put("openfiles", of);
					m.put("cpu", Double.parseDouble(perf));
					m.put("bp", Controller.getInstance().getBackPressure());
					String[] parts = mem.split("M");
					m.put("memused", Double.parseDouble(parts[0]));
					parts[1] = parts[1].substring(1, parts[1].length() - 2);
					parts[1] = parts[1].replaceAll("\\(", "");
					double percmemused = Double.parseDouble(parts[1]);
					m.put("percmemused", percmemused);
					m.put("freedisk", Double.parseDouble(pf));
					m.put("threads", threads);
					m.put("qps", qps);
					m.put("avgbidtime", Double.parseDouble(savgbidtime));
					m.put("avgnobidtime", Double.parseDouble(savgnobidtime));
					m.put("handled", handled);
					m.put("requests", request);
					m.put("nobid", nobid);
					m.put("fraud", fraud);
					m.put("wins", win);
					m.put("pixels", pixels);
					m.put("clicks", clicks);
					m.put("stopped", stopped);
					m.put("bids", bid);
					m.put("total-errors", RTx.error);
					m.put("exchanges", exchangeCounts);
					m.put("campaigns", RTxCF.getInstance().getCampaignsList().size());
					Controller.getInstance().sendStats(m); // this sends a report to the performance channel
					l.info("Heartbeat {}", msg);
					if (percmemused >= 94) {
						l.error("Memory Usage Exceeded, Exiting");
						Controller.getInstance().sendShutdown();
						System.exit(1);
					}
					ExchangeCounts.reset();
					Thread.sleep(60000);
					if (count++ == 15) {
						if (request - deltaRequests == 0) {
							l.info("No requests have been received since the last 15 logging periods");
						}
						deltaRequests = request;
						RTxCF.getInstance().sortCampaignsAndCreatives();
						count = 0;
					}
				} catch (Exception e) {	e.printStackTrace();System.exit(1);}
			}
		};
		Thread thread = new Thread(task);
		thread.start();
		Runnable throttle = () -> {
			long lastThrottle = 0;
			while (true) {
				throttleTime = totalBidTime.get();
				throttleTime -= lastThrottle;
				double window = bidCountWindow.get();
				if (window == 0)window = 1;
				throttleTime /= window;
				lastThrottle = totalBidTime.get();
				try {Thread.sleep(5000);} catch (Exception error){}
			}
		};
		Thread throttle_t = new Thread(throttle);
		throttle_t.start();
	}
	public CampaignSelector getCampaigns(){return campaigns;}
	public void halt() {
		try{me.interrupt();} catch(Exception error){System.err.println("Interrupt failed.");}
		try {
			server.stop();
			while (!server.isStopped())
				Thread.sleep(1);
		} catch (Exception error){error.printStackTrace();}
		try {l.error("System shutdown");} catch (Exception e){e.printStackTrace();}
	}
	public boolean isRunning() {
			if (server == null)return false;
		return server.isRunning();
	}
	static volatile Echo myStatus = null;
	public static Echo getStatus() {
		setSummaryStats();
		if (myStatus == null) {
			myStatus = new Echo();
			myStatus.ipaddress = Performance.getInternalAddress();
			myStatus.from = RTxCF.getInstance().instanceName;
		}
		myStatus.leader = isLeader();
		myStatus.percentage = percentage.intValue();
		myStatus.stopped = stopped;
		myStatus.request = request;
		myStatus.bid = bid;
		myStatus.win = win;
		myStatus.nobid = nobid;
		myStatus.error = error;
		myStatus.handled = handled;
		myStatus.unknown = unknown;
		myStatus.clicks = clicks;
		myStatus.pixels = pixels;
		myStatus.fraud = fraud;
		myStatus.adspend = adspend;
		myStatus.loglevel = RTxCF.getInstance().logLevel;
		myStatus.qps = qps;
		List<Campaign> list = RTxCF.getInstance().getCampaignsList();
		myStatus.campaigns.clear();
		for (Campaign c : list){myStatus.campaigns.add(c.name);}
		myStatus.avgx.add(avgx);
		myStatus.exchanges = BidRequest.getExchangeCounts();
		myStatus.probe = CampaignProcessor.probe;
		String perf = Performance.getCpuPerfAsString();
		int threads = Performance.getThreadCount();
		String pf = Performance.getPercFreeDisk();
		String mem = Performance.getMemoryUsed();
		myStatus.threads.add(threads);
		myStatus.memory.add(mem);
		myStatus.freeDisk.add(pf);
		myStatus.cpu.add(perf);
		myStatus.cores = Performance.getCores();
		myStatus.ncampaigns = RTxCF.getInstance().getCampaignsList().size();
		myStatus.lastupdate = System.currentTimeMillis();
		myStatus.events = RTx.events;
		return myStatus;
	}
}
@MultipartConfig
class PX extends AbstractHandler {
	private static final MultipartConfigElement MULTI_PART_CONFIG = new MultipartConfigElement(System.getProperty("java.io.tmpdir"));
	private static final RTxCF config = RTxCF.getInstance();
	static final Logger l = LoggerFactory.getLogger(PX.class);
	Random rand = new Random();
	@Override
public void handle(String target, Request baseRequest, HttpServletRequest request, HttpServletResponse response)throws IOException, ServletException {
		response.addHeader("Access-Control-Allow-Origin", "*");
		response.addHeader("Access-Control-Allow-Headers", "Content-Type");
		response.addHeader("Access-Control-Expose-Headers", "X-TIME");
		response.addHeader("Access-Control-Expose-Headers", "X-REASON");
		InputStream body = request.getInputStream();
		String type = request.getContentType();
		BidRequest br = null;
		String json = "{}";
		RTx.handled++;
		int code = RTx.BID_CODE;
		baseRequest.setHandled(true);
		long time = System.currentTimeMillis();
		boolean isGzip = false;
		response.setHeader("X-INSTANCE", config.instanceName);
		if (request.getHeader("Content-Encoding") != null && request.getHeader("Content-Encoding").equals("gzip")) isGzip = true;
		if (RTx.trace)l.info("Trace: {}", target);
		BidRequest x = null;
		try {
			if (target.contains("/rtx/qps")) {
				BidResponse bresp = null;
				x = RTx.exchanges.get(target);
				System.out.println("Intergrated Exchange :" +x);


				if (x != null) {
					if (BidRequest.compilerBusy()) {
						baseRequest.setHandled(true);
						response.setHeader("X-REASON", "Server initializing");
						response.setStatus(RTx.NOBID_CODE);
						l.debug("No bid, compiler busy");
						return;
					}
					RTx.request++;
					boolean requestLogged = false;
					if(isGzip) body = new GZIPInputStream(body);
					br = x.copy(body);
					br.incrementRequests();
					if (RTx.GDPR_MODE)br.enforceGDPR();
					if (!br.enforceMasterCIDR() == false) {
						response.setStatus(br.returnNoBidCode());
						response.setContentType(br.returnContentType());
						baseRequest.setHandled(true);
						RTx.cidrblocked++;
						return;
					}
					if (RTxCF.getInstance().logLevel == -6) {
						synchronized (PX.class) {
							dumpRequestInfo(target, request);
							System.out.println(br.getOriginal());
							RTx.nobid++;
							Controller.getInstance().sendNobid(new NobidResponse(br.id, br.getExchange()));
							response.setStatus(br.returnNoBidCode());
							response.setContentType(br.returnContentType());
							baseRequest.setHandled(true);
							response.setHeader("X-REASON", "debugging");
							l.warn("No bid, in debug logic");
							return;
						}
					}
					if (RTx.server.getThreadPool().isLowOnThreads()) {
						code = RTx.NOBID_CODE;
						json = "Server throttling";
						RTx.nobid++;
						response.setStatus(br.returnNoBidCode());
						response.setContentType(br.returnContentType());
						baseRequest.setHandled(true);
						br.writeNoBid(response, time);
						ChattyErrors.printWarningEveryMinute(l, "Server throttled, low on threads");
						Controller.getInstance().sendRequest(br, false);
						return;
					}
					if (br.notABidRequest()) {
						l.debug("Not a bid request: {}", target);
						code = br.getNonBidReturnCode();
						json = br.getNonBidRespose();
						response.setStatus(code);
						response.getOutputStream().write(json.getBytes());
						RTx.request--;
						return;
					}
					if (RTxCF.getInstance().getCampaignsList().size() == 0) {
						l.debug("No campaigns loaded");
						json = br.returnNoBid("No campaigns loaded");
						code = RTx.NOBID_CODE;
						RTx.nobid++;
						ChattyErrors.printWarningEveryMinute(l, "Can't bid, no campaigns loaded");
						Controller.getInstance().sendRequest(br, false);
						Controller.getInstance().sendNobid(new NobidResponse(br.id, br.getExchange()));
					} else if (RTx.isStopped()) {
						l.debug("Server stopped");
						json = br.returnNoBid("Server stopped");
						code = RTx.NOBID_CODE;
						RTx.nobid++;
						ChattyErrors.printWarningEveryMinute(l, "Can't bid, server stopped");
						Controller.getInstance().sendNobid(new NobidResponse(br.id, br.getExchange()));
					} else if (!checkPercentage()) {
						json = br.returnNoBid("Server throttled");
						l.debug("Percentage throttled");
						code = RTx.NOBID_CODE;
						RTx.nobid++;
						ChattyErrors.printWarningEveryMinute(l, "Can't bid, server throttled");
						Controller.getInstance().sendNobid(new NobidResponse(br.id, br.getExchange()));
					} else {
						bresp = CampaignSelector.getInstance().getMaxConnections(br);
						 if (CampaignSelector.getInstance().getErr() != null) {
							 var reason = CampaignSelector.getInstance().getErr();
							 System.out.println("REASON:"+reason);
							 response.setHeader("X-REASON",reason);
							 }
						if (bresp == null) {
							code = RTx.NOBID_CODE;
							json = br.returnNoBid("No matching campaign");
							RTx.nobid++;
							Controller.getInstance().sendRequest(br, false);
							Controller.getInstance().sendNobid(new NobidResponse(br.id, br.getExchange()));
						} else {
							code = RTx.BID_CODE;
							if (!bresp.isNoBid()) {
								br.incrementBids();
								Controller.getInstance().sendBid(br, bresp);
								Controller.getInstance().recordBid(bresp);								if (!requestLogged)Controller.getInstance().sendRequest(br, true);
								RTx.bid++;
							}
						}
					}
					time = System.currentTimeMillis() - time;
					response.setHeader("X-TIME", Long.toString(time));
					RTx.xtime += time;
					response.setContentType(br.returnContentType()); // "application/json;charset=utf-8");
					if (code == 204) {
		if (RTxCF.getInstance().printNoBidReason)System.out.println("No bid: " + json);
						response.setStatus(br.returnNoBidCode());
					}
					baseRequest.setHandled(true);
					if (code == 200) {
						RTx.totalBidTime.addAndGet(time);
						RTx.bidCountWindow.incrementAndGet();
						response.setStatus(code);
						if (bresp != null)
							bresp.writeTo(response, (isGzip && br.usesGzipResponse));
					} else {
						RTx.totalNoBidTime.addAndGet(time);
						RTx.nobidCountWindow.incrementAndGet();
						br.writeNoBid(response, time);
					}
					return;
				} else {
					json = "Wrong target: " + target + " is not configured.";
					code = RTx.NOBID_CODE;
					RTx.l.warn("PX error: {}", json);
					RTx.error++;
					l.warn("=============> Wrong target: {} is not configured.", target);
					baseRequest.setHandled(true);
					response.setStatus(code);
					response.setHeader("X-REASON", json);
					response.getWriter().println("{}");
					RTx.request--;
					return;
				}
			}
			if (target.contains("/rtb/win")) {
				System.out.println("******************* WIN *****************");
				StringBuffer url = request.getRequestURL();
				String queryString = request.getQueryString();
				response.setStatus(HttpServletResponse.SC_OK);
				json = "";
				if (queryString != null) {
					url.append('?');
					url.append(queryString);
				}
				String requestURL = url.toString();
				try {
					json = WinObject.getJson(requestURL);
					if(json == null){}
					RTx.win++;
				} catch (Exception error) {
					response.setHeader("X-ERROR", "Error processing win response");
					response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					l.warn("Bad win response {}", requestURL);
					error.printStackTrace();
				}
				response.setContentType("text/html;charset=utf-8");
				baseRequest.setHandled(true);
				response.getWriter().println(json);
				return;
			}
			if (target.contains("/ready")) {response.getWriter().println("1");return;}
			
		if(target.startsWith("/rtx/qps")) {
			response.setStatus(HttpServletResponse.SC_OK);
			baseRequest.setHandled(true);
			response.setStatus(RTx.NOBID_CODE);
			return;
		}			
			if (target.contains("/callback")) {
				response.setContentType("image/bmp;charset=utf-8");
				response.setStatus(HttpServletResponse.SC_OK);
				baseRequest.setHandled(true);
				String rs = request.getQueryString();
				String rtype = request.getParameter("target");
				if (rtype == null)rtype = request.getParameter("type");
				if (rtype == null) {
					l.warn("Callback problem on: {}", rs);
					l.warn("Warning, wrong callback message, Missing 'type=xxx' or 'target=xxx' params: {}", rs);
					response.getWriter().println("");
					return;
				}
				boolean debug = false;
				String dbg = request.getParameter("debug");
				if (dbg != null && dbg.equalsIgnoreCase("true"))debug = true;
				String cookie = null;
				switch (rtype) {
				case "pixel":
					cookie = GetRtbCookie(debug, request, response, true);
					Controller.getInstance().publishPixel(rs, cookie);
					RTx.pixels++;
					break;
				case "postback":
					cookie = GetRtbCookie(debug, request, response, false);
					Controller.getInstance().publishPostbackEvent(rs, cookie);
					RTx.postbackevent++;
					break;
				case "delcookie":
					cookie = DeleteRtbCookie(request, response);
					response.setContentType("text/html;charset=utf-8");
					response.getWriter().println(cookie);
					break;
				case "track":
					cookie = GetRtbCookie(debug, request, response, false);
					Controller.getInstance().publishVideoEvent(request, cookie);
					RTx.videoevent++;
					break;
				case "redirect":
					cookie = GetRtbCookie(debug, request, response, false);
					String queryString = request.getQueryString();
					String params[] = null;
					if (queryString != null)params = queryString.split("url=");
					if (params != null) {
						response.sendRedirect(URLDecoder.decode(params[1], "UTF-8"));
						Controller.getInstance().publishClick(params[0], cookie);
					}
					RTx.clicks++;
					return;
				case "conversion":
					queryString = request.getQueryString();
					Controller.getInstance().publishConvert(queryString);
					return;
				default: l.warn("Undefined command: {}", rs);
				}
				response.getWriter().println("");
				return;
			}
			if (target.contains("/pixel")) {
				String cookie = GetRtbCookie(false, request, response, true);
				String starget = baseRequest.getOriginalURI();
				Controller.getInstance().publishPixel(starget, cookie);
				response.setContentType("image/bmp;charset=utf-8");
				response.setStatus(HttpServletResponse.SC_OK);
				baseRequest.setHandled(true);
				response.getWriter().println("");
				RTx.pixels++;
				return;
			}
			if (target.contains("/delpixel")) {
				String pixel = DeleteRtbCookie(request, response);
				response.setContentType("text/html;charset=utf-8");
				response.setStatus(HttpServletResponse.SC_OK);
				baseRequest.setHandled(true);
				response.getWriter().println(pixel);
				RTx.pixels++;
				return;
			}
			if (target.contains("/postback")) {
				String cookie = GetRtbCookie(false, request, response, false);
				Controller.getInstance().publishPostbackEvent(target, cookie);
				response.setContentType("image/bmp;charset=utf-8");
				response.setStatus(HttpServletResponse.SC_OK);
				baseRequest.setHandled(true);
				response.getWriter().println("");
				RTx.postbackevent++;
				return;
			}
			if (target.contains("/track")) {
				String cookie = GetRtbCookie(false, request, response, false);
				Controller.getInstance().publishVideoEvent(request, cookie);
				response.setContentType("image/bmp;charset=utf-8");
				response.setStatus(HttpServletResponse.SC_OK);
				baseRequest.setHandled(true);
				response.getWriter().println("");
				RTx.videoevent++;
				return;
			}
			if (target.contains("/vast")) {
				String vast = Controller.getInstance().getVastVideo(request);
				response.setContentType("text/xml; charset=UTF-8");
				response.setStatus(HttpServletResponse.SC_OK);
				baseRequest.setHandled(true);
				response.getWriter().println(vast);
				return;
			}
			if (target.contains("/redirect")) {
				String cookie = GetRtbCookie(false, request, response, false);
				String queryString = request.getQueryString();
				String params[] = null;
				if (queryString != null) params = queryString.split("url=");
				baseRequest.setHandled(true);
				Controller.getInstance().publishClick(target, cookie);
				if (params != null) {response.sendRedirect(URLDecoder.decode(params[1], "UTF-8"));}
				RTx.clicks++;
				return;
			}
			if (target.contains("pinger")) {
				response.setStatus(200);
				response.setContentType("text/html;charset=utf-8");
				baseRequest.setHandled(true);
				response.getWriter().println("OK");
				return;
			}
			if (target.contains("crossdomain.xml")) {
				response.setStatus(200);
				response.setContentType("text/html;charset=utf-8");
				baseRequest.setHandled(true);
				response.getWriter().println("OK");
				return;
			}
			if (target.contains("summary")) {
				response.setContentType("text/javascript;charset=utf-8");
				response.setStatus(HttpServletResponse.SC_OK);
				baseRequest.setHandled(true);
				response.getWriter().println(RTx.getSummary());
				return;
			}
			if (target.contains("favicon")) {
				RTx.handled--;
				response.setStatus(HttpServletResponse.SC_OK);
				baseRequest.setHandled(true);
				response.getWriter().println("");
				return;
			}
			if (RTx.ux != null) {
				baseRequest.setHandled(true);
				response.setStatus(404);
				l.warn("Error: wrong request for admin login: {}, target: {}", getIpAddress(request), target);
				RTx.error++;
			} else {
				UX admin = new UX();
				admin.handle(target, baseRequest, request, response);
				return;
			}
		} catch (Exception error) {
			error.printStackTrace();
			if (error.toString().contains("Parse")) {
if(br != null){
br.incrementErrors();
try {l.error("Error: Bad JSON from {}: {} ", br.getExchange(), error.toString());} catch(Exception e){e.printStackTrace();}
				}
			}
			RTx.error++;
			String exchange = target;
			if (x != null) {x.incrementErrors(); exchange = x.getExchange();}
			StringWriter errors = new StringWriter();
			error.printStackTrace(new PrintWriter(errors));
if (errors.toString().contains("fasterxml")){l.debug("PX:handle", "Error: bad JSON data from {}: {}", exchange, error.toString());}
			response.setStatus(RTx.NOBID_CODE);
		}
	}
static String GetRtbCookie(boolean debug, HttpServletRequest request, HttpServletResponse response, boolean makeNew) {
		Cookie[] cookies = request.getCookies();
		String domain = request.getServerName().replaceAll(".*\\.(?=.*\\.)", "");
		if (cookies != null) {
			for (int i = 0; i < cookies.length; i++) {
				Cookie c = cookies[i];
				if (debug) l.info("Cookie, name: {}, domain: {}, value: {}", c.getName(), c.getDomain(), c.getValue());
				if (c.getName().equals("root")) {
					if (debug) l.info("Found cooklie, Returning cookie: {}", c.getValue());
					return c.getValue();
				}
			}
		}
		if (cookies == null) {
			if (!makeNew) {
				if (debug) l.info("Cookie not found, and makenew is false, returning no-cookie");
				return "no-cookie";
			}
		}
		String value = UUID.randomUUID().toString();
		Cookie c = new Cookie("root", value);
		c.setDomain(domain);
		c.setMaxAge(RTx.TEN_YEARS);
		response.addCookie(c);
		if (debug)l.info("No cookie was found, so we make one, returning: {}, with domain: {}", c.getValue(), domain);
		return value;
	}
	static String DeleteRtbCookie(HttpServletRequest request, HttpServletResponse response) {
		Cookie[] cookies = request.getCookies();
		for (int i = 0; i < cookies.length; i++) {
			Cookie c = cookies[i];
			if (c.getName().equals("root")) {
				c.setMaxAge(0);
				response.addCookie(c);
				return "Deleted RTB cookie: " + c.getValue() + ". Restart your browser to take effect.";
			}
		}
		return "No RTB cookie found";
	}
	void handleJsAndCss(HttpServletResponse response, File file) throws Exception {
		byte fileContent[] = new byte[(int) file.length()];
		FileInputStream fin = new FileInputStream(file);
		int rc = fin.read(fileContent);
		if (rc != fileContent.length)throw new Exception("Incomplete read of " + file.getName());
		sendGzipResponse(response, new String(fileContent));
	}
	public static void sendGzipResponse(HttpServletResponse response, String html) throws Exception {
		try {
			byte[] bytes = compressGZip(html);
			response.addHeader("Content-Encoding", "gzip");
			int sz = bytes.length;
			response.setContentLength(sz);
			response.getOutputStream().write(bytes);
		} catch (Exception e) {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			response.getOutputStream().println("");
			e.printStackTrace();
		}
	}
	protected static byte[] compressGZip(String uncompressed) throws Exception {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		GZIPOutputStream gzos = new GZIPOutputStream(baos);
		byte[] uncompressedBytes = uncompressed.getBytes();
		gzos.write(uncompressedBytes, 0, uncompressedBytes.length);
		gzos.close();
		return baos.toByteArray();
	}
	private void dumpRequestInfo(String target, HttpServletRequest req) {
		int level = RTxCF.getInstance().logLevel;
		if (level != -6)return;
		Enumeration<String> headerNames = req.getHeaderNames();
		System.out.println("============================");
		System.out.println("Target: " + target);
		System.out.println("IP = " + getIpAddress(req));
		System.out.println("Headers:");
		while (headerNames.hasMoreElements()) {
			String headerName = headerNames.nextElement();
			Enumeration<String> headers = req.getHeaders(headerName);
			System.out.print(headerName + " = ");
			while (headers.hasMoreElements()) {
				String headerValue = headers.nextElement();
				System.out.print(headerValue);
				if (headers.hasMoreElements())
					System.out.print(", ");
			}
			System.out.println();
		}
		System.out.println("----------------------------");
	}
	boolean checkPercentage() {
		if (RTx.percentage.intValue() == 100) return true;
		int x = rand.nextInt(101);
		return x < RTx.percentage.intValue();
	}
	public String getIpAddress(HttpServletRequest request) {
		String ip = request.getHeader("x-forwarded-for");
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("Proxy-Client-IP");
		}
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getHeader("WL-Proxy-Client-IP");
		}
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
			ip = request.getRemoteAddr();
		}
		ip += ":" + request.getRemotePort();
		return ip;
	}
}
@MultipartConfig
class UX extends PX {
private static final MultipartConfigElement MULTI_PART_CONFIG = new MultipartConfigElement(System.getProperty("java.io.tmpdir"));
private static final RTxCF config = RTxCF.getInstance();
Random rand = new Random();
static final Logger l = LoggerFactory.getLogger(UX.class);
@Override
public void handle(String target, Request baseRequest, HttpServletRequest request, HttpServletResponse response)throws IOException, ServletException {
		InputStream body = request.getInputStream();
		String type = request.getContentType();
		String json = "{}";
		RTx.handled++;
		baseRequest.setHandled(true);
		boolean isGzip = false;
		response.setHeader("X-INSTANCE", config.instanceName);
		System.out.println("target path : " + target);
		if(RTx.trace)l.info("Trace: {}", target);		
		try {
			type = null;
			if (target.equals("/")) target = RTxCF.indexPage;
			int x = target.lastIndexOf(".");
			if (x >= 0) {type = target.substring(x);}
			if (type != null) {
				type = type.toLowerCase().substring(1);
				type = MimeTypes.substitute(type);
				response.setContentType(type);
				File f = new File("./bin/www/" + target);
				if (!f.exists()) {
						f = new File(target);
						if (!f.exists()) {
							f = new File("." + target);
							if (!f.exists()) {
								response.setStatus(HttpServletResponse.SC_NOT_FOUND);
								baseRequest.setHandled(true);
								System.out.println("======= CANT FIND: ========> " + target);
								return;
							}
						}
				}
				target = f.getAbsolutePath();
				if (!target.endsWith("html")) {
					if (target.endsWith("css") || target.endsWith("js")) {
						response.setStatus(HttpServletResponse.SC_OK);
						baseRequest.setHandled(true);
						handleJsAndCss(response, f);
						return;
					}
					FileInputStream fis = new FileInputStream(f);
					OutputStream out = response.getOutputStream();
					while (true) {
						int bytedata = fis.read();
						if (bytedata == -1) {break;}
						try {out.write(bytedata);} catch (Exception error) {break;}
					}
					fis.close();
					try {out.close();} catch (Exception error) {System.err.println("");}
					return;
				}
			}
String page = Charset.defaultCharset().decode(ByteBuffer.wrap(Files.readAllBytes(Paths.get(target)))).toString();
			page = SSI.convert(page);
			page = Env.substitute(page);
			response.setContentType("text/html");
			response.setStatus(HttpServletResponse.SC_OK);
			baseRequest.setHandled(true);
			sendGzipResponse(response, page);
		} catch (Exception err) {
			System.out.println("-----> Encounted an unexpected target: '" + target + "' in the ux, will return code 200");
			response.setStatus(HttpServletResponse.SC_OK);
			baseRequest.setHandled(true);
		}
	}
}
class RTXstop{public void rtxstop(){Runtime.getRuntime().addShutdownHook(new Thread(){@Override public void run(){RTx.rtxstop();}});RTx.l.info("Shut Down Hook Attached");}}

class SSI {
	private static final String PREAMBLE = "<!--#include virtual=\"";
	public static String convert(String page) throws Exception {
		if (page.contains(PREAMBLE)) { 
			StringBuilder sb = new StringBuilder(page);
			while(getTagValues(sb));
			page = sb.toString();
		}
		return page;
	}
	private static boolean getTagValues(StringBuilder buf) {
		int start = buf.indexOf(PREAMBLE);
		int stop = buf.indexOf("-->",start);
		if (start < 0 || stop < 0)return false;
		String code = new String(buf.substring(start + PREAMBLE.length(), stop));
		int tail = code.indexOf("\"");
		code = code.substring(0, tail);
		if (!code.startsWith("bin/www")) {
			code = "bin/www/" + code;
		}
		String inner  = null;
		try {
			inner = Charset
				.defaultCharset()
				.decode(ByteBuffer.wrap(Files.readAllBytes(Paths
						.get(code)))).toString();
			buf.replace(start, stop + 3, inner);
		} catch(Exception error) {
			error.printStackTrace();
			return false;
		}
		if (start != 0 && buf.length() < start + 1) {
			if (buf.charAt(start) == '\n' && buf.charAt(start - 1) == '\n')
				buf.replace(start - 1, start + 1, "\n");
		}
		return true;
	}
}
