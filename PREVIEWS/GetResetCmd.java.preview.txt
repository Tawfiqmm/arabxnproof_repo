package q.x.px;

import java.sql.ResultSet;
import java.util.UUID;
import q.x.cx.CxCF;
import q.x.rtx.nx.cache.shared.BidCachePool;
import q.x.rtx.nx.cache.shared.TokenData;
import org.simplejavamail.api.email.Email;
import org.simplejavamail.email.EmailBuilder;
import org.simplejavamail.mailer.MailerBuilder;

public class GetResetCmd extends PxC{
	public String customer;
	public String username;
	public String password;
	public String token;
	public boolean superUser;
	public String affiliate;
		
	public GetResetCmd() {}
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

					superUser = true;
					customer = null;
					username = null;
					password = null;
				
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
		}
}
