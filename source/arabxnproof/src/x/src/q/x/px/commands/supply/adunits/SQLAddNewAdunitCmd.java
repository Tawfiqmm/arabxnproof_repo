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
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Node;
import q.x.rtx.nx.state.tools.JdbcTools;
import q.x.cx.Cx;

public class SQLAddNewAdunitCmd extends PxC{	
	ResultSet rs = null;
	public String adunit;
	public int id;
	public SQLAddNewAdunitCmd() {}
	@Override
		public void execute() {
			super.execute();
			try {
				AdunitRecord u = mapper.readValue(adunit,AdunitRecord.class);
				u.toSql();
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}	
}
