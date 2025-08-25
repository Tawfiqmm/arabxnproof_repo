package q.x.px;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.fasterxml.jackson.databind.node.ObjectNode;
import q.x.cx.CxCF;
import q.x.rtx.conf.Targeting;

public class SQLAddNewTargetCmd extends PxC{
	ResultSet rs = null;
	public String target;
	public int id;
	public SQLAddNewTargetCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				ObjectNode x = mapper.readValue(target,ObjectNode.class);
				x.put("customer_id",tokenData.customer);
				Targeting n = new Targeting(x);
				PreparedStatement st = Targeting.toSql(n, CxCF.getInstance().getConnection());
				st.execute();
				if (n.id == 0) {
					ResultSet updated = st.getResultSet();
					if (updated.next()) {
						id = updated.getInt("id");
					}
				}
				st.close();
				n.updateAttachedCampaigns();
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
}
