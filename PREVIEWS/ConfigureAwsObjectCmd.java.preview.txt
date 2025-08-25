package q.x.px;

import java.util.Random;
import q.x.rtx.conf.RTxCF;
import q.x.rtx.commands.ConfigureAwsObject;

public class ConfigureAwsObjectCmd extends PxC{
	public String updated;
	public ConfigureAwsObjectCmd(){}
	@Override
	public void execute() {
			super.execute();	
			try {
				logger.debug("EXECUTING THE CONFIGURATION COMMAND: " + command);
				ConfigureAwsObject sp = new ConfigureAwsObject("","",command);
				sp.from = "x-" + new Random().nextLong();
				var errored = RTxCF.configureObject(map);
			     if (errored != null) {
			    	 error = true;
			         message = "AWS Object load failed: " + errored;
			         return;
			     }
			     updated = "AWS Object " + command + " loaded ok";
			} catch (Exception err){error = true;message = err.toString();}
	}
}
