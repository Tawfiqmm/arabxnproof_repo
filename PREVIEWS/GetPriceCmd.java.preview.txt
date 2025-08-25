package q.x.px;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import q.x.cx.Cx;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Creative;
import q.x.rtx.conf.Deal;

public class GetPriceCmd extends PxC{

	public double price;
	public List<Map<String, Double>> deals;
	public GetPriceCmd(){}
	public String toJson() throws Exception {
		return mapper.writeValueAsString(this);
	}
	@Override
	public void execute() {
		super.execute();
		try {
			price = 0;

			Campaign c = Cx.getInstance().gkc(campaign);
			if (c == null) {
				error = true;
				message = "No campaign defined: " + campaign;
				return;
			}
			
			if (tokenData.isAuthorized(c.customer_id) == false) {
				error = true;
				message = "No such campaign";
				return;
			}

			Creative cr = c.getCreativeById(this.creative);
			if (cr == null) {
				error = true;
				message = "No creative defined: " + creative + " in " + campaign;
				return;
			}

			price = cr.price;
			if (cr.deals != null) {
				deals = new ArrayList();
				for (Deal d : cr.deals) {
					Map<String, Double> m = new HashMap();
					m.put(d.id, d.price);
					deals.add(m);
				}
			}
		} catch (Exception e) {
			error = true;
			message = e.getMessage();
			return;
		}
	}
}
