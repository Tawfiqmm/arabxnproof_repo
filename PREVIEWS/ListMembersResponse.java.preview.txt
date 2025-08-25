package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class ListMembersResponse extends ListCampaigns {
	public ListMembersResponse() {
		super();
		cmd = Controller.LIST_MEMBERS_RESPONSE;
		msg = "Member bidders are listed";
	}
	public ListMembersResponse(String to, String name, String id) {
		super(to);
		cmd = Controller.LIST_CAMPAIGNS_RESPONSE;
		status = "ok";
		target = id;
		msg = "The following members are running: " + target;
	}
}
