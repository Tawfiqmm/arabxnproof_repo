package q.x.rtx.ix.openx;

import java.io.InputStream;
import java.util.Map;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;

public class OpenX extends BidRequest {
    public static final String OPENX = "openx";
        public OpenX() {
                super();
                parseSpecial();
        }
        public OpenX(String  in) throws Exception  {
                super(in);
                parseSpecial();
        }
        public OpenX(InputStream in) throws Exception {
                super(in);
                parseSpecial();
        }
        public OpenX(StringBuilder in) throws Exception {
			super(in);
            multibid = BidRequest.usesMultibids(OPENX);
			parseSpecial();
		}
        @Override
        public boolean parseSpecial() {
                setExchange( OPENX );
                usesEncodedAdm = false;
                BidRequest.setUsesPiggyBackWins(OPENX);
                return true;
        }
    	@Override
    	public OpenX copy(InputStream in) throws Exception  {
    		OpenX copy = new OpenX(in);
    		copy.usesEncodedAdm = usesEncodedAdm;
            copy.multibid = BidRequest.usesMultibids(OPENX);
    		copy.usesGzipResponse = usesGzipResponse;
            return copy;
    	}
    @Override
    public void handleConfigExtensions(Map extension)  {
        String ekey = (String) extension.get("e_key");
        String ikey = (String) extension.get("i_key");
        if (ekey == null || ikey == null || ekey.length()==0  || ikey.length()==0) {
        	logger.warn("Openx ekey and ikeys are not set");
        	return;
        }
        try {
            OpenXWinObject.setKeys(ekey, ikey);
        } catch (Exception error) {
            logger.error("Error setting OpenX ekey: '{}'. ikey: '{}'. reason: {}",ekey,ikey,error.toString());
        }
    }
}       
