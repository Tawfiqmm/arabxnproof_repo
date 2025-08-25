package q.x.rtx.format.text.json.openrtb.v25.ads.nativeads.assets;

import java.util.List;

public class Entity {
	public String text;
	public String value;	
	public String label;
	public String url;			
	public String fallback;
	public Integer w;
	public Integer h;
	public Integer type;	
	public Integer duration;
	public Integer linearity;
	public String protocol;
	public List<String>clicktrackers;
	public Integer bitrate;
	public String mime_type;
	public String vasturl;
	public String callToAction;
	public Entity(){}
	public StringBuilder toStringBuilder(int index,int type) {
		StringBuilder sb = new StringBuilder();
		sb.append("{\"id\":");
		sb.append(index);
		sb.append(",");
		switch(type) {
		case Asset.TITLE:
			sb.append("\"title\":{");
			sb.append("\"text\":\"");
			sb.append(text);
			sb.append("\"}");
			break;
		case Asset.IMAGE:
			sb.append("\"img\":{");
			sb.append("\"url\":\"");
			sb.append(url);
			sb.append("\",\"w\":");
			sb.append(w);
			sb.append(",\"h\":");
			sb.append(h);
			sb.append("}");
			break;
		case Asset.DATA:
			sb.append("\"data\":{");
			sb.append("\"value\":\"");
			sb.append(value);
			sb.append("\"}");
			break;
		case Asset.VIDEO:
			sb.append("\"video\":{");
			sb.append("\"vasttag\":\"");
			sb.append(value);
			sb.append("\"}");
			break;
		}
		if (callToAction != null) {
			sb.append(",");
			sb.append("\"link\":{");
			sb.append("\"url\":\"");
			sb.append(callToAction);
			sb.append("\"}");
		}
		sb.append("}");
		return sb;
	}
}
