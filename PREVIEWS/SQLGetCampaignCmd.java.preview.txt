package q.x.px;

import q.x.rtx.conf.Campaign;

public class SQLGetCampaignCmd extends PxC{

	/** The list of deletions/updates */
	public int id;

	/**
	 * Default constructor
	 */
	public SQLGetCampaignCmd() {

	}

	/**
	 * Convert to JSON
	 */
	public String toJson() throws Exception {
		return Px.mapper.writeValueAsString(this);
	}

	/**
	 * Execute the command, marshall the results.
	 */
	@Override
		public void execute() {
			super.execute();
			try {
				campaign = Campaign.getInstance(id, tokenData).toJson();

				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
				err.printStackTrace();
				return;
			}
		}
}
