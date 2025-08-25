package q.x.rtx.conf;

import q.x.rtx.format.text.json.openrtb.v25.BidRequest;
import q.x.rtx.format.text.json.openrtb.v25.Impression;
import q.x.rtx.probe.Probe;
import java.util.List;

public class FixedNodeStatus extends Node {
    public FixedNodeStatus() {
        super();
        name = "FixedNodeStatus";
    }
    @Override
    public boolean test(BidRequest br, Creative creative, String adId, Impression imp,
                        StringBuilder errorString, Probe probe, List<Deal> deals) throws Exception {
        if (!creative.ALLOWED_STATUS.equalsIgnoreCase(creative.status)) {
            probe.process(br.getExchange(), adId, creative.impid,Probe.CREATIVE_NOTACTIVE );
            if (errorString != null) {
                errorString.append(Probe.CREATIVE_NOTACTIVE);
            }
            falseCount.incrementAndGet();
            return false;
        }
        return true;
    }
}
