package q.x.px;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import q.x.cx.CxCF;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Creative;
import q.x.rtx.nx.state.tools.JdbcTools;
import q.x.cx.Cx;

public class SQLDeletePackageCmd extends PxC{
	ResultSet rs = null;
	public int id;
	public SQLDeletePackageCmd() {}
	@Override
		public void execute() {
			super.execute();
			try {
				PreparedStatement st;
				if (tokenData.isRootSuperUser()) {
					st = CxCF.getInstance().getConnection().
					prepareStatement("delete from packages where id=?");
					st.setInt(1, id);
					st.executeUpdate();
				} else {
					st = CxCF.getInstance().getConnection().
							prepareStatement("delete from packages where id=? and customer_id=?");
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
