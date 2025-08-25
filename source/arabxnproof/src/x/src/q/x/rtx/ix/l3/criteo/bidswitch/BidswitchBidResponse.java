package q.x.rtx.ix.bidswitch;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.RTxCF;
import q.x.rtx.conf.Creative;
import q.x.rtx.format.text.json.openrtb.v25.BidResponse;
import q.x.rtx.format.text.json.openrtb.v25.Impression;
public class BidswitchBidResponse extends BidResponse {
	private static String protocol = "5.3";
	public BidswitchBidResponse(Bidswitch br, Impression imp, Campaign camp, Creative creat, double price,
			String dealId, int xtime) throws Exception {
		this.br = br;
		this.imp = imp;
		this.camp = camp;
		this.oidStr = oidStr;
		this.creat = creat;
		this.xtime = xtime;
		this.price = Double.toString(price);
		this.dealId = dealId;
		this.camp = camp;
		this.creat = creat;
		this.price = Double.toString(price);
		this.adid = camp.name;
		this.imageUrl = substitute(creat.imageurl);
		this.crid = creat.impid;
		this.domain = br.siteDomain;
		this.imp = imp;
		this.impid = imp.getImpid();
		if (imp.nativead)
			this.adtype = "native";
		else if (imp.video != null)
			this.adtype = "video";
		else
			this.adtype = "banner";
		this.timestamp = System.currentTimeMillis();
		impid = imp.getImpid();
		adid = camp.name;
		crid = creat.impid;
		this.domain = br.siteDomain;
		forwardUrl = substitute(creat.getForwardUrl());
		imageUrl = substitute(creat.imageurl);
		exchange = br.getExchange();
		if (!creat.isNative()) {
			if (imp.w != null) {
				width = imp.w.intValue();
				height = imp.h.intValue();
			}
		}
		makeResponse(price);
	}
	public void makeResponse(double price) {
		response = new StringBuilder();
		try {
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
			if (br.lat != null)
				lat = br.lat.doubleValue();
			if (br.lon != null)
				lon = br.lon.doubleValue();
			seat = RTxCF.getInstance().seats.get(exchange);
			response.append("{\"ext\":{\"protocol\":\"").append(protocol).append("\"},");
			response.append("\"id\":\"").append(oidStr).append("\",");
			response.append("\"seatbid\":[{\"seat\":\"").append(seat).append("\",");
			response.append("\"bid\":[{\"ext\":{");
			response.append("\"agency_name\":\"").append(creat.extensions.get("agency_name")).append("\",");
			response.append("\"advertiser_name\":\"").append(creat.extensions.get("advertiser_name")).append("\"},");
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
			snurl.append("${AUCTION_PRICE}");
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
			response.append("\"nurl\":\"").append(snurl.toString()).append("\",");
			response.append("\"cid\":\"").append(camp.name).append("\",");
			response.append("\"crid\":\"").append(creat.impid).append("\",");
			response.append("\"adomain\":[\"").append(camp.ad_domain).append("\"],");
			response.append("\"price\":").append(price).append(",");
			response.append("\"iurl\":\"").append(imageUrl).append("\",");
			response.append("\"id\":\"").append(imp.getImpid()).append("\",");
			response.append("\"impid\":\"").append(imp.getImpid()).append("\",");
			if (creat.cur != null && creat.cur.length() != 0) {
				response.append("\"cur\":\"").append(creat.cur).append("\",");
			}
			if (dealId != null)
				response.append("\"dealid\":\"").append(dealId).append("\",");
			if (this.creat.isVideo()) {
				if (br.usesEncodedAdm) {
					response.append("\"adm\":\"").append(this.creat.encodedAdm).append("\",");
					this.forwardUrl = this.creat.encodedAdm;
				} else {
					response.append("\"adm\":\"").append(this.creat.unencodedAdm).append("\",");
					this.forwardUrl = this.creat.unencodedAdm;
				}
			} else if (this.creat.isNative()) {
				if (br.usesEncodedAdm)
					nativeAdm = this.creat.getEncodedNativeAdm(br);
				else
					nativeAdm = this.creat.getUnencodedNativeAdm(br);
				response.append("\"adm\":\"").append(nativeAdm).append("\",");
			} else
				response.append("\"adm\":\"").append(getTemplate()).append("\",");
			if (creat.categories != null && creat.categories.size() > 0) {
				response.append("\"cat\":[");
				for (int i=0;i<creat.categories.size();i++) {
					response.append("\"").append(creat.categories.get(i)).append("\"");
					if (i+1 < creat.categories.size())
						response.append(",");
				}
				response.append("]");
			}
			response.append("}]}]}");
			this.cost = creat.price;
			macroSubs(response);
		} catch (Exception error) {
			error.printStackTrace();
			throw (RuntimeException) error;
		}
	}
}
