package q.x.px;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import q.x.cx.CxCF;
import q.x.rtx.conf.Campaign;

public class SQLDeleteCreativeCmd extends PxC{
	ResultSet rs = null;
	public int id;
	public String key;
	public SQLDeleteCreativeCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				String sql = null;
				switch(key) {
				case "banner":
					sql = "delete from banners where id=?";
					break;
				case "video":
					sql = "delete  from banner_videos where id=?";
					break;
				case "audio":
					sql = "delete from banner_audios where id=?";
					break;
				case "native":
					sql = "delete from banner_natives where id=?";
					break;
				default:
					throw new Exception("Can't delete unknown type: " + key);
				}
				PreparedStatement st = CxCF.getInstance().getConnection().
						prepareStatement(sql);
				st.setInt(1, id);
				st.executeUpdate();
				st.close();
				 
				Campaign.removeCreativeFromCampaigns(id, key, tokenData);
				return;
			} catch (Exception err) { 
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
	
}
