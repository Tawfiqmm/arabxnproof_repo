package q.x.px;

import q.x.rtx.qps.RTx;
import q.x.rtx.conf.Campaign;
import q.x.rtx.nx.cache.shared.CampaignCache;

public class GetCampaignCmd extends PxC{
	public Campaign node;
	public GetCampaignCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				var clist = CampaignCache.getClientInstance(RTx.getSharedInstance()).getCampaigns();
				for (Campaign c : clist) {
					if (c.name.equals(campaign)) {
						node = c;
						if (tokenData.isAuthorized(c.customer_id) == false) {
							error = true;
							message = "No such campaign";
							return;
						}
						return;
					}
				}
				error = true;
				message = "No such campaign";
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
		}
}
