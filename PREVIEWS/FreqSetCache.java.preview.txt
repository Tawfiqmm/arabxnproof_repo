package q.x.rtx.nx.cache.shared;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hazelcast.config.Config;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import q.x.rtx.qps.RTx;
import q.x.rtx.conf.RTxCF;
import java.util.concurrent.TimeUnit;

public enum FreqSetCache{
    INSTANCE;
    private static ObjectMapper mapper = new ObjectMapper();
    static private volatile IMap<String, String> cache;
    static public long expire = 900;
    static public boolean readBackup = true;
    public static final String NAME = "FREQUENCY";
    public static FreqSetCache getInstance(){
        if (cache != null)return INSTANCE;
        Config config = RTx.getSharedInstance().getConfig();
        cache =  RTx.getSharedInstance().getMap(NAME);
        config.getMapConfig(NAME)
                .setAsyncBackupCount(RTxCF.getInstance().backups)
                .setReadBackupData(readBackup);
        return INSTANCE;
    }
    public static FreqSetCache getClientInstance(HazelcastInstance inst){
        if (cache != null)return INSTANCE;
        cache =  RTx.getSharedInstance().getMap(NAME);
        return INSTANCE;
    }    
    public IMap getMap(){return cache;}
    public String get(String id){return cache.get(id);}
    public void add(String id){cache.set(id,id, expire, TimeUnit.MILLISECONDS);}
    public void add(String id, long timeout){cache.set(id,id, timeout, TimeUnit.MILLISECONDS);}
    public boolean contains(String id){return cache.containsKey(id);}
    public void remove(String id){cache.remove(id);}
    public void clear(){cache.clear();}
    public int size(){return cache.size();}
}
