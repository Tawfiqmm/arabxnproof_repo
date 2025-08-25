package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class ListMembers extends BasicCommand {
	public ListMembers() {
		super();
		cmd = Controller.LIST_MEMBERS;
		msg = "List member bidders.";
	}
	public ListMembers(String to) {
		super(to);
		cmd = Controller.LIST_MEMBERS;
		status = "ok";
	}
}
