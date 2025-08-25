package q.x.cx;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hazelcast.config.Config;
import com.hazelcast.map.IMap;
import q.x.rtx.qps.RTx;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.RTxCF;
import q.x.rtx.conf.Shadow;
import q.x.rtx.nx.mq.EventIF;
import q.x.rtx.nx.mq.Subscriber;
import q.x.rtx.nx.mq.ZPublisher;
import q.x.rtx.nx.cache.shared.CampaignCache;
import q.x.rtx.nx.cache.shared.TokenData;
import q.x.rtx.nx.state.tools.DbTools;
import q.x.rtx.nx.state.tools.JdbcTools;

public enum Cx{
	INSTANCE;
	protected static final Logger logger = LoggerFactory.getLogger(Cx.class);
	private static ObjectMapper mapper = new ObjectMapper();
	static {
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	}
	public static Shadow shadow;
	public static volatile IMap<String, Campaign> dCs;
	static public boolean readBackup = true;
	public static Map<Integer, JsonNode> globalRtbSpecification;
	public static ArrayNode exchangeAttributes = JdbcTools.factory.arrayNode();
	protected static ZPublisher signaler;
	protected static Subscriber signals;
	static ResultSet rs;
	public static String info = "";
	public static final List<Deque<String>> deqeues = new ArrayList<Deque<String>>();
	volatile int day;
	volatile int hour;
	Integer nowDay;
	Integer nowHour;
	public static Cx getInstance() throws Exception{
	                System.out.println("entry Cx()");
		if(shadow != null)return INSTANCE;
		try{initialize();}catch(Exception error){tryCreate();}
		dCs = RTx.getSharedInstance().getMap("deletedCampaigns");
		RTx.getSharedInstance().getConfig().getMapConfig("deletedCampaigns").setAsyncBackupCount(RTxCF.getInstance().backups).setReadBackupData(readBackup);
		shadow = new Shadow();
		RTx.getSharedInstance().getConfig().getMapConfig("CONTEXT").setAsyncBackupCount(RTxCF.getInstance().backups).setReadBackupData(readBackup);
		signaler = new ZPublisher(RTx.getSharedInstance(), "hazelcast://topic=rtxcommands");
		signals = new Subscriber(RTx.getSharedInstance(), new Controller(), "hazelcast://topic=rtxcommands");
		CampaignCache.getInstance();
                System.out.println("RTx.isLeader() ReFresh");
		if(RTx.isLeader())INSTANCE.refresh();
		else{
			shadow.refresh();                System.out.println("shadow.refresh()() ReFresh");
			shadow.getCampaigns().forEach(c->{logger.info("*** Loaded Shared Campaign: {} - {}", c.id, c.name);});
		}
		ScheduledExecutorService es = Executors.newScheduledThreadPool(1);
		es.scheduleAtFixedRate(() -> {
			try{if(RTx.isLeader()){b();INSTANCE.re();}
			}catch(Exception e){e.printStackTrace();}
		}, 0L, 1L, TimeUnit.MINUTES);
		return INSTANCE;
	}
	static void tryCreate() throws Exception{
		var conn = CxCF.getInstance().getConnection();
		if(conn == null) throw new Exception("Cx database connection was not established");
		List<String> specs = Arrays.asList(
				"sql/create/banner_videos.sql", 
				"sql/create/banners.sql",
				"sql/create/campaigns.sql",
				"sql/create/rtb_standards.sql", 
				"sql/create/targets.sql",
				"sql/create/banner_audios.sql", 
				"sql/create/banner_natives.sql",
				"sql/create/users.sql",
				"sql/create/companies.sql",
				"sql/create/cande.sql");
specs.stream().forEach(e -> {try{conn.createStatement().execute(new String(Files.readAllBytes(Paths.get(e)), StandardCharsets.UTF_8));
			}catch(Exception e1){e1.printStackTrace();}
		});
	}
static void b(){if(!RTx.isLeader())return;shadow.runUsingElk();	System.out.println("after shadow.runUsingElk();");}
static void initialize() throws Exception{rs = CxCF.getInstance().getStatement().executeQuery("select * from banners");}
public String add(String json) throws Exception{Campaign c = new Campaign(json);return update(c, true);}
	public List<String> deleteCampaign(String campaign, TokenData td) throws Exception {
		Campaign c = gkc(campaign);
		if(td != null && td.isAuthorized(c.customer_id)==false)return null;
		c.setStatus("offline");
		pc(c);
		return null;
	}
	boolean pc(Campaign camp) throws Exception {
		if (camp == null || dCs.get("" + camp.id) != null)return false;
		shadow.delete("" + camp.id);
		dCs.put("" + camp.id, camp);
		return true;
	}
	public Campaign gkc(String id) {
		Campaign camp = dCs.get(id);
		if (camp != null)return camp;
		camp = shadow.get(id);
		return camp;
	}
public void setKnownCampaign(Campaign c){if (dCs.get(c.id) != null)dCs.set("" + c.id, c);}
void addCampaign(Campaign c){shadow.add(c);}
	public String update(Campaign campaign, boolean add) throws Exception{
		String msg = null;
		Campaign c = gkc("" + campaign.id);
		if(c == null){
			c = makeNewCampaign(campaign);
			if(c.isActive()){
				addCampaign(c);
				dCs.remove("" + c.id);
				c.runUsingElk();
				logger.info("New campaign {} going active", campaign);
				msg = "NEW CAMPAIGN GOING ACTIVE: " + campaign;
				Cx.signaler.addString("load " + c.id);
			}else{
				logger.info("New campaign is inactive {}, reason: {}", campaign, c.report());
				deleteCampaign("" + campaign.id, null);
			}
		} else {
			c.update(campaign);
			if (c.isActive()) {
				logger.info("Previously inactive campaign going active: {}", campaign);
				if (dCs.get("" + campaign.id) != null) {
					dCs.remove("" + campaign.id);
				}
				msg = "CAMPAIGN GOING ACTIVE: " + campaign;
				try{c.addToRTB();
				}catch(Exception err){
					logger.error("Failed to load campaign {} into bidders, reason: {}", c.name, err.toString());
				}
			} else {
				logger.info("New campaign going inactive:{}, reason: {}", campaign, c.report());
				msg = "CAMPAIGN GOING INACTIVE: " + campaign + ", reason: " + c.report();
				deleteCampaign("" + campaign.id, null);
			}
		}
		return msg;
	}
	public Campaign makeNewCampaign(Campaign node) throws Exception {
		String str = DbTools.mapper.writeValueAsString(node);
		Campaign ac = new Campaign(str);
		return ac;
	}
	public String update(String json) throws Exception {
		Campaign x = new Campaign(json);
		Campaign c = gkc("" + x.id);
		if (c == null){throw new Exception("No such campaign: " + x.name);}
		return update(x, true);
	}
	public ArrayNode createJson() throws Exception{
		PreparedStatement prep;
		prep = CxCF.getInstance().getConnection().prepareStatement("select * from campaigns where status='runnable'");
		ResultSet rs = prep.executeQuery();
		ArrayNode nodes = JdbcTools.convertToJson(rs);
		handleNodes(nodes);
		return nodes;
	}
	public ArrayNode createJson(String customer) throws Exception {
		var prep = CxCF.getInstance().getConnection().prepareStatement("select * from campaigns where customer_id = '" + customer + "'");
		ResultSet rs = prep.executeQuery();
		ArrayNode nodes = JdbcTools.convertToJson(rs);
		handleNodes(nodes);
		return nodes;
	}
	public static void handleNodes(ArrayNode nodes) throws Exception {
		ResultSet rs;
		var conn = CxCF.getInstance().getConnection();
		var stmt = conn.createStatement();
		List<Integer> list = new ArrayList<Integer>();
		globalRtbSpecification = new HashMap<Integer, JsonNode>();
		for (int i = 0; i < nodes.size(); i++) {
			ObjectNode x = (ObjectNode) nodes.get(i);
			String regions = x.get("regions").asText();
			regions = regions.toLowerCase();
			if (regions.contains(CxCF.getInstance().region.toLowerCase())) {
				int targetid = x.get("target_id").asInt();
				rs = stmt.executeQuery("select * from targets where id = " + targetid);
				ArrayNode inner = JdbcTools.convertToJson(rs);
				ObjectNode y = (ObjectNode) inner.get(0);
				x.set("targetting", y);
			}else{list.add(i);}
		}
		while (list.size() > 0) {
			Integer x = list.get(list.size() - 1);
			nodes.remove(x);
			list.remove(x);
		}
		if (nodes.size() == 0)return;
		rs = stmt.executeQuery("select * from rtb_standards");
		ArrayNode std = JdbcTools.convertToJson(rs);
		Iterator<JsonNode> it = std.iterator();
		while (it.hasNext()) {
			JsonNode child = it.next();
			globalRtbSpecification.put(child.get("id").asInt(), child);
		}
		exchangeAttributes = JdbcTools.factory.arrayNode();
		rs = stmt.executeQuery("select * from exchange_attributes");
		std = JdbcTools.convertToJson(rs);
		it = std.iterator();
		while (it.hasNext()) {
			JsonNode child = it.next();
			exchangeAttributes.add(child);
		}
	}
	public void re(){
		try{
			List<Campaign> deletions = new ArrayList<>();
			shadow.entrySet().forEach(e -> {
				Campaign c = e.getValue();
				try {
					if (!c.isActive()) {
						logger.info("Campaign has become inactive: {}", c.name);
						deletions.add(c);
						c.report();
						pc(c);
					}
					if (!r(c)) {
						logger.info("Campaign is taken offline: {}", c.name);
						deletions.add(c);
						c.report();
						pc(c);
					}
				}catch(Exception error){logger.error("Error scanning campaign: {}, error: {}", c.name, error.getMessage());}
			});
			deletions.stream().forEach(c -> {
				CampaignCache.getInstance().deleteCampaign(c);
				Cx.signaler.addString("unload " + c.id);
			});
			List<String> additions = new ArrayList<String>();
			List<String> clist = new ArrayList<String>();
			for (String key : dCs.keySet()) {
				Campaign c = dCs.get(key);
				if (r(c)) {
					c.runUsingElk();
					if (c.isActive() && c.isRunnable()) {
						logger.info("Currently inactive campaign going active: {}", c.name);
						CampaignCache.getInstance().addCampaign(c);
						Cx.signaler.addString("load " + c.id);
						additions.add(key);
						try{clist.add(key);
						}catch(Exception error){
			logger.error("Error: Failed to load campaign {} into bidders, reason: {}", c.name, error.toString());
						}
					}
				}
			}
			for (String key : additions) {dCs.remove(key);}
			var canrun = RTxCF.getInstance().deadmanSwitch.canRun();
info = String.format("[canbid=%b, runnable campaigns=%d, parked=%d, dailyspend=%f avg-spend-min=%f] ", canrun, shadow.size(), dCs.size(),0.0,0.0);
		}catch(Exception error){
			error.printStackTrace();
			if(error.toString().toLowerCase().contains("sql")){
				System.err.println("SQL Error, goodbye");
				System.exit(0);
			}
		}		
		setTimes();
	}
boolean r(Campaign c) throws Exception{
if(CxCF.getInstance().getStatement().executeQuery("select * from campaigns where status='runnable' and id=" + c.id).next())return true;return false;
}
void purge() throws Exception{
		StringBuilder list = new StringBuilder("");
		List<Campaign> dc = new ArrayList<Campaign>();
		for (String key : dCs.keySet()) {
			Campaign c = dCs.get(key);
			if (c.canBePurged()) {
				rem(c);
				list.append(c.id + " ");
				dc.add(c);
			}
		}
		for (Campaign c : dc) {dCs.remove("" + c.id);}
		shadow.entrySet().forEach(e -> {
			Campaign c = e.getValue();
			try{if(c.canBePurged()){rem(c);list.append(c.id + " ");}
			}catch(Exception error){logger.error("Error purging campaign: {}: error: {}" + c.name, error.getMessage());}
		});
if(list.length() > 0){logger.info("The following campaigns have been purged: {}", list.toString());}
	}
void rem(Campaign camp){shadow.remove(camp);}
	public List<String> refresh() throws Exception {
		ArrayNode array = createJson();
		List<String> list = new ArrayList<>();
		List<CBW> workers = new ArrayList<>();
		long time = System.currentTimeMillis();
		if(array.size() == 0){return list;}
		ExecutorService executor = Executors.newFixedThreadPool(array.size());
		logger.info("Sending {} periodic campaign updates, to {} members.", list.size(), workers.size());
		for(JsonNode s : array){
			CBW w = new CBW(s);
			executor.execute(w);
			workers.add(w);
		}
		time = System.currentTimeMillis() - time;
		time /= 1000;
		logger.info("Periodic updates took {} seconds", time);
		executor.shutdown();
		for(CBW w : workers){list.add(w.toString());}
		shadow.refresh();
		return list;
	}
	public List<String> refresh(String customer) throws Exception{
		ArrayNode array = createJson(customer);
		List<String> list = new ArrayList<>();
		List<CBW> workers = new ArrayList<>();
		long time = System.currentTimeMillis();
		if(array.size() == 0){return list;}
		ExecutorService executor = Executors.newFixedThreadPool(array.size());
		logger.info("Sending {} periodic campaign updates, to {} members.", list.size(), workers.size());
		for (JsonNode s : array) {
			CBW w = new CBW(s);
			executor.execute(w);
			workers.add(w);
		}
		time = System.currentTimeMillis() - time;
		time /= 1000;
		logger.info("Periodic updates took {} seconds", time);
		executor.shutdown();
		for(CBW w : workers){list.add(w.toString());}
		shadow.refresh();
		return list;
	}
public boolean dc(Integer cd){if(nowDay == null || cd == null)return true;if(nowDay.equals(cd))return false;return true;}
public boolean hc(Integer ch){if(nowHour == null || ch == null)return true;if(nowHour.equals(ch))return false;return true;}
public int getHour(){Calendar cl = Calendar.getInstance();return cl.get(Calendar.HOUR_OF_DAY);}
public int getDay(){Calendar cl = Calendar.getInstance();return cl.get(Calendar.DAY_OF_YEAR);}
public boolean tc(Integer cd, Integer ch){return hc(ch) || dc(cd);}
void getTimes(){day = getDay();hour = getHour();}
void setTimes(){nowDay = getDay();nowHour = getHour();}
}
class Controller implements EventIF{
	@Override
	public void handleMessage(String id, String msg){
		if(RTx.isLeader())return;
		try{
			String[] parts = msg.split(" ");
			switch(parts[0]){
			case "load":
				String [] array = parts[1].split(",");
				RTxCF.getInstance().addCampaignsList(array);
				break;
			case "unload":
				RTxCF.getInstance().deleteCampaign(parts[1]);
				break;
			}
		}catch(Exception e){throw (RuntimeException) e;}
	}
	@Override
	public void shutdown(){}
}
