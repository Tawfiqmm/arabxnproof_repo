package q.x.rtx.ix.bidswitch;

import java.io.InputStream;
import java.util.List;
import q.x.rtx.qps.SelectedCreative;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Creative;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;
import q.x.rtx.format.text.json.openrtb.v25.BidResponse;
import q.x.rtx.format.text.json.openrtb.v25.Impression;

public class Bidswitch extends BidRequest {
	public static final String BIDSWITCH = "bidswitch";
	public Bidswitch() {
		super();
		parseSpecial();
	}
    public Bidswitch(String  in) throws Exception  {
            super(in);
            parseSpecial();
    }
    public Bidswitch(InputStream in) throws Exception {
            super(in);
            parseSpecial();
    }
    public Bidswitch(StringBuilder in) throws Exception {
		super(in);
        multibid = BidRequest.usesMultibids(BIDSWITCH);
		parseSpecial();
	}
	@Override
	public Bidswitch copy(InputStream in) throws Exception  {
		Bidswitch copy = new Bidswitch(in);
		copy.usesEncodedAdm = usesEncodedAdm;
        copy.multibid = BidRequest.usesMultibids(BIDSWITCH);
		copy.usesGzipResponse = usesGzipResponse;
        return copy;
	}
	
	@Override
	public boolean parseSpecial() {
		setExchange(BIDSWITCH);
        normalizeCountryCode();
		return true;
	}
	
	@Override
	public BidResponse buildNewBidResponse(Impression imp, Campaign camp, Creative creat, double price, String dealId,
			int xtime) throws Exception {
		return new BidswitchBidResponse(this, imp, camp, creat, price, dealId, xtime);
	}

	@Override
	public BidResponse buildNewBidResponse(List<SelectedCreative> list, int xtime) throws Exception {
		return new BidResponse(this, list, xtime);
	}
	@Override
	public boolean checkNonStandard(Creative creat, StringBuilder errorString) {
		if (creat.extensions == null || 
				creat.extensions.get("advertiser_name") == null || 
				creat.extensions.get("agency_name") == null) {
			if (errorString != null) {
				errorString.append(creat.impid);
				errorString.append(" ");
				errorString.append("Missing extenstions for Bidswitch");
			}
			return false;
		}
		return true;
	}
}
