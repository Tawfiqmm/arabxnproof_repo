package q.x.px;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.codec.language.bm.Rule;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import q.x.cx.Cx;
import q.x.cx.CxCF;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Node;
import q.x.rtx.nx.state.tools.JdbcTools;

public class SQLGetAdunitCmd extends PxC{
	public int id;
	public Node rule;
	public SQLGetAdunitCmd() {}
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
