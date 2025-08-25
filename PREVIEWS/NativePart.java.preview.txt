package q.x.rtx.format.text.json.openrtb.v25;

import java.util.ArrayList;
import java.util.List;
import com.hazelcast.internal.json.JsonObject;
import q.x.rtx.format.text.json.openrtb.v25.ads.nativeads.creative.Data;
import q.x.rtx.format.text.json.openrtb.v25.ads.nativeads.creative.Img;
import q.x.rtx.format.text.json.openrtb.v25.ads.nativeads.creative.NativeVideo;
import q.x.rtx.format.text.json.openrtb.v25.ads.nativeads.creative.Title;

public class NativePart {
	public int layout = -1;
	public Title title;
	public Img img;
	public NativeVideo video;
	public List<Data>data = new ArrayList<Data>();
	public NativePart(){}
	public NativePart(JsonObject node){}
}
