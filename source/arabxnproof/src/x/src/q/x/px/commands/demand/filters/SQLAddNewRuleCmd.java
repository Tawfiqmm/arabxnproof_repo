package q.x.px;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import com.fasterxml.jackson.databind.node.ObjectNode;
import q.x.cx.CxCF;
import q.x.rtx.conf.Node;

public class SQLAddNewRuleCmd extends PxC{
	ResultSet rs = null;
	public String rule;
	public int id;
	public SQLAddNewRuleCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				System.out.println("NEW RULE: " + rule);
				ObjectNode x = mapper.readValue(rule,ObjectNode.class);
				x.put("customer_id", tokenData.customer);
				Node n = new Node(x);
				PreparedStatement st = Node.toSql(n, CxCF.getInstance().getConnection());
				st.execute();
				if (n.id == 0) {
					ResultSet updated = st.getResultSet();
					if (updated.next()) {
						id = updated.getInt("id");
					}
				}
				st.close();				
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
}
