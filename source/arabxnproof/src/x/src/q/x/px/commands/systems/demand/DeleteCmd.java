package q.x.px;

import java.util.List;
import q.x.cx.Cx;

public class DeleteCmd extends PxC{
	public List<String> updated;
	public DeleteCmd(){}
	public String toJson() throws Exception {
		return Px.mapper.writeValueAsString(this);
	}
	@Override
		public void execute() {
			super.execute();
			try {
				updated = Cx.getInstance().deleteCampaign(campaign, tokenData);
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
			message = "Timed out";
		}
}
