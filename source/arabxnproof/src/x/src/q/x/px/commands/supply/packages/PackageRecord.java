package q.x.px;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import q.x.cx.Cx;
import q.x.cx.CxCF;
import q.x.rtx.nx.cache.shared.TokenData;

public class PackageRecord {
	public int id;
	public String customer_id;
	public String name;
	public String status;
	public String type;
	public String floor;					
	public PackageRecord() {}
		public PackageRecord(int id, TokenData td)  throws Exception {
		Connection conn =  CxCF.getInstance().getConnection();
		String sql = "select * from packages where id="+id;
		PreparedStatement p = conn.prepareStatement(sql);
		ResultSet rs = p.executeQuery();		
		if (!rs.next()) {
			throw new Exception("No such user record");
		}
		id = rs.getInt("id");
		customer_id = rs.getString("customer_id");
		name = rs.getString("name");
		status = rs.getString("status");
		type = rs.getString("type");
		floor = rs.getString("floor");		
	}	

	public void toSql() throws Exception {
		if (id == 0)
			doNew();
		else
			doUpdate();
	}	
	void doNew() throws Exception {
		Connection conn =  CxCF.getInstance().getConnection();
		String sql = "INSERT INTO packages(customer_id, name, status, type,floor) VALUES (?,?,?,?,?) RETURNING id";
		PreparedStatement p = conn.prepareStatement(sql);
		
p.setString(1,customer_id);
p.setString(2,name);
p.setString(3,status);
p.setString(4,type);
p.setString(5,floor);				
			System.out.println("Insert Execute");						
   ResultSet rs = p.executeQuery();
   while (rs.next()) {
						id = rs.getInt("id");
			System.out.println("Insert ID : "+id);						
   }


	}	
	void doUpdate() throws Exception {
		Connection conn =  CxCF.getInstance().getConnection();
		List<String> values = new ArrayList<>();
		String sql = "UPDATE packages SET ";
		sql = updateIfNotNull(sql,"customer_id",customer_id,values);
		sql = updateIfNotNull(sql,"name",name,values);
		sql = updateIfNotNull(sql,"status",status,values);
		sql = updateIfNotNull(sql,"type",type,values);
		sql = updateIfNotNull(sql,"floor",floor,values);				
		sql += " where id=?";		
		PreparedStatement p = conn.prepareStatement(sql);
		int j = 1;
		for (int i=0;i<values.size();i++) {
			j = insert(j,p,values.get(i));
		}
		insert(j,p,id);		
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
