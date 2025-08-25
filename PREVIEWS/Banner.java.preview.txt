package q.x.rtx.format.text.json.openrtb.v25;

import java.util.List;
import q.x.rtx.conf.Creative;
import q.x.rtx.probe.Probe;

public class Banner {
	public List<Format> format;
	public Integer w;
	public Integer h;
	public List<Integer> btype;
	public List<Integer> battr;
	public Integer pos;
	public List<String> mimes;
	public Integer topframe;
	public List<Integer> api;
	public String id;
	public Banner(){}
public boolean matched(Creative c, BidRequest br, String adId,  StringBuilder errorString, Probe probe) throws Exception {return false;}
}
