package q.x.px;

import q.x.cx.Cx;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Creative;
import q.x.rtx.conf.Deal;

public class SetPriceCmd extends PxC{
	public double price;
	public Deal deal;
	public SetPriceCmd(){}
	public String toJson() throws Exception {
		return mapper.writeValueAsString(this);
	}
	@Override
	public void execute() {
		super.execute();
		Campaign c = null;
		try {
			c = Cx.getInstance().gkc(campaign);
			if (c == null || !tokenData.isAuthorized(c.customer_id)) {
				error = true;
				message = "No campaign defined: " + campaign;
				return;
			}
		} catch (Exception e) {
			error = true;
			message = e.getMessage();
			return;
		}
		Creative cr = c.getCreativeById(this.creative);
		if (cr == null) {
			error = true;
			message = "No creative defined: " + creative + " in " + campaign;
			return;
		}
		cr.price = price;
		if (deal != null) {
			for (int i = 0; i < cr.deals.size(); i++) {
				var d = cr.deals.get(i);
				if (d.id.equals(deal.id)) {
					d.price = deal.price;
				}
			}
		}
		try {
			Cx.getInstance().update(c, true);
		} catch (Exception e) {
			error = true;
			message = e.getMessage();
		}
	}
}
