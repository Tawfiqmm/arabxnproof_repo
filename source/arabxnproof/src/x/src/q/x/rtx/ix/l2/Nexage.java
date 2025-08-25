package q.x.rtx.ix;

import java.io.IOException;
import java.io.InputStream;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;

public class Nexage extends BidRequest {
	public Nexage() {
		super();
		parseSpecial();
	}
	public Nexage(String  in) throws Exception  {
		super(in);
		parseSpecial();
    }	
	public Nexage(InputStream in) throws Exception {
		super(in);
		parseSpecial();
	}
	public Nexage(InputStream in, String e) throws Exception {
		super(in,"nexage");
	}
	@Override
	public Nexage copy(InputStream in) throws Exception  {
		Nexage copy =  new Nexage(in);
		copy.usesEncodedAdm = usesEncodedAdm;
		copy.usesGzipResponse = usesGzipResponse;
		return copy;
	}
	@Override
	public boolean parseSpecial() {
		setExchange( "nexage" );
		return true;
	}
}
