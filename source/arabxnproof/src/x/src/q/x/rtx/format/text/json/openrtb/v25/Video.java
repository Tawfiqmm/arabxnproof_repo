package q.x.rtx.format.text.json.openrtb.v25;

import java.util.ArrayList;
import java.util.List;

public class Video {
	public int required = 0;
	public int minduration = -1;
	public int maxduration = -1;
	public int linearity = -1;
	public List<Integer> protocol = new ArrayList<Integer>();
	public List<String> mimeTypes = new ArrayList<String>();
	public Video(){}
}
