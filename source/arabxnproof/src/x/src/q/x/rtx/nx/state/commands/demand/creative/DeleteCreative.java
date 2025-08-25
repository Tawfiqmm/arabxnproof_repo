package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class DeleteCreative extends BasicCommand {
	public DeleteCreative() {
		super();
		cmd = Controller.DELETE_CREATIVE;
		msg = "Delete Creative issued";
	}
	public DeleteCreative(String to, String owner, String campaign, String creative) {
		super(to);
		this.name = campaign;
		this.target = creative;
		cmd = Controller.DELETE_CREATIVE;
		msg = "Delete Creative Issued";
	}
}
