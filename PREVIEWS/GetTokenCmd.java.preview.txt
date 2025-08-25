package q.x.px;

import java.sql.ResultSet;
import java.util.UUID;
import q.x.cx.CxCF;
import q.x.rtx.nx.cache.shared.BidCachePool;
import q.x.rtx.nx.cache.shared.TokenData;

public class GetTokenCmd extends PxC{
	public String customer;
	public String username;
	public String password;
	public String token;
	public boolean superUser;
	public GetTokenCmd() {}
	public String toJson() throws Exception {
		return Px.mapper.writeValueAsString(this);
	}
	@Override
		public void execute() {
			super.execute();
			try {
				String sql = "select * from users where customer_id='"+customer+"' AND username='"+username+"' AND password='"+password+"'";
				ResultSet rs = CxCF.getInstance().getStatement().executeQuery(sql);
				if (rs.next()) {
					token = UUID.randomUUID().toString();
					TokenData t = new TokenData(customer,username, rs.getString("sub_id"));
					if (t.role.toLowerCase().equals("superuser"))
						superUser = true;
					else
						superUser = false;
					BidCachePool.getInstance().setToken(token, t);
					customer = null;
					username = null;
					password = null;
				} else {
					customer = null;
					username = null;
					password = null;
					error = true;
					message = "No token";
				}
				rs.close();
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
		}
}
