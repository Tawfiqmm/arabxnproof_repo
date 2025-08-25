package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class DeleteCampaign extends BasicCommand {
	public DeleteCampaign() {
		super();
		cmd = Controller.DEL_CAMPAIGN;
		status = "ok";
		msg = "A campaign is being deleted from the system";
		name = "DeleteCampaign";
	}
	public DeleteCampaign(String to, String id) {
		super(to);
		target = id;
		cmd = Controller.DEL_CAMPAIGN;
		status = "ok";
		msg = "A campaign is being deleted from the system: " + id;
		name = "DeleteCampaign";
	}
}
