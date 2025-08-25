package q.x.px;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import q.x.cx.CxCF;
import q.x.rtx.conf.Targeting;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Node;
import q.x.rtx.nx.state.tools.JdbcTools;
import q.x.cx.Cx;

public class SQLGetNewAdunitCmd extends PxC{
	ResultSet rs = null;
	public String name;
	public Node data;
	public SQLGetNewAdunitCmd() {}
	@Override
		public void execute() {
			super.execute();
			try {
				data =  new Node();
				data.name = name;
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
		}
}
