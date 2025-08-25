package q.x.rtx.ix;

import java.io.IOException;
import java.io.InputStream;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;
/**
 * Implements the PrivateExchange processor
 * A class to handle a new exchange
 * @author Maettaan G.
 *
 */
public class NewExchange extends BidRequest {
	
	/**
	 * Make a default constructor, the bidder keeps a representative class instance for each
	 * exchange so it can use a Map to make new bid requests per the format of the bid request.
	 */
	public NewExchange() {
		super();
		parseSpecial();
	}
	
	/**
	 * Constructs Private exhange bid request from a file containoing JSON
	 * @param in. String - the File name containing the data.
	 * @throws JsonProcessingException on parse errors.
	 * @throws IOException on file reading errors.
	 */	
	public NewExchange(String  in) throws Exception  {
		super(in);
		parseSpecial();
    }	
	
	/**
	 * Constructs Private Exchange bid request from JSON stream in jetty.
	 * @param in. InputStream - the JSON data coming from HTTP.
	 * @throws JsonProcessingException on parse errors.
	 * @throws IOException on file reading errors.
	 */
	public NewExchange(InputStream in) throws Exception {
		super(in);
		parseSpecial();
	}
	/**
	 * Create a new New Exchange object from this class instance.
	 * @throws JsonProcessingException on parse errors.
	 * @throws Exception on stream reading errors
	 */
	@Override
	public NewExchange copy(InputStream in) throws Exception  {
		NewExchange copy = new NewExchange(in);
		copy.usesEncodedAdm = usesEncodedAdm;
		copy.usesGzipResponse = usesGzipResponse;
		return copy;
	}
	
	/**
	 * Process special Nexage stuff, sets the exchange name.
         * Process special NewExchange stuff, sets the exchange name. Setss encoding.
         */	 
	@Override
	public boolean parseSpecial() {
		setExchange( "NewExchange" );
                usesEncodedAdm = false;		
		return true;
	}
}
