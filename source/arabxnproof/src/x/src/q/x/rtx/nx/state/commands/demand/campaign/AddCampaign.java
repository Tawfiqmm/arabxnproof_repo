package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class AddCampaign extends BasicCommand {
	public AddCampaign() {
		super();
		cmd = Controller.ADD_CAMPAIGN;
		msg = "A new campaign is being added to the system";
	}
	public AddCampaign(String to, String id) {
		super(to);
		cmd = Controller.ADD_CAMPAIGN;
		status = "ok";
		target = id;
		msg = "A new campaign is being added to the system: "  + target;
	}
}
