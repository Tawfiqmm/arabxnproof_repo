package q.x.rtx.format.text.json.openrtb.v25.ads.nativeads.creative;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Link {
	public String url;
	public String fallback;
	public List<String> clicktrackers;
	public Link(){}
	@JsonIgnore
	public StringBuilder getStringBuilder() {
		StringBuilder buf = new StringBuilder();
		buf.append("{\"url\":\"");
		buf.append(url);
		buf.append("\",\"fallback\":\"");
		buf.append(fallback);
		buf.append("\",\"clicktrackers\":[");
		for (int i=0;i<clicktrackers.size();i++) {
			buf.append("\"");
			buf.append(clicktrackers.get(i));
			buf.append("\"");
			if (i+1 != clicktrackers.size()) 
				buf.append(",");
		}
		buf.append("]}");
		return buf;
	}
}
