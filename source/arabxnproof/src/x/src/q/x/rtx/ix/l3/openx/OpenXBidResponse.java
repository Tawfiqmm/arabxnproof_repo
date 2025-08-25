package q.x.rtx.ix.openx;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import q.x.rtx.qps.SelectedCreative;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.RTxCF;
import q.x.rtx.conf.Creative;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;
import q.x.rtx.format.text.json.openrtb.v25.BidResponse;
import q.x.rtx.format.text.json.openrtb.v25.Impression;
import java.util.List;

public class OpenXBidResponse extends BidResponse {
    public OpenXBidResponse(BidRequest br, Impression imp, Campaign camp, Creative creat,
                            String oidStr, double price, String dealId, int xtime) throws Exception {
        super(br, imp, camp, creat, oidStr, price, dealId, xtime);
        timestamp = System.currentTimeMillis();
    }
    public OpenXBidResponse(BidRequest br, List<SelectedCreative> multi, int xtime) throws Exception {
        super(br, multi, xtime);
        timestamp = System.currentTimeMillis();
    }
    public OpenXBidResponse(JsonNode root) {
        ArrayNode seatBids = (ArrayNode) root.path("seatbid");
        for (int i = 0; i < seatBids.size(); i++) {
            JsonNode seatBid = seatBids.get(i);
            ArrayNode bids = (ArrayNode) seatBid.path("bid");
            for (int j = 0; j < bids.size(); j++) {
                JsonNode bid = bids.get(j);
                String adm = bid.path("adm").asText().replace("AUCTION_PRICE", "AUCTION_PRICE:OXCRYPT");
                ((ObjectNode) bid).put("adm", adm);
                String nurl = bid.path("nurl").asText().replace("AUCTION_PRICE", "AUCTION_PRICE:OXCRYPT");
                ((ObjectNode) bid).put("nurl", nurl);
            }
        }
        response = new StringBuilder(root.toString());
    }
    @Override
    public void makeResponse(double price) throws Exception {
        this.crid = creat.impid;
        this.domain = br.siteDomain;
        timestamp = System.currentTimeMillis();
        if (imp.nativead)
            this.adtype = "native";
        else if (imp.video != null)
            this.adtype = "video";
        else
            this.adtype = "banner";
        RTxCF config = RTxCF.getInstance();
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
        response = new StringBuilder("{");
        response.append("\"id\":\"");
        response.append(oidStr);
        response.append("\",\"bidid\":\"");
        response.append(br.id);
        response.append(",\"seatbid\":[{\"seat\":\"");
        response.append(RTxCF.getInstance().seats.get(exchange));
        response.append("\",");
        response.append("\"bid\":[{\"impid\":\"");
        response.append(impid);                        
        response.append("\",\"id\":\"");
        response.append(br.id);                        
        response.append("\"");
        if (creat.cur != null && creat.cur.length() != 0) {
            response.append(",");
            response.append("\"cur\":\"");
            response.append(creat.cur);
            response.append("\"");
        }
        response.append(",\"price\":");
        response.append(price);
        response.append(",\"adid\":\"");
        if (creat.alternateAdId == null)
            response.append(adid);
        else
            response.append(creat.alternateAdId);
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
                this.forwardUrl = this.creat.encodedAdm;
            } else {
                response.append(this.creat.unencodedAdm);
                this.forwardUrl = this.creat.unencodedAdm;
            }
        } else if (this.creat.isNative()) {
            if(br.usesEncodedAdm){nativeAdm = this.creat.getEncodedNativeAdm(br);
            }else{nativeAdm = this.creat.getUnencodedNativeAdm(br);}
            response.append(nativeAdm);
        }else{response.append(getTemplate());}
        response.append("\"}]}],");
        response.append("\",\"cur\":\"");
        response.append(creat.cur);
        response.append("\"}");
        this.cost = price;
        macroSubs(response);
    }
}
