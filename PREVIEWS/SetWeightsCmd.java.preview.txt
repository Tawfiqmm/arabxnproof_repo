package q.x.px;

import q.x.cx.Cx;
import q.x.rtx.filter.blocks.ProportionalEntry;
import q.x.rtx.conf.Campaign;

public class SetWeightsCmd extends PxC{
	public String weights;
	public ProportionalEntry pe;
	public SetWeightsCmd(){}
	public String toJson() throws Exception {
		return mapper.writeValueAsString(this);
	}
	public void execute() {
		super.execute();
		Campaign c = null;
		try {
			c = Cx.getInstance().gkc(campaign);
			if (c == null || tokenData.isAuthorized(c.customer_id)) {
				error = true;
				message = "No campaign defined: " + campaign;
				return;
			}
		} catch (Exception e) {
			error = true;
			message = e.getMessage();
			return;
		}
		c.weights = pe;
		try {
			Cx.getInstance().update(c, true);
		} catch (Exception e) {
			error = true;
			message = e.getMessage();
		}
	}
}
