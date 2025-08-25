package q.x.rtx.filter.fraud;

public class FraudLog {
	public long timestamp = System.currentTimeMillis();
	public String source;
	public String ip;
	public String url;
	public String ua;
	public String seller;
	public String exchange;
	public String id;
	public double risk;
	public String domain;
	public String organization;
	public long xtime;
	public FraudLog(){}
}
