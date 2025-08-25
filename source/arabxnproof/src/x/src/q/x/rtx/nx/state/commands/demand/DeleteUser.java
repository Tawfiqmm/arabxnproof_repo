package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class DeleteUser extends BasicCommand {
	public DeleteUser() {
		super();
		cmd = Controller.DELETE_USER;
		msg = "A new campaign is being added to the system";
	}
	public DeleteUser(String to, String name, String id) {
		super(to);
		cmd = Controller.DELETE_USER;
		status = "ok";
		target = id;
		msg = "A user (and all their camoaigns) is being deleted from the system: " + name +"/" + target;
	}
}
