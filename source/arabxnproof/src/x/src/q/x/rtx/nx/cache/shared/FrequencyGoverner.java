package q.x.rtx.nx.cache.shared;

import q.x.rtx.conf.RecordedBid;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;

public class FrequencyGoverner {
    private volatile FreqSetCache eset = FreqSetCache.getInstance();
    public static volatile boolean  silent = false;
    public String name;
    long timeout = 900;
    public FrequencyGoverner(long timeout) throws Exception {
        this.timeout = timeout;
    }
    public FrequencyGoverner(){}
    public void add(String id){eset.add(id, timeout);}
    public void add(String camp, BidRequest br) {
        StringBuilder sb = new StringBuilder(camp);
        sb.append(":");
        sb.append(br.synthkey);
        String key = sb.toString();
        add(key);
    }
    public boolean contains(String adId, BidRequest br) {
        if(silent)return false;
        StringBuilder sb = new StringBuilder(adId);
        sb.append(":");
        sb.append(br.synthkey);
        String key = sb.toString();
        return contains(key);
    }
    public boolean containsRecordedBid(String id) throws Exception {
    	RecordedBid bid = BidCachePool.getInstance().getBid(id);
    	if (bid != null)return true;
    	return false; 	
    }
    public boolean contains(String id){return eset.contains(id);}
    public void clear(){eset.clear();}
    public static void main(String[] args) throws Exception {
        FrequencyGoverner fg1 = new FrequencyGoverner( 900);
        fg1.name = "FG1";
        FrequencyGoverner fg2 = new FrequencyGoverner(900);
        fg2.name = "FG2";
        Thread.sleep(1000);
        fg1.add("hello");
        Thread.sleep(100);
        System.out.println(fg2.contains("hello"));
        Thread.sleep(100);
        System.out.println(fg2.contains("hello"));
    }
}
