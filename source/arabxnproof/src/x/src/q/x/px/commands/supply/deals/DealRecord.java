package q.x.px;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.sql.Timestamp;  
import java.time.Instant; 
import java.util.ArrayList;
import java.util.List;
import org.joda.time.DateTime;
import q.x.cx.Cx;
import q.x.cx.CxCF;
import q.x.rtx.nx.cache.shared.TokenData;


public class DealRecord {
	public int id;
	public String customer_id;
	public String package_id;	
	public String name;
	public String status;
	public String type;
	public String floor;
	public Long startdeal;
	public Long enddeal;							
	public DealRecord() {}
		public DealRecord(int id, TokenData td)  throws Exception {
		Connection conn =  CxCF.getInstance().getConnection();
		String sql = "select * from deals where id="+id;
		PreparedStatement p = conn.prepareStatement(sql);
		ResultSet rs = p.executeQuery();		
		if (!rs.next()) {
			throw new Exception("No such user record");
		}
		id = rs.getInt("id");
		customer_id = rs.getString("customer_id");
		package_id = rs.getString("package_id");		
		name = rs.getString("name");
		status = rs.getString("status");
		type = rs.getString("type");
		floor = rs.getString("floor");	
		startdeal = rs.getTimestamp("startdeal").getTime();	
		enddeal = rs.getTimestamp("enddeal").getTime();						
	}
	
	
	public void toSql() throws Exception {
		if (id == 0)
			doNew();
		else
			doUpdate();
	}	
	void doNew() throws Exception {
		Connection conn =  CxCF.getInstance().getConnection();
		String sql = "INSERT INTO deals(customer_id, package_id, name, status, type, floor, startdeal, enddeal) VALUES (?,?,?,?,?,?,?,?);";
		PreparedStatement p = conn.prepareStatement(sql);
                p.setTimestamp(7, new Timestamp(startdeal));
                p.setTimestamp(8, new Timestamp(enddeal));                		
		int k = 1;
		k = insert(k,p,customer_id);
		k = insert(k,p,package_id);		
		k = insert(k,p,name);
		k = insert(k,p,status);
		k = insert(k,p,type);
		k = insert(k,p,floor);
		id = p.executeUpdate();
	}	
	void doUpdate() throws Exception {
		Connection conn =  CxCF.getInstance().getConnection();
		String sql = "update  deals set customer_id=?,"
				+"package_id=?,"
				+"name=?,"
				+"status=?,"										
				+"type=?,"
				+"floor=?,"
				+"startdeal=?,"		
				+"enddeal=?"																		
				+" where id="+id;
		PreparedStatement p = conn.prepareStatement(sql);
                p.setString(1, customer_id); 		                		
                p.setString(2, package_id);
                p.setString(3, name);                
                p.setString(4, status); 
                p.setString(5, type);
                p.setString(6, floor);                                                  		                				
                p.setTimestamp(7, new Timestamp(startdeal));
                p.setTimestamp(8, new Timestamp(enddeal)); 
		p.execute();		
	}	
	String updateIfNotNull(String sql, String key, String value, List<String> values) {
		if (value == null)
			return sql;
		if (values.size() > 0)
			sql += ", ";
		values.add(value);
		return sql + key + "=?";
	}	
	int insert(int k,PreparedStatement p, String value) throws Exception {
		if (value == null)
			p.setNull(k, Types.VARCHAR);
		else
			p.setString(k,  value);
		return ++k;
	}	
	int insert(int k,PreparedStatement p, int value) throws Exception {
		p.setInt(k,  value);
		return ++k;
	}
}
