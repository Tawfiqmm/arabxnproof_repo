package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class ShutdownNotice extends BasicCommand {
	public ShutdownNotice() {
		this.cmd = Controller.SHUTDOWNNOTICE;
		msg = "Shutdown notice from this bidder";
		name = "ShutDownNotice";
	}
	public ShutdownNotice(String who) {
		this();
		from = who;
	}
}
