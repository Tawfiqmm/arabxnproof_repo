package q.x.px;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import q.x.cx.CxCF;

public class SQLListTargetsCmd extends PxC{
	public List<Map> targets;
	public SQLListTargetsCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				String select;
				if (tokenData.isRootSuperUser()) 
					select = "select * from targets";
				else
					select = "select * from targets where customer_id='"+tokenData.customer+"'";
				var conn = CxCF.getInstance().getConnection();
				var prep = conn.prepareStatement(select);
				ResultSet rs = prep.executeQuery();
				targets = convertToJson(rs); 
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
			message = "Timed out";
		}
	List<Map> convertToJson(ResultSet rs) throws Exception {
		List<Map> list = new ArrayList<>();
		while(rs.next()) {
			int id = rs.getInt("id");
			String name = rs.getString("name");
			String cid = rs.getString("customer_id");
			Map m = new HashMap<>();
			m.put("id", id);
			m.put("name", name);
			m.put("customer_id", cid);
			if (tokenData.isRootSuperUser())
				m.put("customer_id", rs.getString("customer_id"));
			list.add(m);
		}
		return list;
	}
}
