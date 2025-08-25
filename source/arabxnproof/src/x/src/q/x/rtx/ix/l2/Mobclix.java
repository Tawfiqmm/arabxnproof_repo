package q.x.rtx.ix;

import java.io.InputStream;

import q.x.rtx.format.text.json.openrtb.v25.BidRequest;

public class Mobclix extends BidRequest {
	
	public Mobclix(String  in) throws Exception{super(in);}
	public Mobclix(InputStream in) throws Exception {
		super(in);
	}
	@Override
	public boolean parseSpecial() {
		setExchange( "mobclix" );
		return true;
	}
	@Override
	public Mobclix copy(InputStream in) throws Exception  {
		Mobclix copy =  new Mobclix(in);
		copy.usesEncodedAdm = usesEncodedAdm;
		copy.usesGzipResponse = usesGzipResponse;
		return copy;
	}
}
