package q.x.px;

import java.util.ArrayList;
import java.util.List;
import q.x.cx.Cx;

public class ListCampaignsCmd extends PxC{
	public List<String> campaigns;
	public ListCampaignsCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				campaigns = new ArrayList<String>(); 
				var list = Cx.getInstance().shadow.entrySet(customer);
				list.stream().forEach(e->{
					if (tokenData.isAuthorized(e.getValue().customer_id))
						campaigns.add(e.getValue().name);
				});
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
			error = true;
			if (message == null)
				message = "Timed out";
		}
}
