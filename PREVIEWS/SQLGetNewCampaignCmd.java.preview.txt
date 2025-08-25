package q.x.px;

import java.sql.ResultSet;
import q.x.rtx.conf.Budget;
import q.x.rtx.conf.Campaign;

public class SQLGetNewCampaignCmd extends PxC{
	
	ResultSet rs = null;
	/** The returned results from the campaign. */
	public String campaign;
	public Campaign data;

	/**
	 * Default constructor
	 */
	public SQLGetNewCampaignCmd() {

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
				data =  new Campaign();
				data.budget = new Budget();
				data.name = campaign;
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
		}
	
}
