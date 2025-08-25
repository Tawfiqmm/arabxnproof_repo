package q.x.px;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import q.x.cx.CxCF;

public class SQLDeleteUserCmd extends PxC{
	ResultSet rs = null;
	public String username;
	public int id;
	public SQLDeleteUserCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				PreparedStatement st;
				if (tokenData.isRootSuperUser()) {
					st= CxCF.getInstance().getConnection().
						prepareStatement("delete from users where id=?");
					st.setInt(1, id);
					st.executeUpdate();
				} else {
					st = CxCF.getInstance().getConnection().
							prepareStatement("delete from users where id=? and customer_id=?");
					st.setInt(1,id);
					st.setString(2, tokenData.customer);
					st.executeUpdate();
				}
				st.close();
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
	
}
