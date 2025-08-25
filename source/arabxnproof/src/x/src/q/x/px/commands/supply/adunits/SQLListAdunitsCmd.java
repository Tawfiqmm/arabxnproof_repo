package q.x.px;


import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import q.x.cx.Cx;
import q.x.cx.CxCF;

public class SQLListAdunitsCmd extends PxC{
	public List<Map> adunits;
	public SQLListAdunitsCmd() {}
	@Override
		public void execute() {
			super.execute();
			try {
				String select;
				if (tokenData.isRootSuperUser()) 
					select = "select * from adunits";
				else
					select = "select * from adunits where customer_id='"+tokenData.customer+"'";
				var conn = CxCF.getInstance().getConnection();
				var stmt = conn.createStatement();
				var prep = conn.prepareStatement(select);
				ResultSet rs = prep.executeQuery();
				adunits = convertToJson(rs); 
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
			String customer_id = rs.getString("customer_id");
			String site_id = rs.getString("site_id");									
			String status = rs.getString("status");
			String type = rs.getString("type");
			String floor = rs.getString("floor");
			String width = rs.getString("width");														
			String height = rs.getString("height");							
			Map m= new HashMap();
			m.put("id", id);
			m.put("customer_id",customer_id);
			m.put("site_id",site_id);			
			m.put("name", name);
                        m.put("status", status);		
                        m.put("type", type);
                        m.put("floor", floor);		                        		
                        m.put("width", width);		                        		
                        m.put("height", height);		                        		                        
			if (tokenData.isRootSuperUser()) {
				m.put("customer_id",rs.getString("customer_id"));
			}
			list.add(m);
		}
		return list;
	}
}
