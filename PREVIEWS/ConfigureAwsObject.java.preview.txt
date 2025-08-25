package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class ConfigureAwsObject extends BasicCommand {
	public ConfigureAwsObject() {
		super();
		cmd = Controller.CONFIGURE_AWS_OBJECT;
		msg = "An AWS object is being configured in the system";
	}
	public ConfigureAwsObject(String to, String name, String target) {
		super(to);
		cmd = Controller.CONFIGURE_AWS_OBJECT;
		status = "ok";
		this.target = target;
		msg = "An AWS OBJECT is befing configured: " + name +"/" + target;
	}
}
