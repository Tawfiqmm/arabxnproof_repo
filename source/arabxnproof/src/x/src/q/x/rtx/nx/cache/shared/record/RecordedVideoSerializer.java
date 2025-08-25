package q.x.rtx.nx.cache.shared;

import java.io.IOException;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hazelcast.nio.ObjectDataInput;
import com.hazelcast.nio.ObjectDataOutput;

public class RecordedVideoSerializer implements MySerializer<q.x.rtx.conf.RecordedVideo>{
	
	private static ObjectMapper mapper = new ObjectMapper();
	 static {
	        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
	        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	 }

	@Override
	public Class<q.x.rtx.conf.RecordedVideo> typeClass() {
		 return q.x.rtx.conf.RecordedVideo.class;
	}

	@Override
	public q.x.rtx.conf.RecordedVideo read(ObjectDataInput inp) throws IOException {
		String id = inp.readUTF();
		String name = inp.readUTF();
        Long endtime = inp.readLong();
      
        return new q.x.rtx.conf.RecordedVideo(id, name, endtime);
    		
	}

	@Override
	public void write(ObjectDataOutput out, q.x.rtx.conf.RecordedVideo obj) throws IOException {
		out.writeUTF(obj.getId());
		out.writeUTF(obj.getName());
		out.writeLong(obj.getEndtime());
	}

}
