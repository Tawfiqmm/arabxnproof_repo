package q.x.px;

import q.x.cx.Cx;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Creative;

public class SetBudgetCmd extends PxC{
	public double hourly;
	public double daily;
	public double total;
	public String deal;
	public SetBudgetCmd(){}
	public String toJson() throws Exception {
		return mapper.writeValueAsString(this);
	}
	@Override
	public void execute() {
		super.execute();
		try {
			Campaign c = Cx.getInstance().gkc(campaign);
			if (c == null) {
				error = true;
				message = "No campaign defined: " + campaign;
				return;
			}
			if (tokenData.isAuthorized(c.customer_id) == false) {
				message = "No campaign defined: " + campaign;
				return;
			}
			if (creative == null) {
				c.budget.setTotalBudget(total);
				c.budget.setDailyBudget(daily);
				c.budget.setHourlyBudget(hourly);
				Cx.getInstance().update(c, true);
				return;
			}
			Creative cc = c.getCreative(this.creative);
			if (cc == null) {
				error = true;
				message = "No creative defined: " + creative + " in " + campaign;
				return;
			}
			cc.setTotalBudget(total);
			cc.setDailyBudget(daily);
			cc.setHourlyBudget(hourly);
			Cx.getInstance().update(c, true);
		} catch (Exception error) {
			message = error.getMessage();
			this.error = true;
		}
	}
}
