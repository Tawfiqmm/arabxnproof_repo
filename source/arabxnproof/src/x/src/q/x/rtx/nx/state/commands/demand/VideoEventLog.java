package q.x.rtx.commands;

import q.x.rtx.nx.state.tools.DbTools;

public class VideoEventLog {
    public String adid;
    public String crid;
    public String impid;
    public String vastevent;
    public long timestamp;
    public String payload;
    public String bidid;
    public String domain;
    public String exchange;
    public boolean debug = false;
    public String tid;
    public String uid;
    public VideoEventLog(String payload){create(payload);}
    public VideoEventLog(){}
    public void create(String payload) {
        this.payload = payload;
        timestamp = System.currentTimeMillis();
        vastevent = "undefined";
        payload = payload.replaceAll("&", "/");
        String [] parts = payload.split("/");
        for (int i=0;i<parts.length;i++) {
            String what = parts[i];
            String [] t2 = what.split("=");
            if (t2.length == 2) {
                t2[0] = t2[0].trim();
                t2[1] = t2[1].trim();
                switch(t2[0]) {
                    case "adid":
                    case "ad_id":
                        adid = t2[1];
                        break;
                    case "crid":
                    case "creative_id":
                        crid = t2[1];
                        break;
                    case "imp":
                    case "impression_id":
                        impid = t2[1];
                        break;
                    case "event":
                    case "et":
                        vastevent = t2[1];
                        break;
                    case "bidid":
                    case "bid_id":
                        bidid = t2[1];
                        break;
                    case "domain":
                    case "site_domain":
                        domain = t2[1];
                        break;
                    case "exchange":
                        exchange = t2[1];
                        break;
                    case "uid":
                        uid = t2[1];
                        break;
                    case "tid":
                        tid = t2[1];
                        break;
                    case "debug":
                    case "DEBUG":
                        debug = Boolean.parseBoolean(t2[1]);
                        break;
                    default:
                        break;
                }
            }
        }
    }
    @Override
    public String toString() {
        try {
            return DbTools.mapper.writer().writeValueAsString(this);
        } catch (Exception error){}
        return null;
    }
}
