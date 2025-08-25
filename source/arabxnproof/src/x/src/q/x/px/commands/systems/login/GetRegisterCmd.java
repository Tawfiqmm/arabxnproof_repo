package q.x.px;

import java.sql.ResultSet;
import java.util.UUID;
import q.x.cx.CxCF;
import q.x.rtx.nx.cache.shared.BidCachePool;
import q.x.rtx.nx.cache.shared.TokenData;
import org.simplejavamail.api.email.Email;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailerBuilder;

public class GetRegisterCmd extends PxC{
	public String customer;
	public String username;
	public String password;
	public String token;
	public boolean superUser;
	public String affiliate;
		
	public GetRegisterCmd() {}
	public String toJson() throws Exception {
		return Px.mapper.writeValueAsString(this);
	}
	@Override
		public void execute() {
			super.execute();
			try {

String sqlcompanyadd = "INSERT INTO companies(customer_id, email, telephone, firstname, lastname, address, citystate, country, postalcode, description, budget, customer_name) VALUES ('"+customer+"','','','','','','','','','', 0, '');";
				System.out.println(sqlcompanyadd);
				boolean rs1 = CxCF.getInstance().getStatement().execute(sqlcompanyadd);

String sqluseradd = "INSERT INTO users(customer_id, sub_id, username, password, company, email, telephone, firstname, lastname, address, citystate, country, postalcode, about, picture, title, description) VALUES ('"+customer+"','superuser','"+username+"','"+password+"','','','','','','','','','','','','','')";
				System.out.println(sqluseradd);
				boolean rs2 = CxCF.getInstance().getStatement().execute(sqluseradd);
				//welcome email

		
								String sql = "select * from users where customer_id='"+customer+"' AND username='"+username+"' AND password='"+password+"'";
//				System.out.println(sql);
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
