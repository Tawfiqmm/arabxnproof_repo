package q.x.rtx.conf;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Constructor;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import com.amazonaws.ClientConfiguration;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.GetObjectTaggingRequest;
import com.amazonaws.services.s3.model.GetObjectTaggingResult;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.amazonaws.services.s3.model.Tag;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.Sets;
import q.x.cx.CxC;
import q.x.cx.Cx;
import q.x.cx.CxCF;
import q.x.rtx.qps.DeadmanSwitch;
import q.x.rtx.qps.RTx;
import q.x.rtx.filter.blocks.Bloom;
import q.x.rtx.filter.blocks.LookingGlass;
import q.x.rtx.filter.blocks.Membership;
import q.x.rtx.filter.blocks.NavMap;
import q.x.rtx.filter.blocks.ProportionalEntry;
import q.x.rtx.ix.adx.AdxGeoCodes;
import q.x.rtx.ix.appnexus.Appnexus;
import q.x.rtx.filter.fraud.AnuraClient;
import q.x.rtx.filter.fraud.ForensiqClient;
import q.x.rtx.filter.fraud.FraudIF;
import q.x.rtx.filter.fraud.MMDBClient;
import q.x.rtx.filter.geo.GeoTag;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;
import q.x.rtx.nx.cache.shared.BidCachePool;
import q.x.rtx.nx.cache.shared.CampaignCache;
import q.x.rtx.nx.cache.shared.FrequencyGoverner;
import q.x.rtx.nx.cache.shared.TokenData;
import q.x.rtx.nx.state.tools.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RTxCF {
	public static final int REQUEST_STRATEGY_ALL = 0;
	public static final int REQUEST_STRATEGY_BIDS = 1;
	public static final int REQUEST_STRATEGY_WINS = 2;
	public static int TOKENTIMEOUT = 30;
	public String mapstoredriver = null;
	public String mapstorejdbc = null;
	public Integer backups = 1;
	public static String indexPage = "/index.html";
	static volatile RTxCF theInstance;
	public static String ipAddress = null;
	public static int concurrency = 1;
	public GeoTag geoTagger = new GeoTag();
	JJS shell;
	public int port = 8088;
	public int sslPort = 8089;
	public String shard = "";
	public String url;
	public int logLevel = 4;
	public boolean printNoBidReason = false;
	public long timeout = 80;
	public static String instanceName = "default";
	public static volatile Map<String, String> seats;
	public List<Map> seatsList;
	public List<Map> filesList;
	public volatile int swarmPort;
	public volatile Set<String> overrideExchanges = null;
	public volatile List<Campaign> overrideList = new ArrayList<Campaign>();
	public Map template = new HashMap();
	public String vastUrl;
	public String postbackUrl;
	public String eventUrl;
	public String pixelTrackingUrl;
	public String winUrl;
	public String redirectUrl;
	public int ttl = 300;
	public List<String> initialLoadlist;
	public List<String> macros = new ArrayList<String>();
	public Map<String, String> masterTemplate = new HashMap();
	public String fileName;
	public SSL ssl;
	public String password;
	public MyJedisPool jedisPool;
	public static AmazonS3 s3;
	public static String s3_bucket;
	public int adminPort = 0;
	public boolean adminSSL = false;
	public static FraudIF forensiq;
	public static volatile NavMap masterCidr = null;
	public volatile String VIDEOEVENTS_CHANNEL = null;
	public volatile String POSTBACKEVENTS_CHANNEL = null;
	public volatile String BIDS_CHANNEL = null;
	public volatile String WINS_CHANNEL = null;
	public volatile String REQUEST_CHANNEL = null;
	public volatile String UNILOGGER_CHANNEL = null;
	public volatile String CLICKS_CHANNEL = null;
	public volatile String NOBIDS_CHANNEL = null;
	public volatile String FORENSIQ_CHANNEL = null;
	public volatile String PERF_CHANNEL = null;
	public volatile String PIXELS_CHANNEL = null;
	public volatile static String RESPONSES_RECEIVE = null;
	public volatile static String REASONS_CHANNEL = null;
	public volatile static boolean multibid = false;
	transient volatile Map<String, String> systemMacros = new HashMap();
	public volatile static int requstLogStrategy = REQUEST_STRATEGY_ALL;
	public volatile static ZkConnect zk;
	public volatile List<String> commandAddresses = new ArrayList<String>();
	public static final int STRATEGY_HEURISTIC = 0;
	public static final int STRATEGY_MAX_CONNECTIONS = 1;
        public Map hzConfig;
	public volatile boolean pauseOnStart = false;
	public volatile Map verbosity;
	public Map geotags;
	public volatile DeadmanSwitch deadmanSwitch;
	String deadmanKey = null;
	public volatile long throttle = 100;
	static final Logger logger = LoggerFactory.getLogger(RTxCF.class);
	@JsonIgnore
	transient public String SMAATOclickurl = "";
	@JsonIgnore
	transient public String SMAATOimageurl = "";
	@JsonIgnore
	transient public String SMAATOtooltip = "";
	@JsonIgnore
	transient public String SMAATOadditionaltext = "";
	@JsonIgnore
	transient public String SMAATOpixelurl = "";
	@JsonIgnore
	transient public String SMAATOtext = "";
	@JsonIgnore
	transient public String SMAATOscript = "";
	static volatile String myIpAddress = null;
	Shadow shadow;
	private RTxCF() throws Exception{}
	public static void reset() {
		theInstance = null;
	}
	public void initialize(String fileName) throws Exception {
		this.fileName = fileName;
		initialize(fileName, "", null);
	}
	public void initialize(String path, String shard, String exchanges) throws Exception {
		this.fileName = path;
		logger.info("Initialization, path: {}, shard: {}, exchanges: {}",path,shard,exchanges);
		printEnvironment();
		Map<String, String> env = System.getenv();
		if (env.get("EXCHANGES") != null || exchanges != null) {
			String str = env.get("EXCHANGES");
			if (exchanges != null)
				str = exchanges;
			String[] parts = str.split(",");
			overrideExchanges = Sets.newHashSet(parts);
			logger.warn("*** Exchanges configured in config file are restricted by EXCHANGES environment to this: {}",
					overrideExchanges);
		}
		this.shard = shard;
		this.port = port;
		this.sslPort = sslPort;
		java.net.InetAddress localMachine = null;
		String useName = null;
		try {
			localMachine = java.net.InetAddress.getLocalHost();
			ipAddress = localMachine.getHostAddress();
			useName = localMachine.getHostName();
		} catch (Exception error) {
			useName = getIpAddress();
		}

		if (shard == null || shard.length() == 0)
			instanceName = useName;
		else
			instanceName = shard + ":" + useName;
		Files.createDirectories(Paths.get("bin/www/temp"));
		logger.info("PATH AT THIS POINT: {}", path);
		setupS3OrMinio();
		
		var str = getConfig(path);
		Map<?, ?> m = DbTools.mapper.readValue(str, Map.class);
		seats = new HashMap<String, String>();
		if (m.get("lists") != null) {
			filesList = (List) m.get("lists");
			initializeLookingGlass(filesList);
		}
		if (LookingGlass.symbols.get("@MASTERCIDR") != null) {
			Object x = LookingGlass.symbols.get("@MASTERCIDR");
			if (x != null) {
				if (x instanceof NavMap) {
					masterCidr = (NavMap) x;
					logger.info("*** Master Blacklist is set to: {}",x);
				} else {
					logger.error("*** Master CIDR '@MASTERCIDR' is  the wrong classtype {}", x.getClass().getName());
					logger.error("*** Master CIDR blocking is disabled ***");
				}
			}
		} else
			logger.info("*** Master Blacklist is not set");
		if (m.get("ssl") != null) {
			Map x = (Map) m.get("ssl");
			ssl = new SSL();
			ssl.setKeyManagerPassword = (String) x.get("setKeyManagerPassword");
			ssl.setKeyStorePassword = (String) x.get("setKeyStorePassword");
			ssl.setKeyStorePath = (String) x.get("setKeyStorePath");
		}
		seatsList = (List<Map>) m.get("seats");
		for (int i = 0; i < seatsList.size(); i++) {
			Map x = seatsList.get(i);
			instanceBidRequest(x);
		}
		String gdpr = (String) m.get("GDPR_MODE");
		if (gdpr != null && gdpr.length() > 0) {
			RTx.GDPR_MODE = Boolean.parseBoolean(gdpr);
		}
		if (m.get("hazelcast") != null) {
			Map<String,Object> hazel = (Map)m.get("hazelcast");
			mapstoredriver = (String)hazel.get("mapstoredriver");
			mapstorejdbc = (String)hazel.get("mapstorejdbc");
			backups = Integer.valueOf((String)hazel.get("backupCount"));
			if (hazel.get("hzConfig") != null) {
				hzConfig = (Map) hazel.get("hzConfig");
			}
		}	
		Map<String, String> fraud = (Map) m.get("fraud");
		if (fraud != null && !fraud.get("type").equals("")) {
			if (fraud.get("type").equalsIgnoreCase("Forensiq")) {
				logger.info("*** Fraud detection is set to Forensiq");
				ForensiqClient.key = fraud.get("ck");
				if (!fraud.get("threshhold").equals(""))
					ForensiqClient.threshhold = Integer.parseInt(fraud.get("threshhold"));

				if (!fraud.get("endpoint").equals(""))
					ForensiqClient.endpoint = fraud.get("endpoint");

				if (!fraud.get("bidOnError").equals(""))
					ForensiqClient.bidOnError = Boolean.parseBoolean(fraud.get("bidOnError"));
				if (!fraud.get("connections").equals(""))
					ForensiqClient.getInstance().connections = Integer.parseInt(fraud.get("connections"));

				forensiq = ForensiqClient.build();
			} else if (fraud.get("type").equalsIgnoreCase("Anura")) {
				logger.info("*** Fraud detection is set to Anura");
				AnuraClient.key = fraud.get("ck");
				if (!fraud.get("threshhold").equals(""))
					AnuraClient.threshhold = Integer.parseInt(fraud.get("threshhold"));

				if (!fraud.get("endpoint").equals(""))
					AnuraClient.endpoint = fraud.get("endpoint");

				if (!fraud.get("bidOnError").equals(""))
					AnuraClient.bidOnError = Boolean.parseBoolean(fraud.get("bidOnError"));

				if (!fraud.get("connections").equals(""))
					AnuraClient.getInstance().connections = Integer.parseInt(fraud.get("connections"));

				forensiq = AnuraClient.build();
			} else if (fraud.get("type").equalsIgnoreCase("MMDB")) {
				logger.info("*** Fraud detection is set to MMDB");
				String db = (String) fraud.get("endpoint");
				if (db == null) {
					throw new Exception("No fraud db specified for MMDB");
				}
				MMDBClient fy;
				try {
					fy = MMDBClient.build(db);
				} catch (Error error) {
					throw error;
				}
				if (!fraud.get("bidOnError").equals("")) {
					fy.bidOnError = Boolean.parseBoolean(fraud.get("bidOnError"));
				}
				forensiq = fy;
			}
		}else{logger.info("*** NO Fraud detection");}
		var cx = (Map)m.get("cx");
		m = (Map) m.get("app");
		if (m.get("geopatch") != null) {
			String fileName = (String)m.get("geopatch");
			if (!fileName.equals("")) {
				GeoPatch.getInstance(fileName);
				logger.info("*** GEOPATCH DB set to: {} ",fileName);
			} else
				logger.info("*** GEOPATCH DB IS NOT SET");
		} else
			logger.info("*** GEOPATCH DB IS NOT SET");
		if (m.get("indexPage") != null)
			indexPage = (String) m.get("indexPage");
		if (m.get("throttle") != null) {
			String key = (String) m.get("throttle");
			throttle = Long.parseLong(key);
		}
		if (m.get("trace") != null) {
			String strace = (String) m.get("trace");
			if (strace.equalsIgnoreCase("true"))
				RTx.trace = true;
			else
				RTx.trace = false;
		}
		if (m.get("concurrency") != null) {
			String mstr = (String) m.get("concurrency");
			concurrency = Integer.parseInt(mstr);
		}

		if (m.get("systemMacros") != null) {
			systemMacros = (Map<String, String>) m.get("systemMacros");

			for (String name : systemMacros.keySet()) {
				String what = systemMacros.get(name);
				what = Env.substitute(what);
				systemMacros.put(name, what);
				MacroProcessing.addMacro(name);
			}
		}

		password = (String) m.get("password");
		if (m.get("threads") != null) {
			String mstr = (String) m.get("threads");
			RTx.threads = Integer.parseInt(mstr);
		}
		if (m.get("adminPort") != null) {
			String mstr = (String) m.get("adminPort");
			adminPort = (Integer) Integer.parseInt(mstr);
		}
		if (m.get("adminSSL") != null) {
			adminSSL = (Boolean) m.get("adminSSL");
		}
		if (m.get("tokenTimeout") != null) {
			TOKENTIMEOUT = (Integer)m.get("tokenTimeout");
		}
		String strategy = (String) m.get("strategy");
		if (strategy != null && strategy.equals("heuristic"))
			RTx.strategy = STRATEGY_HEURISTIC;
		else
			RTx.strategy = STRATEGY_MAX_CONNECTIONS;
		if (m.get("nobid-reason") != null)
			printNoBidReason = Boolean.parseBoolean((String) verbosity.get("nobid-reason"));
		template = (Map) m.get("template");
		if (template == null) {
			throw new Exception("No template defined");
		}
		encodeTemplates();
		encodeTemplateStubs();
		geotags = (Map) m.get("geotags");
		if (geotags != null) {
			String states = (String) geotags.get("states");
			String codes = (String) geotags.get("zipcodes");
			geoTagger.initTags(states, codes);
		}
		Boolean bValue = false;
		bValue = (Boolean) m.get("stopped");
		if (bValue != null && bValue == true) {
			RTx.stopBidder();
			pauseOnStart = true;
		}
		Map redis = (Map) m.get("redis");
		if (redis != null) {
			Integer rsize = (Integer) redis.get("pool");
			if (rsize == null)
				rsize = 64;
			String host = (String) redis.get("host");
			Integer rport = (Integer) redis.get("port");
			if (rport == null)
				rport = 6379;
			MyJedisPool.host = host;
			MyJedisPool.port = rport;
			jedisPool = new MyJedisPool(1000, 1000, 5);
			logger.info("*** JEDISPOOL = {}/{}/{} {}", jedisPool, host, rport, rsize);
		}
		Map<String,String> pubsub = (Map) m.get("pubsub");
		if (pubsub == null) {
			throw new Exception("Pubsub is mot configured!");
		}

		String value = null;
		Double dValue = 0.0;
		bValue = false;

		/**
		 * Pubsub
		 */
		if ((value = pubsub.get("videoevents")) != null)
			VIDEOEVENTS_CHANNEL = value;
		if ((value = pubsub.get("postbackevents")) != null)
			POSTBACKEVENTS_CHANNEL = value;
		if ((value = pubsub.get("bidchannel")) != null)
			BIDS_CHANNEL = value;
		if ((value =  pubsub.get("nobidchannel")) != null)
			NOBIDS_CHANNEL = value;
		if ((value = pubsub.get("winchannel")) != null)
			WINS_CHANNEL = value;
		if ((value = pubsub.get("requests")) != null)
			REQUEST_CHANNEL = value;
		if ((value = pubsub.get("unilogger")) != null)
			UNILOGGER_CHANNEL = value;
		if ((value =  pubsub.get("clicks")) != null)
			CLICKS_CHANNEL = value;
		if ((value = pubsub.get("pixels")) != null)
			PIXELS_CHANNEL = value;
		if ((value = pubsub.get("fraud")) != null)
			FORENSIQ_CHANNEL = value;

		String test = pubsub.get("frequencygoverner");
		if (test != null && test.equals("true"))
			FrequencyGoverner.silent = false;
		else
			FrequencyGoverner.silent = true;

		if ((value = pubsub.get("status")) != null)
			PERF_CHANNEL = value;

		if ((value = pubsub.get("reasons")) != null)
			REASONS_CHANNEL = value;

		/////////////////////////////////////////////////////////////////////

		if (pubsub.get("requeststrategy") != null) {
			strategy = pubsub.get("requeststrategy");
			if (strategy.equalsIgnoreCase("all") || strategy.equalsIgnoreCase("requests"))
				requstLogStrategy = REQUEST_STRATEGY_ALL;
			else if (strategy.equalsIgnoreCase("bids"))
				requstLogStrategy = REQUEST_STRATEGY_BIDS;
			else if (strategy.equalsIgnoreCase("WINS"))
				requstLogStrategy = REQUEST_STRATEGY_WINS;
			else {
				if (strategy.contains(".") == false) {
					int n = Integer.parseInt(strategy);
					ExchangeLogLevel.getInstance().setStdLevel(n);
				} else {
					Double perc = Double.parseDouble(strategy);
					ExchangeLogLevel.getInstance().setStdLevel(perc.intValue());
				}
			}
		}
		/********************************************************************/

		vastUrl = (String) m.get("vasturl");
		if (vastUrl == null) {
			vastUrl = "http://localhost:8088/vast";
			logger.error("No vasturl is set, it will be set to localhost, which will NOT work in production");
		}

		postbackUrl = (String) m.get("postbackurl");
		if (postbackUrl == null) {
			postbackUrl = "http://localhost:8088/postback";
			logger.error("No postback is set, it will be set to localhost, which will NOT work in production");
		}

		eventUrl = (String) m.get("eventurl");
		if (eventUrl == null) {
			eventUrl = "http://localhost:8088/track";
			logger.error("No eventurl is set, it will be set to localhost, which will NOT work in production");
		}

		pixelTrackingUrl = (String) m.get("pixel-tracking-url");
		winUrl = (String) m.get("winurl");
		redirectUrl = (String) m.get("redirect-url");
		if (m.get("ttl") != null) {
			ttl = (Integer) m.get("ttl");
		}

		if (m.get("demodb") != null) {
			String demodb = (String) m.get("demodb");
			if (demodb.length() > 0) {
				readDatabaseIntoCache(demodb);
			}
		}
		
		if (winUrl.contains("localhost")) {
			logger.warn("*** WIN URL IS SET TO LOCALHOST, NO REMOTE ACCESS WILL WORK FOR WINS ***");
		}
		
		
        RTx.getSharedInstance();
		if (m.get("deadmanswitch") != null) {
			deadmanKey = (String) m.get("deadmanswitch");
			if (deadmanKey.equalsIgnoreCase("NONE"))
				deadmanKey = null;
		}
CxC.getInstance();
if(cx==null){logger.error("No cx is defined, not allowed.");RTx.rtxstop();return;}	
		CxCF.getInstance(cx);		
		shadow = Cx.getInstance().shadow;        
        for (int i=0;i<10;i++) {
        	if (BidCachePool.ready())
        		break;
        	else
        		Thread.sleep(1000);
        }
        if (!BidCachePool.ready()) {
        	logger.error("Hazelcast structures in the BidCachePool are not ready");
        	System.exit(1);
        }
		if (deadmanKey != null) {
			deadmanSwitch = new DeadmanSwitch(deadmanKey);
			deadmanSwitch.start();
			ScheduledExecutorService deadman = Executors.newScheduledThreadPool(1);
	        deadman.scheduleAtFixedRate(() -> {
	            try {
	            	if (RTx.isLeader()) {
	            		if (!BidCachePool.getInstance().ready())
	            			Thread.sleep(1000);;
	            			
	            		deadmanSwitch.updateKey(deadmanKey);
	            	}
	            } catch (Exception e) {
	                e.printStackTrace();
	                System.exit(1);
	            }
	        }, 0L, 30000, TimeUnit.MILLISECONDS); 
		}
	}
	
	void setupS3OrMinio() {
		String accessKey = Env.GetEnvironment("AWSACCESSKEY", null);
		if (accessKey != null) {
			String secretAccessKey = Env.GetEnvironment("AWSSECRETKEY", null);
			String endPoint = Env.GetEnvironment("S3ENDPOINT", null);
			String region = Env.GetEnvironment("S3REGION", null);
			if (region == null)
				region = Regions.US_WEST_2.getName();
			
			logger.info("AWSACCESSKEY: {}",accessKey);
			logger.info("AWSSECRETKEY: {}",secretAccessKey);
			logger.info("S3REGION: {}", region);
			ClientConfiguration cf = new ClientConfiguration();

			BasicAWSCredentials creds = new BasicAWSCredentials(accessKey, secretAccessKey);
			
			if (endPoint == null) {
				logger.info("Using AWS S3");
				s3 = AmazonS3ClientBuilder.standard().withClientConfiguration(cf)
					.withCredentials(new AWSStaticCredentialsProvider(creds)).withRegion(Regions.fromName(region))
					.build();
			} else {
				logger.info("Using MINIO S3");
				ClientConfiguration clientConfiguration = new ClientConfiguration();
		        clientConfiguration.setSignerOverride("AWSS3V4SignerType");

				s3 = AmazonS3ClientBuilder
		                .standard()
		                .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(endPoint, Regions.US_EAST_1.name()))
		                .withPathStyleAccessEnabled(true)
		                .withClientConfiguration(clientConfiguration)
		                .withCredentials(new AWSStaticCredentialsProvider(creds))
		                .build();
			}
		} else
			logger.warn("S3 AWSACCESSKEY not set, so no S3!");
	}
	public String getConfig(String path) throws Exception {
		String str = "";
		if (!path.startsWith("s3://")) {
			byte[] encoded = Files.readAllBytes(Paths.get(path));
			str = Charset.defaultCharset().decode(ByteBuffer.wrap(encoded)).toString();
		} else {
			if (s3 == null) {
				logger.error("S3 is not configured, cannot continue.");
				Thread.sleep(1000);
				System.exit(1);
			}
			path = path.substring(5);
			Map<String,String> map = getS3Components(path);

			var object = s3.getObject(map.get("bucket"),  map.get("key"));
			var inputStream = object.getObjectContent();
			BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
	        String line = null;
	        while ((line = reader.readLine()) != null) {
	           str += line + "\n";
	        }		
		}
		str = Env.substitute(str);
		System.out.println(str);
		
		return str;
	}
	public static InputStream getS3InputStream(String path) throws Exception {
		Map<String,String> map = getS3Components(path);
		var object = s3.getObject(map.get("bucket"),  map.get("key"));
		InputStream is = object.getObjectContent();
		return is;
	}
	public static String readS3(String path) throws Exception {
		Map<String,String> map = getS3Components(path);
		var object = s3.getObject(map.get("bucket"),  map.get("key"));
		InputStream is = object.getObjectContent();
		BufferedReader reader = new BufferedReader(new InputStreamReader(is));
		StringBuilder out = new StringBuilder();
		String line;
		while ((line = reader.readLine()) != null) {
			out.append(line);
			out.append("\n");
		}
		return out.toString();
	}
	public static Map<String,String> getS3Components(String path) {
		String [] parts = path.split("/");
		var key = parts[0].trim();			// this is the key
		String s3path = null;
		if (parts.length == 2)
			s3path = parts[1].trim();
		else {
			s3path = "";
			for (int i=1;i<parts.length-1;i++) {
				s3path += parts[i] + "/";
			}
			s3path += parts[parts.length-1];
		}
		Map<String,String> x = new HashMap<>();
		x.put("bucket",parts[0]);
		x.put("key",s3path);
		return x;
	}

	void printEnvironment() throws Exception {

		String[] args = new String[] { "FREQGOV", "HOSTNAME", "BROKERLIST", "PUBSUB", "WIN", "PIXEL", "VIDEO", "BID",
				"EXTERNAL", "PUBPORT", "SUBPORT", "INITPORT", "TRACE", "THREADS", "CONCURRENCY", "ADMINPORT", "PORT",
				"REQUESTSTRATEGY", "ACCOUNTING", "THROTTLE", "IPADRESS", "TRACKER", "BROKERLIST", "NOBIDREASON" };

		String[] macros = { "pixel_tracker", "redirect_tracker", "postback_tracker", "event_tracker",
				"pixel-tracking-url", "winurl", "redirect-url", "vasturl", "eventurl", "postbackurl" };

		Map<String, String> env = System.getenv();
		logger.info("************* ENVIROMENT VARIABLES SET ******************");
		for (String envName : env.keySet()) {
			logger.info("ENVIRONMENT: " + envName + "\t" + env.get(envName));
		}
		logger.info("*********************************************************");
		logger.info("***************** SUBSTITUTIONS **************************");
		for (String s : args) {
			String addr = s + ":\t$" + s;
			String address = Env.substitute(addr);
			logger.info(address);
		}
		logger.info("*********************************************************");
		logger.info("******************* MACRO TESTS **************************");
		logger.info("{redirect_url} = {}", redirectUrl);
		logger.info("{event_url} = {}", eventUrl);
		logger.info("{vast_url} = {}", vastUrl);
		logger.info("{postback_url} = {}", postbackUrl);
		logger.info("{win_url} = {}", winUrl);
		logger.info("**************** SYSTEM MACROS ***************************");
		systemMacros.forEach((k,v)->{logger.info("{} = {}",k, v);});
		logger.info("**********************************************************");
		logger.info("GDPR Mode = " + RTx.GDPR_MODE);
	}
	public  Map<String,String> getEnvironment() throws Exception {
		Map<String,String> m = new HashMap<>();
		String[] args = new String[] { "$EXTERNAL" };
		for (String s : args) {
			String address = Env.substitute(s);
			m.put(s, address);
		}
		if (pixelTrackingUrl != null) 
			m.put("{pixel_url}",pixelTrackingUrl);
		if (redirectUrl != null)
			m.put("{redirect_url}", redirectUrl);
		if (eventUrl != null)
			m.put("{event_url}", eventUrl);
		if(vastUrl != null)
			m.put("{vast_url}",vastUrl);
		if (postbackUrl != null)
			m.put("{postback_url}",postbackUrl);
		if (winUrl != null)
			m.put("{win_url}",winUrl);
		m.put("{external}",Env.substitute("$EXTERNAL"));
		
		systemMacros.forEach((k,v)->{
			m.put(k, v);
		});
		
		return m;
	}

	public static String getHostFrom(String address) {
		String s = address.replaceAll("tcp://", "");
		int i = s.indexOf(":");
		if (i >= 0)
			return s.substring(0, i);
		else
			return s;
	}

	public static int getPortFrom(String address) {
		address = address.replaceAll("tcp://", "");
		int i = address.indexOf(":");
		if (i < 0)
			return -1;
		address = address.substring(i + 1);
		i = address.indexOf("&");
		if (i > 0)
			address = address.substring(0, i);
		return Integer.parseInt(address);
	}
	public static String GetIpAddressFromInterface(String address) throws Exception {
		int i = address.indexOf("$IPADDRESS");
		if (i < 0)
			return address;

		if (address.charAt(i + 10) == '#') {
			String chunk = address.substring(i + 12);
			int j = chunk.indexOf("#");
			if (j < 0)
				address = address.replace("$IPADDRESS", Performance.getInternalAddress());
			else {
				String key = address.substring(i, i + 13 + j);
				String[] parts = key.split("#");
				address = address.replace(key, Performance.getInternalAddress(parts[1]));
			}
		} else {
			address = address.replace("$IPADDRESS", Performance.getInternalAddress());
		}
		return address;
	}
	public String getMacroDefinition(String macro){return systemMacros.get(macro);}
	public String replaceAllSystemMacros(String input) {
		StringBuilder sb = new StringBuilder(input);
		systemMacros.forEach((k,v)->{
			MacroProcessing.replaceAll(sb, k, v);
		});
		return sb.toString();
	}
	public String requstLogStrategyAsString() {
		switch (requstLogStrategy) {
		case REQUEST_STRATEGY_ALL:
			return "all";
		case REQUEST_STRATEGY_BIDS:
			return "bids";
		case REQUEST_STRATEGY_WINS:
			return "wins";
		default:
		}
		return "all";
	}

	public void processDirectory(AmazonS3 s3, ObjectListing listing, String bucket) throws Exception {

		double time = System.currentTimeMillis();
		ExecutorService executor = Executors.newFixedThreadPool(16);

		int count = 0;

		for (S3ObjectSummary objectSummary : listing.getObjectSummaries()) {
			if ("STANDARD".equalsIgnoreCase(objectSummary.getStorageClass())) {
				long size = objectSummary.getSize();
				logger.debug("*** Processing S3 {}, size: {}", objectSummary.getKey(), size);
				S3Object object = s3.getObject(new GetObjectRequest(bucket, objectSummary.getKey()));

				String bucketName = object.getBucketName();
				String keyName = object.getKey();

				GetObjectTaggingRequest request = new GetObjectTaggingRequest(bucketName, keyName);
				GetObjectTaggingResult result = s3.getObjectTagging(request);
				List<Tag> tags = result.getTagSet();
				String type = null;
				String name = null;

				if (tags.isEmpty()) {
					object.close();
					logger.warn("Error, S3 object: {} has no tags", keyName);
				} else {
					for (Tag tag : tags) {
						String key = tag.getKey();
						String value = tag.getValue();

						if (key.equals("type")) {
							type = value;
						}

						if (key.equals("name")) {
							name = value;
						}
					}

					if (name == null) {
						object.close();
						throw new Exception("Error: " + keyName + " is missing a name tag");
					}
					if (name.contains(" ")) {
						object.close();
						throw new Exception("Error: " + keyName + " has a name attribute with a space in it");
					}
					if (type == null) {
						object.close();
						throw new Exception("Error: " + keyName + " has no type tag");
					}

					if (!name.startsWith("$"))
						name = "$" + name;

					// The runnable will call object.close();
					Runnable w = new AwsWorker(type, name, object, size);
					executor.execute(w);

					count++;
				}
			}
		}
		executor.shutdown();
		executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);

		time = System.currentTimeMillis() - time;
		time = time / 60000;
		logger.info("Initialized all {} S3 objects in {} minutes", count, time);
	}
	public static void instanceBidRequest(Map x) throws Exception {
		String seatId = (String) x.get("id");
		String className = (String) x.get("bid");
		int k = className.indexOf("=");
		String parts[] = new String[2];
		String uri = className.substring(0, k);
		className = className.substring(k + 1);
		String[] options = null;

		/**
		 * set up any options on the class string
		 */
		if (className.contains("&")) {
			parts = className.split("&");
			className = parts[0].trim();
			options = parts[1].split(",");
			for (int ind = 0; ind < options.length; ind++) {
				options[ind] = options[ind].trim();
			}
		}

		String[] tags = uri.split("/");
		String exchange = tags[tags.length - 1];

		String name = (String) x.get("name");
		if (name == null)
			name = exchange;

		String id = (String) x.get("id");
		seats.put(name, id);

		className = className.replace("=", "");
		logger.info("Configuring {} for {}",className,name);
		try {
			Class<?> c = Class.forName(className);

			BidRequest br = (BidRequest)  (Class.forName(className)).getDeclaredConstructor().newInstance();
			//BidRequest br = (BidRequest) c.newInstance();
			if (br == null) {
				throw new Exception("Could not make new instance of: " + className);
			}

			/**
			 * Handle generic-ized and virtual exchanges
			 */
			if (className.contains("Generic") || className.contains("Virtual")) {
				br.setExchange(exchange);
				br.usesEncodedAdm = true;
			}

			Map extension = (Map) x.get("extension");
			if (extension != null)
				br.handleConfigExtensions(extension);

			RTx.exchanges.put(uri, br);

			if (parts[0] != null) {
				for (int ind = 1; ind < parts.length; ind++) {
					String option = parts[ind];
					String[] tuples = option.split("=");
					switch (tuples[0]) {
					case "usesEncodedAdm":
						br.usesEncodedAdm = true;
						break;
					case "!usesEncodedAdm":
						br.usesEncodedAdm = false;
						break;
					case "rlog":
						Double rlog = Double.parseDouble(tuples[1]);
						ExchangeLogLevel.getInstance().setExchangeLogLevel(name, rlog.intValue());
						break;
					case "useStrings":
						break;
					case "!useStrings":
						break;
					case "!usesPiggyBackWins":
						break;
					case "usesPiggyBackWins":
						BidRequest.setUsesPiggyBackWins(name);
						break;
						
					case "!usesGzipResponse":
						br.usesGzipResponse = false;
						break;		
					case "usesGzipResponse":
						br.usesGzipResponse = true;
						break;
						
					default:
						System.err.println("Unknown request: " + tuples[0] + " in definition of " + className);
					}
				}
			}

			/**
			 * Appnexus requires additional support for ready, pixel and click
			 */
			if (className.contains("Appnexus")) {
				RTx.exchanges.put(uri + "/ready", new Appnexus(Appnexus.READY));
				RTx.exchanges.put(uri + "/pixel", new Appnexus(Appnexus.PIXEL));
				RTx.exchanges.put(uri + "/click", new Appnexus(Appnexus.CLICK));
				RTx.exchanges.put(uri + "/delivered", new Appnexus(Appnexus.DELIVERED));
				Appnexus.seatId = seatId;
			}

		} catch (Exception error) {
			System.err.println("Error configuring exchange: " + name + ", error = ");
			throw error;
		}
	}

	public int requstLogStrategyAsInt(String x) {
		switch (x) {
		case "all":
			return REQUEST_STRATEGY_ALL;
		case "bids":
			return REQUEST_STRATEGY_BIDS;
		case "wins":
			return REQUEST_STRATEGY_WINS;
		}
		return REQUEST_STRATEGY_ALL;
	}

	public void initializeLookingGlass(List<Map> list)  {
		for (Map m : list) {
			Boolean lazyload = (Boolean)m.get("lazyload");
			if (lazyload == null || !lazyload)
				configureObject(m);
			else {
				Runnable lazy = () -> {
					logger.info("Lazyloading start; {}",m);
					configureObject(m);
					logger.info("Lazyloading complete: {}",m);
				};
				new Thread(lazy).start();
			}
		}
	}
		
	public static String configureObject(Map m) {
		String fileName = null;
		String bucket = null;
			try {
			fileName = (String) m.get("filename");
			if (fileName != null && !fileName.equals("")) {
				String name = (String) m.get("name");
				String type = (String) m.get("type");
				if (name.startsWith("@") == false)
					name = "@" + name;
				
				if (type.toLowerCase().contains("cidr") || type.contains("range")) {
					new NavMap(name, fileName, type); // file uses ranges	
				} else if (type.toLowerCase().contains("adxgeocodes")) {
					new AdxGeoCodes(name, fileName);
				} else if (type.toLowerCase().contains("iso2")) {
					new IsoTwo2Iso3(name,fileName);
				} else if (type.toLowerCase().contains("lookingglass")) {
					new LookingGlass(name, fileName);
				} else if (type.toLowerCase().contains("bloom")) {
					Number records = (Number)m.get("size");
					new Bloom(name, fileName, records.longValue());
				} else if (type.toLowerCase().contains("membershp")) {
					new Membership(name, fileName);
				} else {
					// Ok, load it by class name
					Class cl = Class.forName(type);
					Constructor<?> cons = cl.getConstructor(String.class, String.class);
					cons.newInstance(name, fileName);
				}
				logger.info("*** Configuration Initialized {} with {}", name, fileName);
				
			}
			var is3 = (String)m.get("s3");
			if (is3 != null) {
				Map<String,String> map = getS3Components(is3);
				
				String name = (String) m.get("name");
				String type = (String) m.get("type");
				
				fileName = map.get("key");
				GetObjectRequest rangeObjectRequest = new GetObjectRequest(map.get("bucket"), map.get("key"));
	            S3Object s3o = s3.getObject(rangeObjectRequest);
				
				if (type.toLowerCase().contains("cidr") || type.contains("range")) {
					new NavMap(name, s3o, type); // file uses ranges
				} else if (type.toLowerCase().contains("adxgeocodes")) {
					new AdxGeoCodes(name, s3o);
				} else if (type.toLowerCase().contains("lookingglass")) {
					new LookingGlass(name, s3o);
				} else if (type.toLowerCase().contains("iso2")) {
					new IsoTwo2Iso3(name,s3o);
				} else if (type.toLowerCase().contains("bloom")) {
					Number records = (Number)m.get("size");
					new Bloom(name, s3o, records.longValue());
				} else if (type.toLowerCase().contains("membershp")) {
						new Membership(type, s3o);
				} else {
					// Ok, load it by class name
					Class cl = Class.forName(type);
					Long size = (Long)m.get("size");
					Constructor<?> cons = null;
					if (size == null) {
						cons = cl.getConstructor(String.class, S3Object.class);
						cons.newInstance(name, s3o);
					} else {
						cons = cl.getConstructor(String.class, S3Object.class, Long.class);
						cons.newInstance(name, s3o, size);
					}
				}
				logger.info("*** Configuration Initialized {} with {}", name, fileName);
			}
				
			} catch (Exception error) {
				logger.error("Error initializing: {}, {}: {}", bucket, fileName,error.getMessage());
				return "Error initializing: " + bucket + ", " + fileName + ", " + error.getMessage();
			}
			return null;
		}
	public void testWinUrlWithCache2k() throws Exception {
		String test = null;
		HttpPostGet hp = new HttpPostGet();
		String[] parts = winUrl.split("/");
		test = "http://" + parts[2] + "/info";
		test = hp.sendGet(test, 5000, 5000);
		if (test == null) {
			throw new Exception("Info on " + test + " failed!");
		}
		Map m = DbTools.mapper.readValue(test, Map.class);
		test = (String) m.get("from");
		if (test.equals(instanceName) == false) {
			throw new Exception("Win URL must resolve this instance if using Cache2K!, instead it is: " + test
					+ ", expecting " + instanceName);
		}

	}
	private static void readDatabaseIntoCache(String fname) throws Exception {
		String content = new String(Files.readAllBytes(Paths.get(fname)), StandardCharsets.UTF_8);
		content = Env.substitute(content);
		logger.debug(content);
		CampaignCache.getInstance().loadFromString(content);
	}
	public static RTxCF getInstance(String fileName) throws Exception {
		if (theInstance == null) {
			synchronized (RTxCF.class) {
				if (theInstance == null) {
					theInstance = new RTxCF();
					theInstance.initialize(fileName);
					try {
						theInstance.shell = new JJS();
					} catch (Exception error) {

					}
				} else
					theInstance.initialize(fileName);
			}
		}
		return theInstance;
	}
	public static RTxCF getInstance(String fileName, String shard, String exchanges)
			throws Exception {
		if (theInstance == null) {
			synchronized (RTxCF.class) {
				if (theInstance == null) {
					theInstance = new RTxCF();
					try {
					System.out.println("*** theInstance.initialize(fileName, shard, exchanges);  ***");					
						theInstance.initialize(fileName, shard, exchanges);
						theInstance.shell = new JJS();
					} catch (Exception error) {
						error.printStackTrace();
					}
				} else
					theInstance.initialize(fileName);
			}
		}
		return theInstance;
	}
	public void encodeTemplates() throws Exception {
		Map m = (Map) template.get("exchange");
		if (m == null)
			return;
		Set set = m.keySet();
		Iterator<String> it = set.iterator();
		while (it.hasNext()) {
			String key = it.next();
			String value = (String) m.get(key);
			MacroProcessing.findMacros(macros, value);
			if (key.equalsIgnoreCase("smaato") || key.equalsIgnoreCase("smaaato")) {
				encodeSmaato(value);
			}
		}
		MacroProcessing.findMacros(macros, "{creative_ad_width} {creative_ad_height}");
	}
	void encodeTemplateStubs() {
		Map m = (Map) template.get("exchange");
		String defaultStr = (String) template.get("default");
		Iterator<String> sr = seats.keySet().iterator();
		while (sr.hasNext()) {
			String key = sr.next();
			String value = (String) m.get(key);
			if (value == null)
				masterTemplate.put(key, defaultStr);
			else
				masterTemplate.put(key, value);

		}

	}
	private void encodeSmaato(String value) throws Exception {
		NashHorn scripter = new NashHorn();
		scripter.setObject("c", this);
		String[] parts = value.split(";");
		if (value.startsWith("{"))
			return;
		for (String part : parts) {
			part = "c.SMAATO" + part.trim();
			part = part.replaceAll("''", "\"");
			scripter.execute(part);
		}
	}
	public static RTxCF getInstance() {
		if (theInstance == null)return null; 
		return theInstance;
	}
	public static boolean isInitialized() {
		if (theInstance == null)
			return false;
		return true;

	}
	public static InputStream getInputStream(String fname) throws Exception {
		File f = new File(fname);
		return new FileInputStream(f);
	}
	public boolean deleteCampaign(String id) throws Exception {
		if (shadow.get(id) != null) {
			shadow.delete(id);
			recompile();
			return true;
		}

		return false;
	}
	public boolean setWeights(String id, String weights) throws Exception {
		Campaign c = shadow.get(id);
		if (c != null) {
			c.setWeights(weights);
			shadow.add(c);
			return true;
		}

		return false;
	}
	public ProportionalEntry getWeights(String id, TokenData td) throws Exception {
		Campaign c = shadow.get(id);
		if (c != null && td.isAuthorized(c.customer_id) && c.stringId.equals(id)) {
			if (c.weights == null) {
				return null;
			}
			return c.weights;
		}
		throw new Exception("No such campaign: " + id);
	}
	public void recompile() throws Exception {
		int percentage = RTx.percentage.intValue();
		BidRequest.compile();
		Preshuffle.getInstance().compile();
	}
	public List<Campaign> getCampaignsList() {
		return shadow.getCampaigns();
	}
	public void sortCampaignsAndCreatives() {
		boolean state = RTx.isStopped();
		RTx.stopBidder();
		try {
			if (state == false)
				TimeUnit.SECONDS.sleep(2);
		} catch (Exception error) {
			error.printStackTrace();
			return;
		}

		List<Campaign> list = shadow.getCampaigns();
		for (int i = 0; i < list.size(); i++) {
			list.get(i).sortNodes();
		}

		RTx.setState(state);
	}
	public List<Campaign> getCampaignsListReal(){return shadow.getCampaigns();}
	public void clearCampaigns(){shadow.clear();}
	public boolean containsCampaign(Campaign c) {
		if (shadow == null)
			return false;
		if (shadow.get(c.stringId)!= null)
			return true;
		return false;
	}
	public void addCampaign(Campaign c) throws Exception {
		if(c == null)return;
		c.encodeAttributes();
		while(shadow == null)Thread.sleep(1000);;
		shadow.add(c);

	}
	public synchronized String addCampaignsList(String[] campaigns) throws Exception {
		String rets = "";
		ExecutorService executor = Executors.newFixedThreadPool(2);

		CBW.total = campaigns.length;
		CBW.counter = 0;
		RTx.stopBidder();
		for (String adid : campaigns) {
			Runnable w = new CBW(adid);
			rets += adid + " ";
			executor.execute(w);
		}
		executor.shutdown();
		while (!executor.isTerminated()) {
		}
		RTx.startBidder();
		logger.info("Mass load of campaigns complete {}", campaigns);
		return rets;
	}
	public List<String> getLoadedCampaignNames() {
		List<String> list = new ArrayList<String>();
		List<Campaign> campaignsList = shadow.getCampaigns();
		for (Campaign c : campaignsList) {
			list.add(c.name);
		}
		return list;
	}
	public static String getIpAddress() {
		URL myIP;
		if (myIpAddress != null)
			return myIpAddress;
		try {
			myIP = new URL("http://api.externalip.net/ip/");
			BufferedReader in = new BufferedReader(new InputStreamReader(myIP.openStream()));
			myIpAddress = in.readLine();
		} catch (Exception e) {
			try {
				myIP = new URL("http://myip.dnsomatic.com/");
				BufferedReader in = new BufferedReader(new InputStreamReader(myIP.openStream()));
				myIpAddress = in.readLine();
			} catch (Exception e1) {
				try {
					myIP = new URL("http://icanhazip.com/");
					BufferedReader in = new BufferedReader(new InputStreamReader(myIP.openStream()));
					myIpAddress = in.readLine();
				}catch(Exception e2){e2.printStackTrace();}
			}
		}
		return myIpAddress;
	}
}

class CBW implements Runnable {
	static volatile int counter;
	static int total;
	static final Logger logger = LoggerFactory.getLogger(CBW.class);
	private String adid;
	private String msg;
	public CBW(String adid) {
		this.adid = adid;
	}
	@Override
	public void run() {
		msg = "";
		try {
			Campaign camp = CampaignCache.getInstance().getCampaign(adid);
			RTxCF.getInstance().addCampaign(camp);
		} catch (Exception error) {
			logger.error("Error creating campaign: {}", error.toString());
		}

	}
	@Override
	public String toString(){return msg;}
}
