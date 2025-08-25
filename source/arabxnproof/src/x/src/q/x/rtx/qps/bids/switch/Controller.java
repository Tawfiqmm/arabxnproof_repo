package q.x.rtx.qps;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import q.x.rtx.commands.*;
import q.x.rtx.conf.*;
import q.x.rtx.ix.adx.AdxFeedback;
import q.x.rtx.filter.fraud.FraudLog;
import q.x.rtx.nx.mq.Ping;
import q.x.rtx.nx.mq.ZPublisher;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;
import q.x.rtx.format.text.json.openrtb.v25.BidResponse;
import q.x.rtx.format.text.json.openrtb.v25.NobidResponse;
import q.x.rtx.format.text.json.openrtb.v25.WinObject;
import q.x.rtx.nx.cache.shared.AccountingCache;
import q.x.rtx.nx.cache.shared.BidCachePool;
import q.x.rtx.nx.cache.shared.CampaignCache;
import q.x.rtx.nx.state.tools.DbTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;

public enum Controller {
	INSTANCE;
	public static final int VASTTTL = 2592000;
	public static final int ADD_CAMPAIGN = 0;
	public static final int DEL_CAMPAIGN = 1;
	public static final int STOP_BIDDER = 2;
	public static final int START_BIDDER = 3;
	public static final int PERCENTAGE = 4;
	public static final int ECHO = 5;
	public static final int SETLOGLEVEL = 6;
	public static final int SHUTDOWNNOTICE = 7;
	public static final int NOBIDREASON = 8;
	public static final int DELETE_CREATIVE = 9;
	public static final int DELETE_USER = 10;
	public static final int ADD_USER = 11;
	public static final int GET_PRICE = 12;
	public static final int SET_PRICE = 13;
	public static final int ADD_CAMPAIGNS_LIST = 14;
	public static final int CONFIGURE_AWS_OBJECT = 15;
	public static final int ADD_METASSP = 16;
	public static final int LIST_CAMPAIGNS = 17;
	public static final int DELETE_METASSP = 18;
	public static final int LIST_SSP = 19;
	public static final int TEST_SCRIPT = 20;
	public static final int HEARTBEAT = 21;
	public static final int HEARTBEAT_CROSSTALK = 22;
	public static final int LIST_CAMPAIGNS_RESPONSE = 23;
	public static final int LIST_MEMBERS = 24;
	public static final int LIST_MEMBERS_RESPONSE = 25;
	public static final int SET_WEIGHTS = 26;
	public static final int GET_WEIGHTS = 27;
	public static BidCachePool bidCachePool;
	static CommandLoop loop;
	static ZPublisher responseQueue;
	static ZPublisher winsQueue;
	static ZPublisher bidQueue;
	static ZPublisher nobidQueue;
	static ZPublisher requestQueue;
	static ZPublisher request2Queue;
	static ZPublisher loggerQueue;
	static ZPublisher clicksQueue;
	static ZPublisher pixelsQueue;
	static ZPublisher forensiqsQueue;
	static ZPublisher perfQueue;
	static ZPublisher reasonsQueue;
	static ZPublisher videoeventsQueue;
	static ZPublisher postbackQueue;
	static ZPublisher msspQueue;
	public static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
	static RTxCF config;
	static final JsonNodeFactory factory = JsonNodeFactory.instance;
	static final ExchangeLogLevel requestLogLevel = ExchangeLogLevel.getInstance();
	static final Logger logger = LoggerFactory.getLogger(Controller.class);
	public static Controller getInstance() throws Exception {
		config = RTxCF.getInstance();
		if(config == null)return null;
		if(bidCachePool == null){
			bidCachePool = BidCachePool.getInstance(RTx.getSharedInstance());
			if (config.VIDEOEVENTS_CHANNEL != null)
				videoeventsQueue = new ZPublisher(RTx.getSharedInstance(), config.VIDEOEVENTS_CHANNEL);
			if (config.POSTBACKEVENTS_CHANNEL != null)
				postbackQueue = new ZPublisher(RTx.getSharedInstance(), config.POSTBACKEVENTS_CHANNEL);
			if (config.REQUEST_CHANNEL != null) {
				requestQueue = new ZPublisher(RTx.getSharedInstance(), config.REQUEST_CHANNEL);
			}
			if (config.UNILOGGER_CHANNEL != null) {
				request2Queue = new ZPublisher(RTx.getSharedInstance(), config.UNILOGGER_CHANNEL);
			}
			if (config.PERF_CHANNEL != null) {
				perfQueue = new ZPublisher(RTx.getSharedInstance(), config.PERF_CHANNEL);
			}
			if (config.REASONS_CHANNEL != null) {
				reasonsQueue = new ZPublisher(RTx.getSharedInstance(), config.REASONS_CHANNEL);
			}
			if (config.WINS_CHANNEL != null) {
				winsQueue = new ZPublisher(RTx.getSharedInstance(), config.WINS_CHANNEL);
			}
			if (config.BIDS_CHANNEL != null) {
				bidQueue = new ZPublisher(RTx.getSharedInstance(), config.BIDS_CHANNEL);
			}
			if (config.NOBIDS_CHANNEL != null) {
				nobidQueue = new ZPublisher(RTx.getSharedInstance(), config.NOBIDS_CHANNEL);
			}
			if (config.CLICKS_CHANNEL != null) {
				clicksQueue = new ZPublisher(RTx.getSharedInstance(), config.CLICKS_CHANNEL);
			}
			if (config.PIXELS_CHANNEL != null) {
				pixelsQueue = new ZPublisher(RTx.getSharedInstance(), config.PIXELS_CHANNEL);
			}
			if (config.FORENSIQ_CHANNEL != null) {
				forensiqsQueue = new ZPublisher(RTx.getSharedInstance(), config.FORENSIQ_CHANNEL);
			}
		}
		return INSTANCE;
	}

	public BasicCommand addSSP(BasicCommand c) {
		logger.info("Add SSP : {}", c.target);
		BasicCommand m = new BasicCommand();
		String json = c.target;
		AddSSP x = new AddSSP();
		x.to = m.from;
		x.from = RTxCF.instanceName;
		x.id = m.id;
		x.logtype = m.logtype;
		m.name = "AddSSP Response";
		m.msg = "ok";
		Map map = null;
		try {
			map = DbTools.mapper.readValue(json, Map.class);
			RTxCF.instanceBidRequest(map);
		} catch (Exception error) {
			error.printStackTrace();
			m.msg = "Error: " + error.toString();
		}
		responseQueue.add(m);

		logger.info("Responding with: {}", m.msg);
		return m;
	}

	public BasicCommand deleteSSP(BasicCommand c) {
		logger.info("Deleting SSP: {}", c.id);
		BasicCommand m = new BasicCommand();
		m.to = c.from;
		m.from = RTxCF.instanceName;
		m.id = c.id;
		m.logtype = c.logtype;
		RTx.exchanges.remove(c.target);
		m.msg = "ok";
		m.name = "DeleteSSP Response";

		responseQueue.add(m);

		logger.info("Responding with: {}", m.msg);
		return m;
	}
	public void addCampaign(Campaign c) throws Exception {
		RTxCF.getInstance().deleteCampaign(c.name);
		RTxCF.getInstance().addCampaign(c);
	}
	public BasicCommand configureAwsObject(BasicCommand c) {
		logger.info("ADDING AWS OBJECT {}", c.target);
		BasicCommand m = new BasicCommand();
		m.to = c.from;
		m.from = RTxCF.instanceName;
		m.id = c.id;
		m.logtype = c.logtype;
		try {
			var error = RTxCF.configureObject((Map) DbTools.mapper.readValue(c.target, Map.class));
			if (error != null) {
				m.status = "Error";
				m.msg = "AWS Object load failed: " + error;
				responseQueue.add(m);
			} else {
				m.msg = "AWS Object " + c.target + " loaded ok";
				m.name = "AWS Object Response";
				logger.info("ConfigureAws results: {}", m.msg);
				responseQueue.add(m);
			}
			return m;
		} catch (Exception error) {
			m.status = "Error";
			m.msg = "AWS Object load failed: " + error;
			responseQueue.add(m);
		}
		return m;
	}
	public void addCampaign(BasicCommand c) throws Exception {
		logger.info("ADDING campaign: {} [uuid: {}]", c.target, c.timestamp);
		Campaign camp = CampaignCache.getInstance().getCampaign(c.target);
		if (camp == null) {
			Thread.sleep(5000); // wait for systems to settle.
			camp = CampaignCache.getInstance().getCampaign(c.target);
		}
		BasicCommand m = new BasicCommand();
		m.to = c.from;
		m.from = RTxCF.instanceName;
		m.id = c.id;
		m.logtype = c.logtype;
		if (camp == null) {
			m.status = "Error";
			m.msg = "Campaign load failed, could not find " + c.target;
			responseQueue.add(m);
		} else {

			RTxCF.getInstance().deleteCampaign(camp.name);
			RTxCF.getInstance().addCampaign(camp);
			m.msg = "Campaign " + camp.name + " loaded ok";
			m.name = "AddCampaign Response";
			responseQueue.add(m);
		}
		logger.info("Responding with: {}", m.msg);
	}

	public void addCampaignsList(BasicCommand c) throws Exception {
		logger.info("ADDING {}", c.target);
		String[] campaigns = c.target.split(",");

		BasicCommand m = new BasicCommand();
		m.to = c.from;
		m.from = RTxCF.instanceName;
		m.id = c.id;
		m.logtype = c.logtype;
		String rets = RTxCF.getInstance().addCampaignsList(campaigns);
		m.msg = "Campaign " + rets + "loaded ok";
		responseQueue.add(m);
		logger.info("Responding with: {}", m.msg);
	}

	public void setPrice(SetPrice cmd) throws Exception {
		logger.info("Setting Price {}/{} to {}", cmd.name, cmd.target, cmd.price);
		String campName = cmd.name;
		String creatName = cmd.target;
		BasicCommand m = new BasicCommand();
		m.to = cmd.from;
		m.from = RTxCF.instanceName;
		m.id = cmd.id;
		m.logtype = cmd.logtype;
		boolean handled = false;
		Double price = cmd.price;
		for (Campaign campaign : RTxCF.getInstance().getCampaignsListReal()) {
			if (campaign.name.equals(campName)) {
				for (Creative creat : campaign.creatives) {
					if (creat.impid.equals(creatName)) {
						creat.price = price;
						m.msg = "Price " + cmd.target + " set to " + price;
						handled = true;
					}
				}
				if (handled == false) {
					m.status = "Error";
					m.msg = "Can't find creative: " + creatName;
					handled = true;
					break;
				}
				CampaignCache.getInstance().editCampaign(campaign);
			}
		}
		if (!handled) {
			m.msg = "Can't find campaign: " + campName;
			m.status = "Error";
		}

		m.name = "SetPrice Response";
		responseQueue.add(m);

		logger.info("Responding with {}", m.msg);
	}

	public void getPrice(BasicCommand c) throws Exception {
		logger.info("Getting Price {}", c.target);
		String parts[] = c.target.split("/");
		BasicCommand m = new BasicCommand();
		m.to = c.from;
		m.from = RTxCF.instanceName;
		m.id = c.id;
		m.logtype = c.logtype;
		boolean handled = false;
		for (Campaign campaign : RTxCF.getInstance().getCampaignsListReal()) {
			if (campaign.name.equals(parts[0])) {
				for (Creative creat : campaign.creatives) {
					if (creat.impid.equals(parts[1])) {
						m.price = creat.price;
						handled = true;
						break;
					}
				}
				m.status = "Error";
				m.msg = "Can't find creative: " + parts[1];
				handled = true;
				break;
			}
		}
		if (!handled) {
			m.msg = "Can't find campaign: " + parts[0];
			m.status = "Error";
		}

		m.name = "GetPrice Response";
		responseQueue.add(m);
	}

	/**
	 * Delete a campaign.
	 *
	 * @param owner String. The owner (user) of the campaign.
	 * @param name  String. The name of the campaign.
	 * @throws Exception if there is a JSON parse error.
	 */
	public void deleteCampaign(String owner, String name) throws Exception {
		RTxCF.getInstance().deleteCampaign(name);
	}

	/**
	 * From Campaign List in Server delete campaign Note, if this is a cache2k based
	 * system (Not Aerospike) it will delete from the cache2k database too.
	 *
	 * @param cmd BasicCommand. The delete command
	 */
	public void deleteCampaign(BasicCommand cmd) throws Exception {
		boolean b = RTxCF.getInstance().deleteCampaign(cmd.target);
		BasicCommand m = new BasicCommand();
		if (!b) {
			m.msg = "error, no such campaign " + cmd.target;
			m.status = "error";
		} else
			m.msg = "Campaign deleted: " + cmd.target;
		m.to = cmd.from;
		m.from = RTxCF.instanceName;
		m.id = cmd.id;
		m.logtype = cmd.logtype;
		m.name = "DeleteCampaign Response";
		responseQueue.add(m);

		if (cmd.name == null) {
			RTxCF.getInstance().clearCampaigns();
			logger.info("DeleteCampaign: all campaigns cleared by: {}", cmd.from);
		} else
			logger.info("DeleteCampaign {}", cmd.msg);
	}

	/**
	 * Set the weights attached to a campaign.
	 *
	 * @param cmd BasicCommand. The SetWeights command
	 */
	public void setWeights(BasicCommand cmd) throws Exception {
		boolean b = RTxCF.getInstance().setWeights(cmd.name, cmd.target);
		BasicCommand m = new BasicCommand();
		m.msg = "ok";
		if (!b) {
			m.msg = "error, no such campaign " + cmd.name;
			m.status = "error";
		} else
			m.target = "Campaign weights set to: " + cmd.target;
		m.to = cmd.from;
		m.from = RTxCF.instanceName;
		m.id = cmd.id;
		m.logtype = cmd.logtype;
		m.name = "SetWeights Response";
		responseQueue.add(m);

		logger.info("SetWeights: Campaign: {}, message {}", cmd.name, cmd.msg);
	}

	/**
	 * Stop the bidder from REDIS
	 *
	 * @param cmd BasicCommand. The command as a map.
	 * @throws Exception if there is a JSON parsing error.
	 */
	public void stopBidder(BasicCommand cmd) throws Exception {
		RTx.stopBidder();
		BasicCommand m = new BasicCommand();
		m.msg = "stopped";
		m.to = cmd.from;
		m.from = RTxCF.instanceName;
		m.id = cmd.id;
		m.logtype = cmd.logtype;
		m.name = "StopBidder Response";
		responseQueue.add(m);
		logger.info("StopBidder: by command from {}", cmd.from);
	}

	/**
	 * Start the bidder from REDIS
	 *
	 * @param cmd BasicCmd. The command.
	 * @throws Exception if there is a JSON parsing error.
	 */
	public void startBidder(BasicCommand cmd) throws Exception {

		if (RTxCF.getInstance().deadmanSwitch != null) {
			if (RTxCF.getInstance().deadmanSwitch.canRun() == false) {
				BasicCommand m = new BasicCommand();
				m.msg = "Error, the deadmanswitch is not present";
				m.to = cmd.from;
				m.from = RTxCF.instanceName;
				m.id = cmd.id;
				m.logtype = cmd.logtype;
				m.name = "StartBidder Response";
				responseQueue.add(m);
				logger.warn(
						"StartBidder, error: attempted start bidder by command from {}, failed deadman switch is thrown",
						cmd.from);
				return;
			}
		}

		RTx.startBidder();
		BasicCommand m = new BasicCommand();
		m.msg = "running";
		m.to = cmd.from;
		m.from = RTxCF.instanceName;
		m.id = cmd.id;
		m.logtype = cmd.logtype;
		m.name = "StartBidder Response";
		responseQueue.add(m);
		logger.info("StartBidderm bidder started by command from {}", cmd.from);
	}

	/**
	 * Set the throttle percentage from REDIS
	 *
	 * @param node . JsoNode - JSON of the command. TODO: this needs implementation.
	 */
	public void setPercentage(JsonNode node) throws Exception {
		responseQueue.add(new BasicCommand());
	}
	public Echo getMemberStatus(String member) {
		Echo m = null;
		try {
			m = bidCachePool.getMemberStatus(member);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return m;
	}
	public void setMemberStatus() throws Exception {
		String member = RTxCF.instanceName;
		Echo m = RTx.getStatus();
		m.timestamp = System.currentTimeMillis();
		bidCachePool.setMemberStatus(member, m);

	}
	public void reportNoBidReasons() throws Exception {
		if (reasonsQueue != null) {
			String report = CampaignProcessor.probe.reportJson();
			if (report.length() == 0) {
				return;
			}
			reasonsQueue.addString(report);
		}
	}

	/**
	 * THe echo command and its response.
	 *
	 * @param cmd BasicCommand. The command used
	 * @throws Exception if there is a JSON parsing error.
	 */
	public void echo(BasicCommand cmd) throws Exception {
		Echo m = RTx.getStatus();
		m.to = cmd.from;
		m.from = RTxCF.instanceName;
		m.id = cmd.id;
		m.name = "Echo Response";
		responseQueue.add(m);
	}

	public void echo() throws Exception {
		Echo m = RTx.getStatus();
		m.to = "*";
		m.from = RTxCF.instanceName;
		m.name = "Echo";
		responseQueue.add(m);
	}

	/**
	 * Send a shutdown notice to all concerned!
	 *
	 * @throws Exception on Redisson errors.
	 */
	public void sendShutdown() throws Exception {
		ShutdownNotice cmd = new ShutdownNotice(RTxCF.instanceName);
		if (responseQueue != null)
			responseQueue.add(cmd);
	}

	public void setLogLevel(BasicCommand cmd) throws Exception {
		int old = RTxCF.getInstance().logLevel;
		RTxCF.getInstance().logLevel = Integer.parseInt(cmd.target);
		Echo m = RTx.getStatus();
		m.to = cmd.from;
		m.from = RTxCF.instanceName;
		m.id = cmd.id;
		m.msg = "Log level changed from " + old + " to " + cmd.target;
		m.name = "SetLogLevel Response";
		responseQueue.add(m);
		logger.info("SetLogLevel {} by {}", m.msg, cmd.from);
	}

	public List<Map> getBackPressure() {
		List<Map> bp = new ArrayList();
		Map m = null;
		/** The queue for posting responses on */
		if (responseQueue != null)
			m = responseQueue.getBp();
		if (m != null)
			bp.add(m);

		/** Queue used to send wins */
		if (winsQueue != null)
			m = winsQueue.getBp();
		if (m != null)
			bp.add(m);

		/** Queue used to send bids */
		if (bidQueue != null)
			m = bidQueue.getBp();
		if (m != null)
			bp.add(m);

		/** Queue used to send nobid responses */
		if (nobidQueue != null)
			m = nobidQueue.getBp();
		if (m != null)
			bp.add(m);

		/** Queue used for requests */
		if (requestQueue != null)
			m = requestQueue.getBp();
		if (m != null)
			bp.add(m);

		/** Queue for sending log messages */
		if (loggerQueue != null)
			m = loggerQueue.getBp();
		if (m != null)
			bp.add(m);

		/** Queue for sending clicks */
		if (clicksQueue != null)
			m = clicksQueue.getBp();
		if (m != null)
			bp.add(m);

		/** Formatter for printing forensiqs messages */
		if (forensiqsQueue != null)
			m = forensiqsQueue.getBp();
		if (m != null)
			bp.add(m);

		/** Queue for sending stats info */
		if (perfQueue != null)
			m = perfQueue.getBp();
		if (m != null)
			bp.add(m);

		return bp;
	}

	public void setNoBidReason(BasicCommand cmd) throws Exception {
		boolean old = RTxCF.getInstance().printNoBidReason;
		RTxCF.getInstance().printNoBidReason = Boolean.parseBoolean(cmd.target);
		Echo m = RTx.getStatus();
		m.to = cmd.from;
		m.from = RTxCF.instanceName;
		m.id = cmd.id;
		m.msg = "Print no bid reason level changed from " + old + " to " + cmd.target;
		m.name = "SetNoBidReason Response";
		responseQueue.add(m);
		logger.info("SetNoBidReason {} by {}", m.msg, cmd.from);
	}

	/*
	 * The not handled response to the command entity. Used when an unrecognized
	 * command is sent.
	 *
	 * @param cmd. BasicCommand - the error message.
	 *
	 * @throws Exception if there is a JSON parsing error.
	 */
	public void notHandled(BasicCommand cmd) throws Exception {
		Echo m = RTx.getStatus();
		m.msg = "error, unhandled event";
		m.status = "error";
		m.to = cmd.from;
		m.from = RTxCF.instanceName;
		m.id = cmd.id;
		m.name = "Unhandled Response";
		responseQueue.add(m);
	}

	/**
	 * Log metassp data
	 *
	 * @param m Map. The ObjectNode containing the metassp data.
	 * @throws Exception if Error writing top queue
	 */
	public void sendMetaSSPData(ObjectNode m) {
		if (msspQueue != null) {
			msspQueue.add(m);
		}
	}

	/**
	 * Log summary stats
	 *
	 * @param m Map. The map containing the stats.
	 * @throws Exception if Error writing top queue
	 */
	public void sendStats(Map m) {
		if (perfQueue != null) {
			perfQueue.add(m);
		}
	}

	/**
	 * Sends an RTB request out on the appropriate Publisher queue. Note, this does
	 * not report to the Unilogger queue.
	 *
	 * @param br       BidRequest. The request.
	 * @param override boolean. Set to true to log, no matter what the log
	 *                 percentage is set at.
	 * @return boolean. Returns true if it logged, else returns false.
	 */

	public boolean sendRequest(BidRequest br, boolean override) throws Exception {
		if (br.notABidRequest())
			return false;

		if (!override) {
			if (!requestLogLevel.shouldLog(br.getExchange())) {
				return false;
			}
		}

		if (requestQueue != null) {
			ObjectNode original = (ObjectNode) br.getOriginal();

			// Can happen if this wasn't a real bid
			if (original == null)
				return false;

			ObjectNode ext = (ObjectNode) original.get("ext");
			if (ext != null) {
				ext.put("timestamp", System.currentTimeMillis());
				ext.put("exchange", br.getExchange());
			} else {
				ObjectNode child = factory.objectNode();
				child.put("timestamp", System.currentTimeMillis());
				child.put("exchange", br.getExchange());
				original.set("ext", child);
			}
			original.put("logtype", "requests");
			requestQueue.addString(original.toString());

		}

		return true;
	}

	/**
	 * Sends an RTB bid out on the appropriate ZeroMQ queue
	 *
	 * @param bid BidResponse. The bid
	 */
	public void sendBid(BidRequest br, BidResponse bid) {
		if (bid.isNoBid()) // this can happen on Adx, as BidResponse code is
			// always 200, even on nobid
			return;

		////////////// UNIFIED LOGGER ///////////////
		if (request2Queue != null)
			request2Queue.add(br.getOriginal());
		/////////////////////////////////////////////

		if (bidQueue != null)
			bidQueue.add(bid);

		AccountingCache.getInstance().incrementEvent(bid.adid, ".bids");
	}

	/**
	 * Channel to send no bid information
	 *
	 * @param nobid NobidResponse. Info about the no bid
	 */
	public void sendNobid(NobidResponse nobid) {
		if (nobidQueue != null)
			nobidQueue.add(nobid);
	}

	/**
	 * Inject a feedback message into the request log
	 *
	 * @param feedback AdxFeedback. A feedback id and message.
	 */
	public void sendAdxFeedback(AdxFeedback feedback) {
		if (requestQueue == null)
			return;
		requestQueue.add(feedback);
	}

	/**
	 * Sends an RTB win out on the appropriate 0MQ queue
	 *
	 * @param hash    String. The bid id.
	 * @param cost    String. The cost component of the win.
	 * @param lat     String. The latitude component of the win.
	 * @param lon     String. The longitude component of the win.
	 * @param adId    String. The campaign adid of this win.
	 * @param cridId  String. The creative id of this win.
	 * @param pubId   String. The publisher id component of this win/
	 * @param image   String. The image part of the win.
	 * @param forward String. The forward URL of the win.
	 * @param price   String. The bid price of the win.
	 * @param adm     String. the adm that was returned on the win notification. If
	 *                null, it means nothing was returned.
	 */
	public void sendWin(String hash, String cost, String lat, String lon, String adId, String cridId, String pubId,
			String image, String forward, String price, String adm, String adtype, String domain, String bidType) {
		WinObject win = new WinObject(hash, cost, lat, lon, adId, cridId, pubId, image, forward, price, adm, adtype,
				domain, bidType);
		if (winsQueue != null)
			winsQueue.add(win);
		AccountingCache.getInstance().increment(adId,cridId,price);
		AccountingCache.getInstance().incrementEvent(adId, ".wins");
	}

	/**
	 * Send click info.
	 *
	 * @param target String. The URI of this click data
	 */
	public void publishClick(String target, String uid) {
		if (clicksQueue != null) {
			PixelClickConvertLog log = new PixelClickConvertLog();
			log.create(target);
			log.type = log.CLICK;
			log.uid = uid;
			if (log.debug)
				logger.info("Click record: {}", log);
			clicksQueue.add(log);

			AccountingCache.getInstance().incrementEvent(log.ad_id,".clicks");
		}
	}

	/**
	 * Send pixel info. This fires when the ad actually loads into the users web
	 * page.
	 *
	 * @param target String. The URI of this pixel data
	 * @param uid    String. The uid of the pixel.
	 */
	public void publishPixel(String target, String uid) {
		if (pixelsQueue != null) {
			PixelClickConvertLog log = new PixelClickConvertLog();
			log.create(target);
			log.type = log.PIXEL;
			log.uid = uid;
			log.handleFakeWin();
			if (log.debug) {
				logger.info("Pixel record: {}", log);
			}
			pixelsQueue.add(log);

			AccountingCache.getInstance().incrementEvent(log.ad_id, ".pixels");
		}
	}

	/**
	 * Publish the application callback event to the queue
	 * 
	 * @param query String. The query that was used.
	 * @param uid   String. The cookue user id.
	 */
	public void publishPostbackEvent(String query, String uid) {
		PostbackEventLog e = new PostbackEventLog(query);
		if (postbackQueue != null) {
			e.uid = uid;
			if (e.debug)
				logger.info("Postback record {}", e);
			postbackQueue.add(e);
		}
		AccountingCache.getInstance().incrementEvent(e.adid, ".postback");
	}

	/**
	 * Publish the video callback event to the queue
	 * 
	 * @param request HttpServletRequest. The request that was used.
	 * @param uid     String. The cookue user id.
	 */
	public void publishVideoEvent(HttpServletRequest request, String uid) {
		String queryString = request.getQueryString();
		VideoEventLog log = new VideoEventLog(queryString);
		if (videoeventsQueue != null) {
			log.uid = uid;
			if (log.debug)
				logger.info("Videoevent: {}", log);
			videoeventsQueue.add(log);
		}
		AccountingCache.getInstance().incrementEvent(log.adid,".videoevent");
	}

	public void publishFraud(FraudLog m) {
		if (forensiqsQueue != null) {
			forensiqsQueue.add(m);
		}
	}

	/**
	 * Send conversion info. Unused.... page.
	 *
	 * @param target String. The URI of this pixel data
	 */
	public void publishConvert(String target) {
		PixelClickConvertLog log = new PixelClickConvertLog();
		log.create(target);
		log.type = log.CONVERT;
		if (clicksQueue != null) {
			clicksQueue.add(log);
		}
		AccountingCache.getInstance().incrementEvent(log.ad_id,".convert");
	}
	public void recordBid(BidResponse br) {
		RecordedBid rb = new RecordedBid();
		rb.setPrice(Double.toString(br.cost));
		rb.setAdType(br.adtype);
		rb.setId(br.oidStr);

		if (br.br.isSite())
			rb.setBidType("SITE");
		else
			rb.setBidType("APP");

		rb.setEndtime(System.currentTimeMillis() + RTxCF.getInstance().ttl);
		if (br.frequencyCap != null) {
			rb.setFrequencyCap(br.frequencyCap);
		}
		try {
			bidCachePool.recordBid(rb, RTxCF.getInstance().ttl);
		} catch (Exception e) {
			logger.error("Can't record bid: {}, ZEROSPIKE ERROR: {}", br.oidStr, e);
		}

	}
	public void recordVastVideo(String vast, String key) throws Exception {
		bidCachePool.setVideo(key, vast, RTxCF.getInstance().ttl);
	}
	public String getVastVideo(HttpServletRequest request) {
		String payload = request.getQueryString();
		String[] parts = payload.split("&");
		String key = null;
		for (int i = 0; i < parts.length; i++) {
			String what = parts[i];
			String[] t2 = what.split("=");
			if (t2.length == 2) {
				t2[0] = t2[0].trim();
				t2[1] = t2[1].trim();
				switch (t2[0]) {
				case "key":
					key = t2[1];
					try {
						String vast = (String) bidCachePool.getVideo(key);
						if (vast == null) {
							logger.warn("Vast tag requested by {} was not in the cache, returning null", payload);
						}
						return vast;
					} catch (Exception e) {
						logger.error("Error from Hazelcast: {}, retrieving vast for: {}", e.toString(), payload);
						return null;
					}
					case "file":
						try {
							String vast = Charset.defaultCharset()
									.decode(ByteBuffer.wrap(Files.readAllBytes(Paths.get(t2[1])))).toString();
							if (vast == null) {
								logger.warn("Vast tag requested by {} was not in the cache, returning null", payload);
							}
							return vast;
						} catch (Exception e) {
							logger.error("Error from file: {}, retrieving vast for: {}", e.toString(), payload);
							return null;
						}
					case "s3":
						try {
							String vast = RTxCF.readS3(t2[1]);
							return vast;
						} catch (Exception e) {
							logger.error("Error from file: {}, retrieving vast for: {}", e.toString(), payload);
							return null;
						}
				default:
				}
			}
		}
		logger.warn("Vast tag requested by {} did not have the key attribute, returning null", payload);
		return null;
	}
	public String deleteBidFromCache(String hash) throws Exception {
		RecordedBid rb = bidCachePool.getAndDeleteBid(hash);
		if (rb == null)return null;
		if (rb.getFrequencyCap() != null) {
			for (int i = 0; i < rb.getFrequencyCap().size(); i++) {
				FrequencyCap c = rb.getFrequencyCap().get(i);
				FrequencyCap.handleExpiry(c.capKey, c.capTimeout, c.capTimeUnit);
			}
		}
		return rb.getAdType();
	}
	public RecordedBid getBidData(String oid) throws Exception{return bidCachePool.getBid(oid);
	}
}
class CommandLoop implements q.x.rtx.nx.mq.MessageListener<Object> {
	RTxCF config = RTxCF.getInstance();
	long time = 0;
	public long getDeltaTime() {
		return (System.currentTimeMillis() - time) / 1000;
	}
	@Override
	public void onMessage(String arg0, Object xitem) {
		boolean controller = false;
		Controller.logger.info("GOT MESSAGE: {}", xitem);
		if(xitem instanceof Ping){return;}
		BasicCommand item = (BasicCommand) xitem;
		if (item.from != null)
			controller = item.from.startsWith("crosstalk");
		time = System.currentTimeMillis();
		try {
			if(item.from != null && (item.from.equals(RTxCF.instanceName))){return;}
			if (item.to != null && (item.to.equals("*") == false)) {
				boolean mine = RTxCF.instanceName.matches(item.to);
				if (item.to.equals("") == false && !mine) {
					Controller.getInstance().logger.debug("ControllerCommandLoop:onMessage: {}, wasn't for me", item);
					return;
				}
			}
		} catch (Exception error) {
			try {
				Echo m = new Echo();
				m.from = RTxCF.instanceName;
				m.to = item.from;
				m.id = item.id;
				m.status = "error";
				m.msg = error.toString();
				Controller.getInstance().responseQueue.add(m);
				Controller.getInstance().logger.debug("Controller:onMessage: {}, error: {}", item, error.toString());
				return;
			} catch (Exception e) {
				e.printStackTrace();
				return;
			}

		}
		try {
			Runnable task = null;
			Thread thread;
			switch (item.cmd) {
			case Controller.SHUTDOWNNOTICE:
				try {
					if (controller) {
						DeadmanSwitch s = RTxCF.getInstance().deadmanSwitch;
						if (s != null) {
							Controller.getInstance().logger.warn("Controller: {} has shutdown, key deleted: {}.",
									item.from, s.key);
							s.deleteKey();
						}
					} else {
						Controller.getInstance().logger.info("Bidder {} has shut down.", item.from);
					}
				} catch (Exception error) {
					try {
						Controller.getInstance().logger.error("Error setting shutdown notice for: {}, error: {}",
								item.from, error.toString());
					} catch (Exception e) {
						System.out.println("SEVERE ERROR Getting controller instance: " + e);
					}

				}
				break;

			case Controller.GET_PRICE:
				if (!controller)
					return;

				task = () -> {
					try {
						Controller.getInstance().getPrice(item);
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				};
				thread = new Thread(task);
				thread.start();
				break;
			case Controller.SET_PRICE:
				if (!controller)
					return;

				task = () -> {
					try {
						Controller.getInstance().setPrice((SetPrice) item);
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				};
				thread = new Thread(task);
				thread.start();
				break;
			case Controller.ADD_CAMPAIGN:
				if (!controller)
					return;

				task = () -> {
					try {
						if (item.target.contains(","))
							Controller.getInstance().addCampaignsList(item);
						else
							Controller.getInstance().addCampaign(item);
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				};
				thread = new Thread(task);
				thread.start();

				break;

			case Controller.CONFIGURE_AWS_OBJECT:
				if (!controller)
					return;

				task = () -> {
					try {
						Controller.getInstance().configureAwsObject(item);
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				};
				thread = new Thread(task);
				thread.start();

				break;

			case Controller.ADD_CAMPAIGNS_LIST:
				if (!controller)
					return;

				task = () -> {
					try {
						Controller.getInstance().addCampaignsList(item);
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				};
				thread = new Thread(task);
				thread.start();

				break;

			case Controller.LIST_CAMPAIGNS:
				try {
					String list = "";
					for (Campaign c : RTxCF.getInstance().getCampaignsListReal()) {
						if (c != null)
							list += c.name + " ";
					}
					BasicCommand cmd = new ListCampaignsResponse(item.from, RTxCF.instanceName, list);
					cmd.from = RTxCF.instanceName;
					cmd.to = item.to;
					cmd.id = item.id;
					Controller.getInstance().responseQueue.add(cmd);

				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

				break;

			case Controller.LIST_MEMBERS:
				try {
					String list = "";
					List<String> members = null;
					for (String bidder : members) {
						list += bidder + " ";
					}

					BasicCommand cmd = new ListMembersResponse(item.from, RTxCF.instanceName, list);
					cmd.from = RTxCF.instanceName;
					cmd.to = item.to;
					cmd.id = item.id;
					Controller.getInstance().responseQueue.add(cmd);

				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

				break;

			case Controller.DEL_CAMPAIGN:
				if (!controller)
					return;

				task = () -> {
					try {
						Controller.getInstance().deleteCampaign(item);
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				};
				thread = new Thread(task);
				thread.start();

				break;
			case Controller.STOP_BIDDER:
				if (!controller)
					return;

				Controller.getInstance().stopBidder(item);
				break;
			case Controller.START_BIDDER:
				if (!controller)
					return;

				Controller.getInstance().startBidder(item);
				break;
			case Controller.ECHO:
				break;
			case Controller.HEARTBEAT_CROSSTALK:
				DeadmanSwitch s = RTxCF.getInstance().deadmanSwitch;
				if (s != null)
					s.updateKey(item.target);
				break;
			case Controller.SETLOGLEVEL:
				Controller.getInstance().setLogLevel(item);
				break;
			case Controller.SET_WEIGHTS:
				Controller.getInstance().setWeights(item);
				break;
			default:
				Controller.getInstance().notHandled(item);
			}

		} catch (Exception error) {
			try {
				item.msg = error.toString();
				item.to = item.from;
				item.from = RTxCF.getInstance().instanceName;
				item.status = "error";
				Controller.getInstance().responseQueue.add(item);
				error.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}
			error.printStackTrace();
		}

	}
}
