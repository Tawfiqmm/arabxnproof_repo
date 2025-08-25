package q.x.rtx.ix;

import java.io.IOException;
import java.io.InputStream;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;

public class Smaato extends BidRequest {
	public Smaato() {
		super();
		parseSpecial();
	}
	public Smaato(String  in) throws Exception  {
		super(in);
		parseSpecial();
    }	
	public Smaato(InputStream in) throws Exception {
		super(in);
		parseSpecial();
	}
	@Override
	public Smaato copy(InputStream in) throws Exception  {
		Smaato copy = new Smaato(in);
		copy.usesEncodedAdm = usesEncodedAdm;
		copy.usesGzipResponse = usesGzipResponse;
		return copy;
		
	}
	@Override
	public boolean parseSpecial() {
		setExchange( "smaato" );
		return true;
	}
}
