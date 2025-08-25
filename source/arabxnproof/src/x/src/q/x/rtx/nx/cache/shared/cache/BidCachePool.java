package q.x.rtx.nx.cache.shared;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hazelcast.config.Config;
import com.hazelcast.config.MapStoreConfig;
import com.hazelcast.core.EntryEvent;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import com.hazelcast.map.listener.EntryEvictedListener;
import com.hazelcast.query.Predicate;
import com.hazelcast.query.impl.predicates.SqlPredicate;
import com.hazelcast.topic.ITopic;
import q.x.rtx.qps.RTx;
import q.x.rtx.commands.Echo;
import q.x.rtx.conf.RTxCF;
import q.x.rtx.conf.RecordedBid;
import q.x.rtx.conf.RecordedVideo;

public enum BidCachePool {
	INSTANCE;
	public static final String TOKENCACHE = "TOKENCACHE";
	public static final String BIDCACHE = "BIDCACHE";
	public static final String VIDEO = "VIDEO";
	public static final String MISC = "MISC";
	private static final Logger logger = LoggerFactory.getLogger(BidCachePool.class);
	private static ObjectMapper mapper = new ObjectMapper();
	static {
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	}
	static Map<String,Map<String,List<WatchInterface>>> watchMap = new HashMap();
	static {
		watchMap.put(MISC, new HashMap());
		watchMap.put(VIDEO, new HashMap());
		watchMap.put(BIDCACHE,  new HashMap());
		watchMap.put(TOKENCACHE, new HashMap());
	}
	static private volatile IMap<String, TokenData> tokenCache;
	static private volatile IMap<String, RecordedBid> bidCache;
	static private volatile IMap<String, Echo> memberCache;
	static private volatile IMap<String, RecordedVideo> videoCache;
	static private volatile IMap<String, RecordedMisc> miscCache;
	static public boolean readBackup = true;
	static public String mapstoreJDBC = null;
	HazelcastInstance inst;
	public static BidCachePool getInstance(HazelcastInstance inst) {
		INSTANCE.inst =inst;
		if (bidCache == null) {
			MapStoreConfig mapStoreCfg;
			Config config = inst.getConfig();			
			String name = "BIDCACHE";
			bidCache = inst.getMap(name);
			config.getMapConfig(name).setAsyncBackupCount(RTxCF.getInstance().backups).setReadBackupData(readBackup);
			
			             	                System.out.println("Data Cache in Memory");
			
			if (RTx.isLeader() && RTxCF.getInstance().mapstoredriver != null) {
				int k = BidCacheStore.initialize(bidCache);
				logger.info("Bid cache initialized with {} entries", k);
			}else logger.info("Bid cache skipped initialization");

			if (RTxCF.getInstance().mapstoredriver != null) {
				mapStoreCfg = new MapStoreConfig();
				mapStoreCfg.setClassName(BidCacheStore.class.getName()).setEnabled(true);
				config.getMapConfig(name).setMapStoreConfig(mapStoreCfg);
			}
			name = "TOKENCACHE";
			tokenCache = inst.getMap(name);
			config.getMapConfig(name).setAsyncBackupCount(RTxCF.getInstance().backups).setReadBackupData(readBackup);
			tokenCache.addEntryListener(new EntryEvictedListener<String, TokenData>() {
				@Override
				public void entryEvicted(EntryEvent<String, TokenData> event) {
					System.out.println("Token deleted: " + event.getKey());
					handleWatch(TOKENCACHE, event.getKey());
				}
			}, true);
			name = "MEMBER";
			memberCache = inst.getMap(name);
			config.getMapConfig(name).setAsyncBackupCount(RTxCF.getInstance().backups).setReadBackupData(readBackup);
			name = "VIDEO";
			videoCache = inst.getMap(name);
			config.getMapConfig(name).setAsyncBackupCount(RTxCF.getInstance().backups).setReadBackupData(readBackup);
			videoCache.addEntryListener(new EntryEvictedListener<String, RecordedVideo>() {
				@Override
				public void entryEvicted(EntryEvent<String, RecordedVideo> event) {
					if (RTx.isLeader() && RTxCF.getInstance().mapstoredriver != null) {
						VideoCacheStore.evict(event.getKey());
					}
					handleWatch(VIDEO, event.getKey());
				}
			}, true);
			if (RTx.isLeader() && RTxCF.getInstance().mapstoredriver != null) {
				int k = VideoCacheStore.initialize(videoCache);
				logger.info("Video cache initialized with {} entries", k);
			} else
				logger.info("Video cache skipped initialization");
			if (RTxCF.getInstance().mapstoredriver != null) {
				mapStoreCfg = new MapStoreConfig();
				mapStoreCfg.setClassName(VideoCacheStore.class.getName()).setEnabled(true);
				config.getMapConfig(name).setMapStoreConfig(mapStoreCfg);
			}
			name = "MISC";
			miscCache = inst.getMap(name);
			config.getMapConfig(name).setAsyncBackupCount(RTxCF.getInstance().backups).setReadBackupData(readBackup);
			miscCache.addEntryListener(new EntryEvictedListener<String, RecordedMisc>() {
				@Override
				public void entryEvicted(EntryEvent<String, RecordedMisc> event) {
					if (RTx.isLeader() && RTxCF.getInstance().mapstoredriver != null) {
						MiscCacheStore.evict(event.getKey());
					}
					handleWatch(MISC,event.getKey());
				}
			}, true);
			if (RTx.isLeader() && RTxCF.getInstance().mapstoredriver != null) {
				int k = MiscCacheStore.initialize(miscCache);
				logger.info("Misc cache initialized with {} entries", k);
			} else
				logger.info("Misc cache skipped initialization");
			if (RTxCF.getInstance().mapstoredriver != null) {
				mapStoreCfg = new MapStoreConfig();
				mapStoreCfg.setClassName(MiscCacheStore.class.getName()).setEnabled(true);
				config.getMapConfig(name).setMapStoreConfig(mapStoreCfg);
			}
		}
		return INSTANCE;
	}
	static void handleWatch(String category, String key) {
		List<WatchInterface> ifcs = watchMap.get(category).get(key);
		if (ifcs != null)ifcs.stream().forEach(ifc -> ifc.callback(category, key));
	}
	public static BidCachePool getClientInstance(HazelcastInstance inst) {
		if (bidCache == null) {
			String name = "BIDCACHE";
			bidCache = inst.getMap(name);
			name = "MEMBER";
			memberCache = inst.getMap(name);
			name = "VIDEO";
			videoCache = inst.getMap(name);
			name = "MISC";
			miscCache = inst.getMap(name);
			bidCache.addEntryListener(new EntryEvictedListener<String, RecordedBid>() {
				@Override
				public void entryEvicted(EntryEvent<String, RecordedBid> event) {
					if (RTx.isLeader() && RTxCF.getInstance().mapstoredriver != null) {
						BidCacheStore.evict(event.getKey());
					}
					handleWatch(BIDCACHE, event.getKey());
				}
			}, true);
			miscCache.addEntryListener(new EntryEvictedListener<String, RecordedMisc>() {
				@Override
				public void entryEvicted(EntryEvent<String, RecordedMisc> event) {
					if (RTx.isLeader() && RTxCF.getInstance().mapstoredriver != null) {
						MiscCacheStore.evict(event.getKey());
					}
					handleWatch(MISC, event.getKey());
				}
			}, true);
			videoCache.addEntryListener(new EntryEvictedListener<String, RecordedVideo>() {
				@Override
				public void entryEvicted(EntryEvent<String, RecordedVideo> event) {
					if (RTx.isLeader() && RTxCF.getInstance().mapstoredriver != null) {
						VideoCacheStore.evict(event.getKey());
					}
					handleWatch(VIDEO, event.getKey());
				}
			}, true);
		}
		return INSTANCE;
	}
	public static BidCachePool getInstance(){return INSTANCE;}
	public static Map<String,Integer> getStats() {
		Map<String,Integer> map = new HashMap<>();
		map.put("bidcache",bidCache.size());
		map.put("videocache", videoCache.size());
		map.put("miscCache", miscCache.size());
		map.put("watch", watchMap.size());
		map.put("frequency", FreqSetCache.getInstance().size());
		map.put("campaigns", CampaignCache.getInstance().size());
		return map;
	}
	public HazelcastInstance getHazelcast(){return inst;}
	public void addWatch(String category, String key, WatchInterface ifc) throws Exception {
		var map = BidCachePool.watchMap.get(category.toUpperCase());
		var list = map.get(key);
		if (list == null) {
			list = new ArrayList();
			map.put(key, list);
		}
		if (list.contains(ifc))
			return;
		list.add(ifc);
	}
	public void deleteWatch(String category, String key) throws Exception {
		BidCachePool.watchMap.get(category.toUpperCase()).remove(key);
	}
	public void deleteWatch(String category, String key, WatchInterface ifc) throws Exception{
		var list = BidCachePool.watchMap.get(category.toUpperCase()).get(key);
		if (list == null)
			return;
		list.remove(ifc);
	}
	public Object get(String name, String predicate) {
		Object rets = null;
		switch(name) {
		case "bidcache":
			rets = bidCache.get(predicate);
			break;
		case "watch":
			rets = watchMap.get(predicate);
			break;
		case "videocache":
			rets = videoCache.get(predicate);
			break;
		case "miscCache":
			rets = miscCache.get(predicate);
			break;
		case "frequency":
			rets = FreqSetCache.getInstance().get(predicate);
			break;
		case "campaigns":
			rets = CampaignCache.getInstance().get(predicate);
			break;
		}
		return rets;
	}
	public Object query(String name, String sql) throws Exception {
		IMap imap = null;
		switch(name) {
		case "bidcache":
			imap = bidCache;
			break;
		case "videocache":
			imap = videoCache;
			break;
		case "miscCache":
			imap = miscCache;
		case "watch":
			return watchMap.entrySet();
		case "frequency":
			imap = FreqSetCache.getInstance().getMap();
			break;
		case "campaigns":
			imap = CampaignCache.getInstance().getMap();
			break;
		}
		Predicate predicate = null;
		if (sql != null && sql.trim().length() > 0)
			predicate = new SqlPredicate(sql);
		if (predicate == null)
			return imap.entrySet();
		else
			return imap.entrySet(predicate);
	}
	public void setMemberStatus(String key, Echo member) {
		memberCache.set(key, member, 60, TimeUnit.SECONDS);
	}
	public Echo getMemberStatus(String key) {
		Echo oj = memberCache.get(key);
		if (oj == null)return null;
		return mapper.convertValue(oj, Echo.class);
	}
	public int getMembersSize(){return memberCache.size();}
	public List<String> getMembersNames() {
		List<String> members = new ArrayList();
		memberCache.keySet().forEach(e -> {members.add(e);});
		return members;
	}
	public void recordBid(RecordedBid br, long timeout) {
		bidCache.setAsync(br.getId(), br, timeout, TimeUnit.SECONDS);
	}
	public RecordedBid getBid(String key) {
		RecordedBid rb = bidCache.get(key);
		return rb;
	}
	public void deleteBid(String key){bidCache.remove(key);}
	public RecordedBid getAndDeleteBid(String key) {
		RecordedBid rb = getBid(key);
		if (rb == null)return null;
		bidCache.remove(key);
		return rb;
	}
	public void setToken(String key, TokenData t) {
		tokenCache.set(key, t, RTxCF.TOKENTIMEOUT, TimeUnit.MINUTES);     
	}
	public TokenData getToken(String key) {
		return tokenCache.get(key);
	}
	public void setVideo(String key, String vast, long timeout) {
		RecordedVideo rv = new RecordedVideo(key, vast, System.currentTimeMillis() + timeout * 1000);
		videoCache.setAsync(key, rv);
	}
	public String getVideo(String key) {
		RecordedVideo oj = videoCache.get(key);
		if (oj == null)return null;
		return oj.getName();
	}
	public void set(String key, Object arg, long timeout) {
		RecordedMisc msc = new RecordedMisc(key, arg, System.currentTimeMillis() + timeout * 1000);
		miscCache.setAsync(key, msc, timeout, TimeUnit.SECONDS);
	}
	public static boolean ready() {
		if (miscCache == null)
			return false;
		if (videoCache == null)
			return false;
		if (bidCache == null)
			return false;
		if (memberCache == null)
			return false;
		return true;
	}
	public Object get(String key) {
		RecordedMisc msc = miscCache.get(key);
		if (msc == null)
			return null;
		return msc.getValue();
	}
	public long getAsNumber(String key) {
		RecordedMisc msc = miscCache.get(key);
		if (msc == null)
			return 0L;
		return (Long)msc.getValue();
	}
	public void del(String key){miscCache.remove(key);}
	public void increment(String key, long timeout, String units) {
		RecordedMisc x = miscCache.get(key);
		Long y = null;
		if (x == null) {
			y = 1L;
		} else {
			y = (Long) x.getValue();
			y++;
			timeout =  x.getEndtime() - System.currentTimeMillis();
			timeout /= 1000;
			if (timeout < 0)
				return;
		}
		set(key, y, timeout);
	}
	public void decrement(String key, long timeout, String units) {
		RecordedMisc x = miscCache.get(key);
		Long y = null;
		if (x == null) {
			y = 0L;
		} else {
			y = (Long) x.getValue();
			y--;
			timeout = System.currentTimeMillis() - x.getEndtime();
			timeout /= 1000;
			if (timeout < 0)
				return;
		}
		set(key, y, timeout);
	}
	public ITopic getReliableTopic(String name) {
		ITopic topic = RTx.getSharedInstance().getReliableTopic(name);
		return topic;
	}
}
