package q.x.rtx.nx.cache.shared;

import com.hazelcast.nio.serialization.Portable;
import com.hazelcast.nio.serialization.PortableFactory;
import q.x.rtx.nx.cache.AtomicBigDecimal;
import q.x.rtx.commands.Echo;
import q.x.rtx.conf.Campaign;

public class PortableJsonFactory implements PortableFactory {
    public static final int FACTORY_ID = 2;
    @Override
    public Portable create(int classId) {
        if (classId == Echo.CLASS_ID){return new Echo();} 
        if (classId == Campaign.CLASS_ID){return new Campaign();}
        if (classId == AtomicBigDecimal.CLASS_ID){return new AtomicBigDecimal();}
        return null;
    }
}
