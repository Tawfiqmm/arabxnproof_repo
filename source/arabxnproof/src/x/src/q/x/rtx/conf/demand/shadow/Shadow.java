package q.x.rtx.conf;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import com.hazelcast.map.IMap;
import q.x.rtx.qps.RTx;
import q.x.cx.Cx;

public class Shadow {
	private volatile IMap<String, Campaign> campaigns;
	private volatile Map<String, Campaign> scampaigns = new ConcurrentHashMap<>();
	Object lock = new Object();
	public Shadow(){campaigns = RTx.getSharedInstance().getMap("CONTEXT");}
	public void runUsingElk(){scampaigns.entrySet().forEach(e -> {e.getValue().runUsingElk();});}
	public void delete(String key) {
		synchronized (lock) {
			campaigns.remove(key);
			scampaigns.remove(key);
		}
		Preshuffle.getInstance().compile();
	}
	public Campaign get(String key){return scampaigns.get(key);}
	public void add(Campaign camp) {
		synchronized (lock) {
			try {
				if (camp.isActive() && camp.isRunnable())
					scampaigns.put("" + camp.id, camp);
				campaigns.put("" + camp.id, camp);
			} catch (Exception error) {
				error.printStackTrace();
			}
		}
	}
	public Set<Entry<String, Campaign>> entrySet() {return scampaigns.entrySet();}
	public Set<Entry<String, Campaign>> entrySet(String customer_id) {
		if (customer_id.equals("root"))return entrySet();
		Set<Entry<String,Campaign>> entries = new HashSet<>();
		scampaigns.entrySet().forEach(entry->{
			Campaign c = entry.getValue();
			System.out.println(c.toJson());
			if (entry.getValue() != null  && entry.getValue().customer_id.equals(customer_id))
				entries.add(entry);
		});
		return entries;
	}
	public int size(){return scampaigns.size();}
	public void remove(Campaign camp){delete("" + camp.id);}
	public void clear() {
		scampaigns.clear();
		campaigns.clear();
		Preshuffle.getInstance().compile();
	}
	public List<Campaign> getCampaigns() {
		List<Campaign> list = new ArrayList<>();
		scampaigns.forEach((k,v)->{list.add(v);});
		return list;
	}
public void refresh(){
synchronized(lock){scampaigns.clear();campaigns.entrySet().forEach(entry -> {scampaigns.put(entry.getKey(), entry.getValue());});}
	}
}
