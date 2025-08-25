package q.x.rtx.ix;

import java.io.InputStream;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;

public class Taggify extends BidRequest {
        public Taggify() {
                super();
                parseSpecial();
        }
        public Taggify(String  in) throws Exception  {
                super(in);
                parseSpecial();
    }
        public Taggify(InputStream in) throws Exception {
                super(in);
                parseSpecial();
        }
        @Override
        public boolean parseSpecial() {
                setExchange( "taggify" );
                usesEncodedAdm = false;
                return true;
        }
    	@Override
    	public Taggify copy(InputStream in) throws Exception  {
    		Taggify copy =  new Taggify(in);
    		copy.usesEncodedAdm = usesEncodedAdm;
    		copy.usesGzipResponse = usesGzipResponse;
    		return copy;
    	}
}



        
