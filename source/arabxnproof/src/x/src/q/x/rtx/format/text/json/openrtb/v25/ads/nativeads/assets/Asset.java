package q.x.rtx.format.text.json.openrtb.v25.ads.nativeads.assets;

import java.util.ArrayList;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class Asset  {
	public static final int DATA = 0;
	public static final int IMAGE = 1;
	public static final int LINK = 2;
	public static final int TITLE = 3;
	public static final int VIDEO = 4;
	public Entity title;
	public Entity link;
	public Entity img;
	public Entity data;
	public Entity video;
	public Asset(){}
	public Asset(ObjectNode oj) throws Exception {
		JsonNode x = oj.get("title");
		var str = x.get("text").asText();
		if (str.length()!= 0){title = new Entity();title.text = str;}
		x = oj.get("image");
		str = x.get("url").asText();
		if (str.length() != 0) {
			img = new Entity();
			img.url = str;
			img.w = x.get("w").asInt(0);
			img.h = x.get("h").asInt(0);
		}
		x = oj.get("link");
		str = x.get("url").asText();
		if (str != null) {
			link = new Entity();
			link.url = str;
			str = x.get("clicktracker").asText();
			link.clicktrackers = new ArrayList<>();
			link.clicktrackers.add(str);
			str = x.get("fallback").asText();
			link.fallback = str;
		}		
		x = oj.get("data");
		str = x.get("value").asText();
		if (str.length() != 0) {
			data = new Entity();
			data.value = str;
			data.label = x.get("label").asText();
			data.type = x.get("datatype").asInt();
		}		
		x = oj.get("video");
		str = x.get("htmltemplate").asText();
		if (str != null) {
			video = new Entity();
			video.vasturl = str;
			if (x.get("w") != null)video.w = x.get("w").asInt(0);
			if (x.get("h")!=null)video.h = x.get("h").asInt(0);
			if (x.get("mime_type") != null)video.mime_type = x.get("mime_type").asText();
			if (x.get("vast_video_duration") != null)video.duration = x.get("vast_video_duration").asInt(0);
			if (x.get("vast_video_protocol") != null)video.protocol = x.get("vast_video_protocol").asText();
			if (x.get("vast_video_linearity") != null)video.linearity = x.get("vast_video_linearity").asInt();
			if (x.get("vast_video_bitrate") != null)video.bitrate = x.get("vast_video_bitrate").asInt();
		}
		
	}
	@JsonIgnore
	public Entity getEntity() {
		switch(getType()) {
		case TITLE:return title;
		case LINK:return link;
		case IMAGE:return img;
		case DATA:return data;
		case VIDEO:return video;
		}
		return null;
	}
	@JsonIgnore
	public String getEntityName() {
			switch(getType()) {
			case TITLE:return "title";
			case LINK:return "link";
			case IMAGE:return "img";
			case DATA:return "data";
			case VIDEO:return "video";
			}
			return null;
	}
	@JsonIgnore
	public String getDataKey(){if(data == null)return null;return "type";}
	@JsonIgnore
	public int getDataType(){if(data != null)return data.type;return -1;}
	@JsonIgnore
	public int getType() {
		if (title != null)return TITLE;
		if (img != null)return IMAGE;
		if (data != null)return DATA;
		if (video != null)return VIDEO;
		return -1;
	}
	public StringBuilder toStringBuilder(int index) {
		switch(getType()) {
		case TITLE:return title.toStringBuilder(index,TITLE);
		case IMAGE:return img.toStringBuilder(index,IMAGE);
		case DATA:return data.toStringBuilder(index,DATA);
		case VIDEO:return video.toStringBuilder(index,VIDEO);
		}
		return null;
	}
}
