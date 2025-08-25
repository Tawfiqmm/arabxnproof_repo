package q.x.rtx.qps;

import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Creative;
import q.x.rtx.format.text.json.openrtb.v25.Impression;

public class SelectedCreative {
	Impression impression;
	public String dealId;
	public double price;
	public String impid;
	Campaign campaign;
	Creative creative;
	int weight;
	public Campaign getCampaign(){return campaign;}
	public Creative getCreative(){return creative;}
	public double getPrice(){return price;}
	public String getDealId(){return dealId;}
	public void setCampaign(Campaign campaign){this.campaign = campaign;}
	public void setCreative(Creative creative) { this.creative = creative; }
	public SelectedCreative(Creative creative,  String dealId, double price, String impid) {
		this.creative = creative;
		this.dealId = dealId;
		this.price = price;
		this.impid = impid;
	}
	public void setImpression(Impression imp){impression = imp;}
	public Impression getImpression(){return impression;}
	public int getWeight(){return creative.weight;}
	public void setWeight(int weight){this.weight = weight;}
}
