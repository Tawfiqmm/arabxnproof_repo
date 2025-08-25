package q.x.px;

import q.x.rtx.conf.Creative;

public class SQLGetCreativeCmd extends PxC{
	public int id;
	public String key;
	public Creative data;
	public SQLGetCreativeCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				data = Creative.getInstance(id,key,tokenData.customer);
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
}
