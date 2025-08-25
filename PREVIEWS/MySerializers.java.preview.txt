package q.x.rtx.nx.cache.shared;

import java.io.IOException;
import com.hazelcast.config.SerializationConfig;
import com.hazelcast.config.SerializerConfig;
import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;
import com.hazelcast.nio.serialization.StreamSerializer;

public enum MySerializers implements StreamSerializer {
    RecordedBid(new RecordedBidSerializer()),
	RecordedVideo(new RecordedVideoSerializer()),
	RecordedMisc(new RecordedMiscSerializer());
    private final MySerializer serializer;
    private MySerializers(MySerializer serializer) {
        this.serializer = serializer;
    }
    public int getTypeId(){return ordinal() + 1;}
    public void destroy() {}
    public Object read(ObjectDataInput inp) throws IOException {
        return this.serializer.read(inp); 
    }
    public void write(ObjectDataOutput out, Object obj) throws IOException {
        this.serializer.write(out, obj);
    }
    public static void register(SerializationConfig config) {
        for (MySerializers ser : MySerializers.values()) {
            SerializerConfig sc = new SerializerConfig();
            sc.setImplementation(ser).setTypeClass(ser.serializer.typeClass());
            config.addSerializerConfig(sc);
        }
    }
}
