package q.x.px;

import q.x.rtx.conf.Node;

public class SQLGetRuleCmd extends PxC{
	public int id;
	public Node rule;
	public SQLGetRuleCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				rule = Node.getInstance(id);
				if (tokenData.isAuthorized(rule.customer_id) == false) {
					error = true;
					rule = null;
					message = "No such rule";
				}
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
}
