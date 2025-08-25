package q.x.px;

import q.x.rtx.conf.Targeting;

public class SQLGetTargetCmd extends PxC{
	public int id;
	public Targeting target;
	public SQLGetTargetCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				target =  Targeting.getInstance(id, tokenData);
				if (target == null) {
					error = true;
					message = "No such target";
				}
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
}
