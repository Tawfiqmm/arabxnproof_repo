package q.x.px;

import java.sql.ResultSet;
import com.fasterxml.jackson.databind.node.ObjectNode;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Creative;

/**
 * Returns an empty campaign object.
 * @author Ben M. Faul
 *
 */
public class SQLAddNewCreativeCmd extends PxC{
	
	ResultSet rs = null;
	public int id;

	/**
	 * Default constructor
	 */
	public SQLAddNewCreativeCmd() {

	}

	/**
	 * Convert to JSON
	 */
	public String toJson() throws Exception {
		return Px.mapper.writeValueAsString(this);
	}

	/**
	 * Execute the command, marshal the results.
	 */
	@Override
		public void execute() {
			super.execute();
			try {
				System.out.println("NEW Creative: " + creative);
				ObjectNode node = mapper.readValue(creative,ObjectNode.class);
				node.put("customer_id", tokenData.customer);
				Creative c = new Creative(node);
				c.compile();
				id = c.saveToDatabase();
				if (c.id != 0 && c.campaign_id != 0) {
					Campaign.touchCampaignWithCreative(c.campaign_id);
				}
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
	
}
