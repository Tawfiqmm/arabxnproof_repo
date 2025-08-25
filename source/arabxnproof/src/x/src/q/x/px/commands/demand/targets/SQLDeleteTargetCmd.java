package q.x.px;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import q.x.cx.CxCF;
import q.x.rtx.conf.Campaign;

public class SQLDeleteTargetCmd extends PxC{
	ResultSet rs = null;
	public int id;
	public SQLDeleteTargetCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				PreparedStatement st;
				if (tokenData.isRootSuperUser()) {
					st= CxCF.getInstance().getConnection().
						prepareStatement("delete from targets where id=?");
					st.setInt(1, id);
					st.executeUpdate();
				} else {
					st = CxCF.getInstance().getConnection().
							prepareStatement("delete from targets where id=?");
					st.setInt(1, id);
					st.setString(2,  tokenData.customer);
					st.executeUpdate();
				}
				st.close();
				Campaign.removeTargetFromCampaigns(id, tokenData);
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
}
