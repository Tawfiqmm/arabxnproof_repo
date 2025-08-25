package q.x.px;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import q.x.cx.CxCF;

public class SQLDeleteCampaignCmd extends PxC{
	
	ResultSet rs = null;
	public int id;

	/**
	 * Default constructor
	 */
	public SQLDeleteCampaignCmd() {

	}

	/**
	 * Convert to JSON
	 */
	public String toJson() throws Exception {
		return Px.mapper.writeValueAsString(this);
	}

	/**
	 * Execute the command, masrshall the results.
	 */
	@Override
		public void execute() {
			super.execute();
			try {
				PreparedStatement st;
				if (tokenData.isRootSuperUser()) {
					st = CxCF.getInstance().getConnection().
						prepareStatement("delete from campaigns where id=?");
					st.setInt(1, id);
					st.executeUpdate();
				} else {
					st = CxCF.getInstance().getConnection().
							prepareStatement("delete from campaigns where id=? and customer_id=?");
					st.setInt(1, id);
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
