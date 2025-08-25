package q.x.rtx.format.text.json.openrtb.v25;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import q.x.rtx.qps.SelectedCreative;
import q.x.rtx.conf.*;
import q.x.rtx.nx.state.tools.DbTools;
import q.x.rtx.nx.state.tools.MacroProcessing;

public class BidResponse {
	String id;
	transient public Creative creat;
	public int width;
	public int height;
	public double lat;
	public double lon;
	public String admAsString;
	public String nativeAdm;
	public String forwardUrl = "forwardUrlHere";
	public String imageUrl;
	public String impid;
	public String adid;
	public String seat;
	public String crid;
	public String domain;
	public int xtime;
	public String region;
	public String dealId;
	protected transient String price;
	public transient BidRequest br;
	public transient Campaign camp;
	public String oidStr;
	public String exchange;
	public double cost;
	public long timestamp;
	protected transient StringBuilder snurl;
	protected transient StringBuilder response;
	transient public List<FrequencyCap> frequencyCap;
	public String origin =  RTxCF.instanceName;
	public String adtype;
	public String protobuf;
	public String logtype = "bids";
	protected Impression imp;
	public BidResponse(BidRequest br, Impression imp, Campaign camp, Creative creat,
			String oidStr, double price, String dealId, int xtime) throws Exception {
		this.br = br;
		this.imp = imp;
		this.camp = camp;
		this.oidStr = oidStr;
		this.creat = creat;
		this.xtime = xtime;
		this.price = Double.toString(price);
		this.dealId = dealId;
		this.timestamp = System.currentTimeMillis();
		impid = imp.getImpid();
		adid = camp.stringId;;
		crid = creat.impid;
		this.domain = br.siteDomain;
		forwardUrl = substitute(creat.getForwardUrl());
		imageUrl = substitute(creat.imageurl);
		exchange = br.getExchange();
		if (!creat.isNative()){if (imp.w != null){width = imp.w.intValue();height = imp.h.intValue();}}
		makeResponse(price);
	}
	public BidResponse(BidRequest br, List<SelectedCreative> multi, int xtime) throws Exception {
		this.br = br;
		this.exchange = br.getExchange();
		this.xtime = xtime;
		this.oidStr = br.id;
		this.timestamp = System.currentTimeMillis();
		RTxCF config = RTxCF.getInstance();
		StringBuilder nurl = new StringBuilder();
		StringBuilder linkUrlX = new StringBuilder();
		linkUrlX.append(config.redirectUrl);
		linkUrlX.append("/");
		linkUrlX.append(oidStr.replaceAll("#", "%23"));
		linkUrlX.append("/?url=");
		if (br.lat != null)lat = br.lat.doubleValue();
		if (br.lon != null)lon = br.lon.doubleValue();
		seat = br.getExchange();
		response = new StringBuilder("{");
		response.append("\"id\":\"");
		response.append(oidStr); // backwards?
		response.append("\",\"bidid\":\"");
		response.append(br.id);
		response.append("\",\"seatbid\":[{\"seat\":\"");
		response.append(RTxCF.getInstance().seats.get(exchange));
		response.append("\",");
		
		response.append("\"bid\":[");
			
		for (int i=0; i<multi.size();i++) {
			
			SelectedCreative x = multi.get(i);
			this.camp = x.getCampaign();
			this.creat = x.getCreative();
			this.price = Double.toString(x.price);
			this.dealId = x.dealId;
			this.adid = camp.stringId;
			this.imageUrl = substitute(creat.imageurl);
			this.crid = creat.impid;
			this.domain = br.siteDomain;

			this.imp = x.getImpression();
			this.impid = imp.getImpid();
			/** Set the response type ****************/
			if (imp.nativead)
				this.adtype="native";
			else
			if (imp.video != null)
				this.adtype="video";
			else
				this.adtype="banner";
			
			makeMultiResponse();
			if (i+1 < multi.size()) {
				response.append(",");
			}
		}
		response.append("]}]}");
		this.cost = creat.price; // pass this along so the bid response object // has a copy of the price
		macroSubs(response);
	}
	public void makeMultiResponse() throws Exception  {
		response.append("{\"impid\":\"");
		response.append(impid);							// the impression id from the request
		response.append("\",\"id\":\"");
		response.append(br.id);						// the request bid id
		response.append("\"");

		if (creat.cur != null && creat.cur.length() != 0) {
			response.append(",");
			response.append("\"cur\":\"");
			response.append(creat.cur);
			response.append("\"");
		}
		
		
		if (creat.attr != null) {
			response.append(",\"attr\": [");
			for (int i=0;i<creat.attr.size();i++) {
				response.append(creat.attr.get(i));
				if (i+1 < creat.attr.size())
					response.append(",");
			}
			response.append("]");
		}

		response.append(",\"price\":");
		response.append(price);
		response.append(",\"adid\":\"");
		
		// Use SSP assignd adid
		if (creat.alternateAdId == null)
			response.append(adid);
		else
			response.append(adid);
		
		
		if (BidRequest.usesPiggyBackedWins(exchange)) {
			// don't do anything
		} else {
			response.append("\",\"nurl\":\"");
			response.append(snurl);
		}
		
		response.append("\",\"cid\":\"");
		response.append(adid);
		response.append("\",\"crid\":\"");
		response.append(creat.impid);
		if (dealId != null) {
			response.append("\",\"dealid\":\"");
			response.append(dealId);
		}
		response.append("\",\"iurl\":\"");
		response.append(imageUrl);
		response.append("\",\"adomain\": [\"");
		response.append(camp.ad_domain);
		response.append("\"],\"adm\":\"");
		if (this.creat.isVideo()) {
			if (br.usesEncodedAdm) {
				response.append(this.creat.encodedAdm);
				this.forwardUrl = this.creat.encodedAdm;   // not part of protocol, but stuff here for logging purposes
			} else {
				//response.append(this.creat.getForwardUrl());
				//this.forwardUrl = this.creat.getForwardUrl();
				response.append(this.creat.unencodedAdm );
				this.forwardUrl = this.creat.unencodedAdm ;
			}
		} else if (this.creat.isNative()) {
			if (br.usesEncodedAdm)
				nativeAdm = this.creat.getEncodedNativeAdm(br);
			else
				nativeAdm = this.creat.getUnencodedNativeAdm(br);
			response.append(nativeAdm);
		} else {
			response.append(getTemplate());
		}
		response.append("\"}");
	}
	protected String substitute(String str) throws Exception {
		if (str == null)return null;
		StringBuilder sb = new StringBuilder(str);
		MacroProcessing.replace(creat.macros, br, creat, imp, adid, sb, snurl, dealId);
		return sb.toString();
	}
	public BidResponse(){timestamp = System.currentTimeMillis();}
	@JsonIgnore
	public String getTemplate() throws Exception {
		StringBuilder sb = null;
		if (creat.adm_override) {
			sb = new StringBuilder(creat.forwardurl);
			macroSubs(sb);
			MacroProcessing.replace(creat.macros, br, creat, imp, adid, sb, snurl, dealId);
			if (exchange.equals("smaato")) {
				xmlEscape(sb);
				xmlEscapeEncoded(sb);
			}
			admAsString = sb.toString();
			return admAsString;
		}

		if (creat.smaatoTemplate != null) {
			createSmaatoTemplate();
			sb = new StringBuilder(creat.smaatoTemplate);
			macroSubs(sb);
			MacroProcessing.replace(creat.macros, br, creat,imp, adid, sb, snurl, dealId);
			xmlEscape(sb);
			xmlEscapeEncoded(sb);
			admAsString = sb.toString();
			return admAsString; // DO NOT URI ENCODE THIS, IT WILL SCREW UP THE
								// SMAATO XML!
		} else {

			String str = RTxCF.getInstance().masterTemplate.get(exchange);
			if (str == null)
				throw new Exception("No configured template for: " + exchange);
			sb = new StringBuilder(str);

			macroSubs(sb);
			MacroProcessing.replace(creat.macros, br, creat, imp, adid, sb, snurl, dealId);

			if (br.usesEncodedAdm == false) {
				admAsString = sb.toString();
				return sb.toString();
			} else {
				xmlEscape(sb);
				xmlEscapeEncoded(sb);
				admAsString = sb.toString();
				return URIEncoder.myUri(admAsString);
			}
		}
	}
	private void xmlEscape(StringBuilder sb) {
		int i = 0;
		while (i < sb.length()) {
			i = sb.indexOf("&", i);
			if (i == -1)return;
if (!(sb.charAt(i + 1) == 'a' && sb.charAt(i + 2) == 'm'&& sb.charAt(i + 3) == 'p' && sb.charAt(i + 4) == ';')){sb.insert(i + 1, "amp;");}
			i += 4;
		}
	}
	private void xmlEscapeEncoded(StringBuilder sb) {
		int i = 0;
		while (i < sb.length()) {
			i = sb.indexOf("%26", i);
			if (i == -1)return;
if (!(sb.charAt(i + 3) == 'a' && sb.charAt(i + 4) == 'm'&& sb.charAt(i + 5) == 'p' && sb.charAt(i + 6) == ';')){sb.insert(i + 3, "amp;");}
			i += 7;
		}
	}
	private void createSmaatoTemplate() {
		if (creat.smaatoTemplate == null) {
			if (creat.forwardurl.contains("<SCRIPT")
					|| creat.forwardurl.contains("<script")) {
				creat.smaatoTemplate = new StringBuilder(
						SmaatoTemplate.RICHMEDIA_TEMPLATE);
			} else {
				creat.smaatoTemplate = new StringBuilder(
						SmaatoTemplate.IMAGEAD_TEMPLATE);
			}

			System.out.println("New smaato template = " + new String(creat.smaatoTemplate));
			RTxCF config = RTxCF.getInstance();
			replaceAll(creat.smaatoTemplate, "__IMAGEURL__",
					config.SMAATOimageurl);
			replaceAll(creat.smaatoTemplate, "__TOOLTIP__",
					config.SMAATOtooltip);
			replaceAll(creat.smaatoTemplate, "__ADDITIONALTEXT__",
					config.SMAATOadditionaltext);
			replaceAll(creat.smaatoTemplate, "__PIXELURL__",
					config.SMAATOpixelurl);
			replaceAll(creat.smaatoTemplate, "__CLICKURL__",
					config.SMAATOclickurl);
			replaceAll(creat.smaatoTemplate, "__TEXT__", config.SMAATOtext);
			replaceAll(creat.smaatoTemplate, "__JAVASCRIPT__",
					config.SMAATOscript);
		}
	}
	@JsonIgnore
	public String getAdmAsString() {
		if (imp.video != null) {
			if (br.usesEncodedAdm == false)
				return admAsString;
			else
				return creat.encodedAdm;
		}
		if(imp.nativePart != null)return nativeAdm;
		return admAsString;
	}
	public void setAdmAsString(String s){admAsString = s;}
	public void macroSubs(StringBuilder sb) {
		String lat = "0.0";
		String lon = "0.0";
		if (br.lat != null && br.lat != 0.0 && br.lon != null && br.lon != 0) {
			lat = br.lat.toString();
			lon = br.lon.toString();
		}
		RTxCF config = RTxCF.getInstance();
		replaceAll(sb, "{redirect_url}", config.redirectUrl);
		replaceAll(sb, "{pixel_url}", config.pixelTrackingUrl);
		replaceAll(sb, "{creative_forward_url}", creat.forwardurl);
		try {
			MacroProcessing.replace(creat.macros, br, creat, imp, adid, sb, snurl, dealId);
			MacroProcessing.replace(RTxCF.getInstance().macros, br, creat, imp, adid, sb, snurl, dealId);
		} catch (Exception e) {

			e.printStackTrace();
		}
	}
	
	public StringBuilder getResponseBuffer() {
		return response;
	}
	
	public void setResponseBuffer(String s) {
		response = new StringBuilder(s);
	}
	public static void replace(StringBuilder x, String what, String sub) {
		if (what == null || sub == null)
			return;
		int start = x.indexOf(what);
		if (start != -1) {
			x.replace(start, start + what.length(), sub);
		}
	}
	public static void replaceAll(StringBuilder x, String what, String sub) {
		if (what == null || sub == null)
			return;
		int start = x.indexOf(what);
		if (start != -1) {
			x.replace(start, start + what.length(), sub);
			replaceAll(x, what, sub);
		}
	}
	public String getNurl() {
		if (snurl == null)
			return null;
		return snurl.toString();
	}
	public String prettyPrint() {
		if (response == null)
			return null;
		try {
		String str = response.toString();
		Map m =DbTools. mapper.readValue(str, Map.class);
		return DbTools.mapper.writer().withDefaultPrettyPrinter().writeValueAsString(m);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	@Override
	public String toString(){return response.toString();}
	public void makeResponse(double price) throws Exception {
		if (imp.nativead)
			this.adtype="native";
		else
		if (imp.video != null)
			this.adtype="video";
		else
			this.adtype="banner";
		RTxCF config = RTxCF.getInstance();
		StringBuilder nurl = new StringBuilder();
		StringBuilder linkUrlX = new StringBuilder();
		linkUrlX.append(config.redirectUrl);
		linkUrlX.append("/");
		linkUrlX.append(oidStr.replaceAll("#", "%23"));
		linkUrlX.append("/?url=");
		if (br.lat != null)
			lat = br.lat.doubleValue();
		if (br.lon != null)
			lon = br.lon.doubleValue();
		seat = br.getExchange();
		snurl = new StringBuilder(config.winUrl);
		snurl.append("/");
		snurl.append(br.siteDomain);
		snurl.append("/");
		if (br.isSite())
			snurl.append("SITE");
		else
			snurl.append("APP");
		snurl.append("/");
		snurl.append(br.getExchange());
		snurl.append("/");
		snurl.append("${AUCTION_PRICE}"); // to get the win price back from the
											// Exchange....
		snurl.append("/");
		snurl.append(lat);
		snurl.append("/");
		snurl.append(lon);
		snurl.append("/");
		snurl.append(adid);
		snurl.append("/");
		snurl.append(creat.impid);
		snurl.append("/");
		snurl.append(oidStr.replaceAll("#", "%23"));

		response = new StringBuilder("{\"seatbid\":[{\"seat\":\"");
		response.append(RTxCF.getInstance().seats.get(exchange));
		response.append("\",");
		
		response.append("\"bid\":[{\"impid\":\"");
		response.append(impid);							// the impression id from the request
		response.append("\",\"id\":\"");
		response.append(br.id);						// the request bid id
		response.append("\"");
		if (creat.attr != null) {
			response.append(",\"attr\": [");
			for (int i=0;i<creat.attr.size();i++) {
				response.append(creat.attr.get(i));
				if (i+1 < creat.attr.size())
					response.append(",");
			}
			response.append("]");
		}
		if (creat.cur != null && creat.cur.length() != 0) {
			response.append(",");
			response.append("\"cur\":\"");
			response.append(creat.cur);
			response.append("\"");
		}
		response.append(",\"price\":");
		response.append(price);
		response.append(",\"adid\":\"");
		if (creat.alternateAdId == null)response.append(adid);
		else response.append(creat.alternateAdId);
		if (BidRequest.usesPiggyBackedWins(exchange)){}
		else{response.append("\",\"nurl\":\"");response.append(snurl);}
		response.append("\",\"cid\":\"");
		response.append(adid);
		response.append("\",\"crid\":\"");
		response.append(creat.impid);
		if (dealId != null){response.append("\",\"dealid\":\"");response.append(dealId);}
		response.append("\",\"iurl\":\"");
		response.append(imageUrl);
		response.append("\",\"adomain\": [\"");
		response.append(camp.ad_domain);
		response.append("\"],\"adm\":\"");
		if (this.creat.isVideo()) {
			if (br.usesEncodedAdm) {
				response.append(this.creat.encodedAdm);
				this.forwardUrl = this.creat.encodedAdm;   // not part of protocol, but stuff here for logging purposes
			} else {
				response.append(this.creat.unencodedAdm );
				this.forwardUrl = this.creat.unencodedAdm ;
			}
		} else if (this.creat.isNative()) {
			if (br.usesEncodedAdm) {
				nativeAdm = this.creat.getEncodedNativeAdm(br);
			} else {
				nativeAdm = this.creat.getUnencodedNativeAdm(br);
			}
			response.append(nativeAdm);
		} else {
			response.append(getTemplate());
		}
		response.append("\"}]}],");
		response.append("\"id\":\"");
		response.append(oidStr);
		response.append("\",\"bidid\":\"");
		response.append(br.id);		
		response.append("\",\"cur\":\"");
		response.append(creat.cur);
		response.append("\"}");
		this.cost = price;
		macroSubs(response);
	}
	public static BidResponse instantiate (String content) throws Exception  {
		ObjectMapper mapper = new ObjectMapper();
		mapper.setSerializationInclusion(Include.NON_NULL);
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		return mapper.readValue(content, BidResponse.class);
	}
	public void writeTo(HttpServletResponse res, boolean respondGzip) throws Exception {
		if (!respondGzip)res.getOutputStream().write(response.toString().getBytes());
		else {
			byte[] bytes = compressGZip(response.toString());
			res.addHeader("Content-Encoding", "gzip");
			int sz = bytes.length;
			res.setContentLength(sz);
			res.getOutputStream().write(bytes);
		}
	}
	public void writeTo(HttpServletResponse res, String json, boolean respondGzip) throws Exception {
		if (!respondGzip)res.getOutputStream().write(json.getBytes());
		else {
			byte[] bytes = compressGZip(json);
			res.addHeader("Content-Encoding", "gzip");
			int sz = bytes.length;
			res.setContentLength(sz);
			res.getOutputStream().write(bytes);
		}
	}
	protected static byte[] compressGZip(String uncompressed) throws Exception {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		GZIPOutputStream gzos = new GZIPOutputStream(baos);
		byte[] uncompressedBytes = uncompressed.getBytes();
		gzos.write(uncompressedBytes, 0, uncompressedBytes.length);
		gzos.close();
		return baos.toByteArray();
	}
	public boolean isNoBid(){return false;}
}
