package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class DeleteSSP extends BasicCommand {
	public DeleteSSP() {
		super();
		cmd = Controller.DELETE_METASSP;
		status = "ok";
		msg = "An SSP is being deleted from the system";
		name = "DeleteSSP";
	}
	public DeleteSSP(String to, String id) {
		super(to);
		this.id = id;
		cmd = Controller.DELETE_METASSP;
		status = "ok";
		msg = "An SSP is being deleted from the system";
		name = "DeleteSSP";
	}
}
