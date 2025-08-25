package q.x.rtx.conf;

import q.x.rtx.format.text.json.openrtb.v25.BidRequest;
import q.x.rtx.format.text.json.openrtb.v25.Impression;
import q.x.rtx.probe.Probe;

import java.util.List;

/**
 * Fixed node implements a chunk of fixed code, once found in the Creative
 * Processes a vide ad, if possible.
 */
public class FixedNodeIsVideo extends Node {

    public FixedNodeIsVideo() {
        super();
        name = "FixedNodeIsVideo";
    }

    @Override
    public boolean test(BidRequest br, Creative creative, String adId, Impression imp,
                        StringBuilder errorString, Probe probe, List<Deal> deals) throws Exception {
        if (creative.isVideo() && imp.video == null) {                                           // NodeIsVideo
            probe.process(br.getExchange(), adId, creative.impid, Probe.BID_CREAT_IS_VIDEO);
            if (errorString != null)
                errorString.append(Probe.BID_CREAT_IS_VIDEO);
            falseCount.incrementAndGet();
            return false;
        }
        return true;
    }
}
