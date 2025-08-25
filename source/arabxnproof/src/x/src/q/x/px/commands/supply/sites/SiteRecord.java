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

public class SiteRecord {
	public int id;
	public String customer_id;
	public String name;
	public String status;
	public String type;
	public String contax;					
	public SiteRecord() {}
		public SiteRecord(int id, TokenData td)  throws Exception {
		Connection conn =  CxCF.getInstance().getConnection();
		String sql = "select * from sites where id="+id;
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
		contax = rs.getString("contax");		
	}	

	public void toSql() throws Exception {
		if (id == 0)
			doNew();
		else
			doUpdate();
	}	
	void doNew() throws Exception {
		Connection conn =  CxCF.getInstance().getConnection();
		String sql = "INSERT INTO sites(customer_id, name, status, type, contax) VALUES (?,?,?,?,?) RETURNING id;";
		PreparedStatement p = conn.prepareStatement(sql);
		int k = 1;
		k = insert(k,p,customer_id);
		k = insert(k,p,name);
		k = insert(k,p,status);
		k = insert(k,p,type);
		k = insert(k,p,contax);										
		id = p.executeUpdate();
	}	
	void doUpdate() throws Exception {
		Connection conn =  CxCF.getInstance().getConnection();
		List<String> values = new ArrayList<>();
		String sql = "UPDATE sites SET ";
		sql = updateIfNotNull(sql,"customer_id",customer_id,values);
		sql = updateIfNotNull(sql,"name",name,values);
		sql = updateIfNotNull(sql,"status",status,values);
		sql = updateIfNotNull(sql,"type",type,values);
		sql = updateIfNotNull(sql,"contax",contax,values);				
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
