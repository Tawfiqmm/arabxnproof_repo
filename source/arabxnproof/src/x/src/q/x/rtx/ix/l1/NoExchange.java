package q.x.rtx.ix;

import java.io.IOException;
import java.io.InputStream;
import com.fasterxml.jackson.databind.node.ObjectNode;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;

/**
 * A class to handle a new exchange
 * Non RTB Protocol : Handling the non-RTB id more involved, but things start off the same.
 * @author Maettaan G.
 *
 */

public class NoExchange extends BidRequest {
        private ObjectNode root = BidRequest.factory.objectNode();
        public NoExchange(){}
        
        public NoExchange(String  in) throws Exception  {
            // convert string to input stream 'inputStream'
		super(in);
        }
        /**
         * Make a NoExchange bid request using an input stream.
         * @param in InputStream. The contents of a HTTP post.
         * @throws Exception on JSON errors.
         */
        public NoExchange(InputStream in) throws Exception {
            // read the input and convert to JSON objects and place on the 'root'.
            // When you are done, set rootNode (from the superclass to 'root' and call setup()'
            //Here notice you have an ObjectNode called 'root'. 
            //Parse whatever your input stream is and map it to a BidRequest object. 
            //When completed, set rootNode from the superclass to 'root', then call the super class setup().
            rootNode = root;
            setup();
        }
        /**
         * Create a new No Exchange object from this class instance.
         * @throws JsonProcessingException on parse errors.
         * @throws Exception on stream reading errors
         */
        @Override
        public NoExchange copy(InputStream in) throws Exception  {
            NoExchange copy = new NoExchange(in);
            copy.usesEncodedAdm = usesEncodedAdm;
            copy.usesGzipResponse = usesGzipResponse;
            return copy;
        }
        //You have to understand the construction of RTB, there's no getting around that.
        //But it's not too hard
//The GoogleBidRequest.java class in q.x.rtx.ix.google is a good example of how to handle non-text JSON data 
//and convert it to standard RTB in JACKSON format.
}
