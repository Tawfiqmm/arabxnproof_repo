package q.x.px;

import java.sql.ResultSet;
import q.x.rtx.conf.Targeting;

public class SQLGetNewTargetCmd extends PxC{
	ResultSet rs = null;
	public String name;
	public Targeting data;
	public SQLGetNewTargetCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				data =  new Targeting();
				data.name = name;
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
		}
}
