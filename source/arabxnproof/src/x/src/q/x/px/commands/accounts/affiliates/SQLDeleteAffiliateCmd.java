package q.x.px;

import java.sql.PreparedStatement;
import q.x.cx.CxCF;

public class SQLDeleteAffiliateCmd extends PxC{
	public int id;
	public SQLDeleteAffiliateCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				PreparedStatement st;
				if (tokenData.isRootSuperUser()) {
					st= CxCF.getInstance().getConnection().
						prepareStatement("delete from companies where id=?");
					st.setInt(1, id);
					st.executeUpdate();
				} else {
					throw new Exception("Unauthorized");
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
