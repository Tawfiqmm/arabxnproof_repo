package q.x.rtx.format.text.json.openrtb.v25.ads.nativeads.creative;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import q.x.rtx.qps.Controller;
import q.x.rtx.conf.Creative;
import q.x.rtx.conf.URIEncoder;
import q.x.rtx.format.text.json.openrtb.v25.ads.nativeads.assets.Asset;
import q.x.rtx.format.text.json.openrtb.v25.ads.nativeads.assets.Entity;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;
import q.x.rtx.nx.state.tools.DbTools;

public class NativeCreative {
		public List<Asset> assets = new ArrayList<Asset>();
		public Link link;
		public List<String> native_trk_urls;
		public String native_link;
		public List<String> native_assets;
		public String native_js_tracker;
		public Integer native_context;
		public Integer native_contextsubtype;
		public Integer native_plcmttype;
		public Integer native_plcmtct = 1;
		transient public Map<Integer,Entity> dataMap = new HashMap();
		transient public Asset img;
		transient public Asset video;
		transient public Asset title;
		transient public String callToAction; /* when the link is not empty */
	public NativeCreative(){}
	public NativeCreative(JsonNode node) throws Exception {
		if (node.get("native_assets") != null) {
			ArrayNode an = (ArrayNode)node.get("native_assets");
			native_assets = new ArrayList<>();
			for (int i=0;i<an.size();i++) {
				native_assets.add(an.get(i).textValue());
			}
		}
		if (node.get("native_link") != null) 
			native_link = node.get("native_link").textValue();
		if (node.get("native_js_tracker") != null)
			native_js_tracker = node.get("native_js_tracker").textValue();
		if (node.get("native_trk_urls") != null) {
			ArrayNode an = (ArrayNode)node.get("native_trk_urls");
			native_trk_urls = new ArrayList<>();
			for (int i=0;i<an.size();i++) {
				native_trk_urls.add(an.get(i).textValue());
			}
		}
		if (node.get("native_context") != null) {
			native_context = node.get("native_context").asInt();
		}
		if (node.get("native_contextsubtype") != null) {
			native_contextsubtype = node.get("native_contextsubtype").asInt();
		}
		if (node.get("native_plcmttype") != null)native_plcmttype = node.get("native_plcmttype").asInt();
		if (node.get("native_assets") != null) {
			ArrayNode an = (ArrayNode)node.get("native_assets");
			for (int i=0;i<an.size();i++) {
				String sa = an.get(i).asText();
				ObjectNode oj = DbTools.mapper.readValue(sa, ObjectNode.class);
				assets.add(new Asset(oj));
			}
		}
	}	
	public void encode() {
		for (Asset a : assets) {
			if (a.title != null) {
				title = a;
				if (a.link != null) {
					title.title.callToAction = callToAction = a.link.url;
				}
			}
			else
			if (a.img != null) {
				img = a;
				if (a.link != null)
					img.img.callToAction = a.link.url;
			}
			else
			if (a.video != null) {
				video = a;
				if (a.link != null)
					video.video.callToAction = a.link.url;
			}
			else {
				if (a.link != null)
					a.data.callToAction = a.link.url;
				dataMap.put(a.getDataType(), a.data);
			}
		}
	}
	public String  getEncodedAdm(BidRequest br) {
		StringBuilder buf = new StringBuilder();
		buf.append("{\"native\":{\"ver\":1,");
		buf.append("\"link\":");
		buf.append(link.getStringBuilder());
		buf.append(",\"assets\":[");
		int index = -1; // index of the asset in the bid request
		for (int i = 0; i < assets.size(); i++) {
			Asset a = assets.get(i);
index = br.getNativeAdAssetIndex(a.getEntityName(), a.getDataKey(), a.getDataType());
			if (i != -1) {
				buf.append(a.toStringBuilder(index));
				if (i + 1 != assets.size()) buf.append(",");
			}
		}
		buf.append("]}}");
		return URIEncoder.myUri(buf.toString());
	}
	public String getEscapedAdm(BidRequest br) {
		StringBuilder buf = new StringBuilder();
		buf.append("{\"native\":{\"ver\":1,");
		buf.append("\"link\":");
		buf.append(link.getStringBuilder());
		buf.append(",\"assets\":[");
		int index = -1;
		for (int i = 0; i < assets.size(); i++) {
			Asset a = assets.get(i);
			index = br.getNativeAdAssetIndex(a.getEntityName(), a.getDataKey(), a.getDataType());
			if (i != -1) {
				buf.append(a.toStringBuilder(index));
				if (i + 1 != assets.size())
					buf.append(",");
			}
		}
		buf.append("]}}");
		String contents = buf.toString();
		contents = contents.replaceAll("\"", "\\\\\"");
		return contents;
	}
}
