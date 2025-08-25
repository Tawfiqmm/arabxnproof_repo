package q.x.px;

import java.sql.ResultSet;
import q.x.rtx.conf.Node;

public class SQLGetNewRuleCmd extends PxC{
	ResultSet rs = null;
	public String name;
	public Node data;
	public SQLGetNewRuleCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				data =  new Node();
				data.name = name;
				data.op = "EQUALS";
				data.operand = "";
				data.operand_ordinal = "";
				data.operand_type =  "";
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
		}
}
