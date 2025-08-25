package q.x.px;

import java.util.ArrayList;
import java.util.List;
import q.x.cx.Cx;
import q.x.rtx.conf.Campaign;

public class GetReasonCmd extends PxC{
	public String reason;
	public List<String> reasons;
	public GetReasonCmd(){}
	public String toJson() throws Exception {
		return Px.mapper.writeValueAsString(this);
	}
	@Override
	public void execute() {
			super.execute();
			reasons = new ArrayList<>();
			try {
				if (campaign == null) {
					reasons = new ArrayList();
					Cx.getInstance().shadow.entrySet().forEach(e->{
						var camp = e.getValue();
						try {
							if (tokenData.isAuthorized(camp.customer_id)) 
								reasons.add(camp.name + ": " + camp.report());
						} catch (Exception e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}
					});
					
					Cx.getInstance().dCs.entrySet().forEach(e->{
						var camp = e.getValue();
						try {
							reasons.add(camp.name + ": " + camp.report());
						} catch (Exception e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}
					});
													
					return;
				}
				
				reason = "Unknown campaign";
				var id = Integer.parseInt(campaign);
				Cx.getInstance().shadow.entrySet().forEach(e->{
					if (e.getKey().equals("campaign")) {
						var camp = e.getValue();
						try {
							reason = camp.report();
							return;
						} catch (Exception e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}
						return;
					}
				});
				
				Cx.getInstance().dCs.entrySet().forEach(e->{
					var camp = e.getValue();
					if (camp.id == id)
					try {
						reasons.add(camp.name + ": " + camp.report());
						return;
					} catch (Exception e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				});
				
				Campaign c = Campaign.getInstance(id,tokenData);
				reasons.add(c.report());
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
		}
}
