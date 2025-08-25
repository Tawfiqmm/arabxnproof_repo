package q.x.px;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import q.x.cx.CxCF;

public class SQLListCampaigns extends PxC{
	public List<Map> campaigns;
	public SQLListCampaigns(){}
	@Override
		public void execute() {
			super.execute();
			try {
				String select;
				String cid = null;
				if (tokenData.isRootSuperUser())
					select = "select * from campaigns";
				else
					select = "select * from campaigns where customer_id='"+tokenData.customer+"'";
				var conn = CxCF.getInstance().getConnection();
				var prep = conn.prepareStatement(select);
				ResultSet rs = prep.executeQuery();
				campaigns = new ArrayList<>();
				while(rs.next()) {
					int id = rs.getInt("id");
					String name = rs.getString("name");
					String status = rs.getString("status");
					int tid = rs.getInt("target_id");
					if (tokenData.isRootSuperUser())
						cid = rs.getString("customer_id");
					if (status == null)
						status = "offline";
					Map m= new HashMap();
					m.put("id", id);
					m.put("target_id",tid);
					m.put("name", name);
					m.put("status", status);
					if (cid != null)
						m.put("customer_id", cid);
					campaigns.add(m);
				}
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
			message = "Timed out";
		}
}
