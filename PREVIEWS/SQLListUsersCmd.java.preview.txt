package q.x.px;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import q.x.cx.CxCF;

public class SQLListUsersCmd extends PxC{
	public List<Map> users;
	public SQLListUsersCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				String select;
				if (tokenData.isRootSuperUser()) 
					select = "select * from users order by customer_id, username asc";
				else
					select = "select * from users where customer_id='"+tokenData.customer+"' order by username asc";
				var conn = CxCF.getInstance().getConnection();
				var prep = conn.prepareStatement(select);
				ResultSet rs = prep.executeQuery();
				users = convertToJson(rs); 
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
			String username = rs.getString("username");
			String customer = rs.getString("customer_id");
			String role = rs.getString("sub_id");
			String password = rs.getString("password");
			Map m = new HashMap<>();
			m.put("id", id);
			m.put("customer_id", customer);
			m.put("username", username);
			m.put("sub_id", role);
			m.put("password", password);
			list.add(m);
		}
		return list;
	}
}
