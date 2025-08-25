package q.x.rtx.conf;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class MimeTypes {
	static final String TEXT_JS = "text/javascript";
	static Map<String,String> mimes = new HashMap<String, String>();
	static {
		add("gif","image/gif");
		add("png","image/png");
		add("gif","image/gif");
		add("jpg","image/jpg");
		add("jpeg", "image/jpg");
		add("js",TEXT_JS);
		add("css","text/css");
		add("mp4","video/mp4");
		add("ogv","video/ogg");
		add("xml","application/xml");
		add("svg","image/svg+xml");
		add("mkv","video/webm");
	}
	static void add(String a, String b){mimes.put(a,b);}
	public static String substitute(String key){return mimes.get(key);}
	public static String determineType(String str) {
		str = str.toLowerCase();
		Set<Entry<String, String>> entrySet = mimes.entrySet();
		if(str.contains("<script")){return TEXT_JS;}
		for (Entry<String,String> e : entrySet) {
			String test = "." + e.getKey();
			if (str.contains(test))return e.getValue();
		}
		return "text/plain";
	}
}
