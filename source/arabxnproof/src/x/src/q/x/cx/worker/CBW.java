package q.x.cx;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import q.x.rtx.conf.Campaign;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CBW implements Runnable{
	static final Logger l = LoggerFactory.getLogger(CBW.class);
	private JsonNode jnode;
	private String msg;
	private String campaign;
	private Campaign c;
	public CBW(JsonNode jnode){this.jnode = jnode;campaign = jnode.get("id").asText();}
	public CBW(Campaign c){campaign = "" +  c.id;this.c = c;}
	@Override
	public void run(){
		msg = "No change required for campaign: " + campaign;
		try {
			ObjectNode node = (ObjectNode) jnode;
			Campaign check = Cx.getInstance().gkc(campaign);
			if(c == null){c = new Campaign(node);}
			c.runUsingElk();
			if (c.isActive() && c.isRunnable()) Cx.getInstance().shadow.add(c);
			else Cx.getInstance().shadow.remove(c);
			if (check == null) {
				if (c.isRunnable() && c.isActive()) {
					l.info("New campaign {} going active", campaign);
					msg = "New campaign going active: " + campaign;
					Cx.getInstance().shadow.add(c);
					Cx.signaler.addString("load " + c.id);
					return;
				} else {l.info("New campaign {} is not going active, reason: {}", campaign, c.report());}
			} else {
				if (c.isRunnable() && c.isActive()) {
					Cx.getInstance().shadow.add(c);
					if (check.isRunnable() && check.isActive()) {
						l.info("Previous running campaign {}, changed but is active", campaign);
						msg = "New campaign going active: " + campaign;
						Cx.signaler.addString("load " + c.id);
						return;
					} else {
						l.info("Previous paused campaign {}, is now active", campaign);
						msg = "New campaign going active: " + campaign;
						Cx.signaler.addString("load " + c.id);
						return;
					}
				} else {
					if (check.isRunnable() && check.isActive()) {
						l.info("Previous running campaign {}, is now inactive, reason: {}", campaign,c.report());
						msg = "Campaign going inactive: " + campaign;
						Cx.getInstance().pc(c);
						Cx.getInstance().dCs.remove(campaign);
						Cx.signaler.addString("unload " + c.id);
						Cx.getInstance().shadow.remove(c);
						return;
					} else {
						l.info("Previous paused campaign {}, changed, but is still inactive, reason: {}", campaign,c.report());
						msg = "New campaign going inactive: " + campaign;
						Cx.getInstance().pc(c);
						Cx.signaler.addString("unload " + c.id);
						return;
					}
				}
			}
		}catch(Exception e){
			e.printStackTrace();
			msg = "Error creating campaign: " + campaign + ", error: "+ e.toString();
			l.error("Error creating campaign: {}", e.toString());
		}
	}
	public static boolean checkUpdateTime(Campaign c) throws Exception{
		var rs = CxCF.getInstance().getStatement().executeQuery("select updated_at from campaigns where id="+c.id);
		if(rs.next()){
			var ts = rs.getTimestamp(1);
			if (ts.getTime() == c.updated_at)return false;
		}
		return true;
	}
	@Override
	public String toString(){return msg;}
}
