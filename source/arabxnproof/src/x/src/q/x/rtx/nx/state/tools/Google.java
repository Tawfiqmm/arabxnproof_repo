package q.x.rtx.nx.state.tools;

import java.io.ByteArrayInputStream;
import java.net.URLEncoder;
import java.util.Base64;
import java.util.Scanner;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.openrtb.OpenRtb.BidRequest;
import com.google.openrtb.OpenRtb.BidRequest.Imp;
import com.google.openrtb.OpenRtb.BidRequest.Imp.Video;
import q.x.rtx.ix.google.GoogleBidRequest;
import com.google.openrtb.OpenRtb.BidResponse;
import com.google.openrtb.OpenRtb.Protocol;
import com.google.openrtb.OpenRtb.VideoLinearity;

public class Google {
	BidRequest request;
	static ObjectMapper mapper = new ObjectMapper();
	static{mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);}
	public static void main(String [] args) throws Exception {
		Google g = new Google();
		g.request();
		byte[] bytes = g.request.toByteArray();
		ByteArrayInputStream bis = new ByteArrayInputStream(bytes);
		GoogleBidRequest brx = new GoogleBidRequest(bis);
		String content = mapper.writer().withDefaultPrettyPrinter().writeValueAsString(brx.getOriginal());
		System.out.println(content);
	}
	public void test() throws Exception {
		String id = "W3kk3k3k3\\x";
		System.out.println("B4:"  + id);
		id = URLEncoder.encode(id, "UTF-8");
		System.out.println("AFTER: " + id);
		Scanner sc = new Scanner(System.in);
		while(true) {
			System.out.print(">>>");
			String line = sc.nextLine();
			new Google().response(line);
		}
	}
	public Google(){}
	public void response(String proto) throws Exception  {
		byte[] data = Base64.getDecoder().decode(proto);
		BidResponse r = BidResponse.parseFrom(data);
		System.out.println(r.toString());
	}
	public void request() {
		request = BidRequest.newBuilder()
		    .setId("1")
		    .addBcat("IAB1")
		    .addImp(Imp.newBuilder()
		        .setId("1")
		        .setBidfloor(4000)
		        .setVideo(Video.newBuilder()
		            .setLinearity(VideoLinearity.LINEAR)
		            .addProtocols(Protocol.VAST_3_0)
		            .setW(640)
		            .setH(480)))
		    .build();
	}
}
