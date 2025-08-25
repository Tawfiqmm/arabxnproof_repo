package q.x.rtx.format.text.json.openrtb.v25;

public class NobidResponse {
	public String id;
	public String exchange;
	public long time;
	public NobidResponse(){}
	public NobidResponse(String id, String exchange) {
		this.id = id;
		this.exchange = exchange;
		time = System.currentTimeMillis();
	}
}
