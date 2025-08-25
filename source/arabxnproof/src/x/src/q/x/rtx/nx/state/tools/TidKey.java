package q.x.rtx.nx.state.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.MissingNode;
import q.x.rtx.conf.Creative;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;

public class TidKey {
    public static String get(BidRequest br, String adId, Creative creat) {
        String did = null;
        if ((did = TidKey.asString(br.getNode("device.didsha1"))) == null)
            did = TidKey.asString(br.getNode("device.didmd5"));
        StringBuilder key = new StringBuilder();
        key.append(adId);
        key.append(":");
        key.append(creat.impid);
        key.append(":");
        key.append(did);
        return key.toString();
    }
    public static String asString(Object obj) {
        if(obj == null)return null;
        if(obj instanceof JsonNode == false)return obj.toString();
        JsonNode node = (JsonNode)obj;
        if (node instanceof MissingNode)return null;
        return node.asText();
    }
}
