package q.x.px;

import java.util.ArrayList;
import java.util.List;

public class RefreshList {
	public String bidder;
	public boolean stopped;
	public String message;
	public List<String> campaigns;
	public RefreshList(){}
	public RefreshList(String bidder) {
		this.bidder = bidder;
	}
	public void addCampaign(String campaign) {
		if (campaigns == null)
			campaigns = new ArrayList<String>();
		campaigns.add(campaign);
	}
}
