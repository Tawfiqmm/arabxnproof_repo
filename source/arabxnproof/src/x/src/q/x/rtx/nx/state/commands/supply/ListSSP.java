package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class ListSSP extends BasicCommand {
	public ListSSP() {
		super();
		cmd = Controller.LIST_SSP;
		status = "ok";
		msg = "Listing SSPs";
		name = "ListSSP";
	}
	public ListSSP(String to) {
		super(to);
		target = id;
		cmd = Controller.LIST_SSP;
		status = "ok";
		msg = "SSPs are being listed";
		name = "ListSSP";
	}
}
