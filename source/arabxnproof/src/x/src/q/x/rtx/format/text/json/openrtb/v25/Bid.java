package q.x.rtx.format.text.json.openrtb.v25;

import java.io.IOException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Bid {
	transient static ObjectMapper mapper = new ObjectMapper();
	public String id;
	public String impid;
	public double price;
	public String adid;
	public String nurl;
	public String cid;
	public String crid;
	public String iurl;
	public String type = "bids";
	public Bid(){}
	public Bid(String s) throws Exception {
	    ObjectMapper mapper = new ObjectMapper();
		mapper.setSerializationInclusion(Include.NON_NULL);
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		Map map = mapper.readValue(s,Map.class);
		id = (String)map.get("id");
		List list = (List)map.get("seatbid");
		map = (Map)list.get(0);
		list = (List)map.get("bid");
		map = (Map)list.get(0);
		impid = (String)map.get("impid");
		price = (Double)map.get("price");
		adid = (String)map.get("adid");
		nurl = (String)map.get("nurl");
		cid = (String)map.get("cid");
		crid = (String)map.get("crid");
		iurl = (String)map.get("iurl");
	}
	@Override
	public String toString() {
		try{return mapper.writer().writeValueAsString(this);}catch(JsonProcessingException e){e.printStackTrace();}
		return null;
	}
}
