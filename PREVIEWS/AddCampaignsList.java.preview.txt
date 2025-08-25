package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class AddCampaignsList extends BasicCommand {
	public AddCampaignsList() {
		super();
		cmd = Controller.ADD_CAMPAIGNS_LIST;
		msg = "New campaigns are being added to the system";
	}
	public AddCampaignsList(String to,  String id) {
		super(to);
		cmd = Controller.ADD_CAMPAIGN;
		status = "ok";
		target = id;
		msg = "New campaigns are being added to the system: " + target;
	}
}
