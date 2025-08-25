package q.x.px;

import q.x.rtx.qps.CampaignProcessor;
import q.x.rtx.probe.Probe;

public class GetProbeCmd extends PxC {
	public Probe probe;
	public GetProbeCmd(){}
	@Override
	public void execute(){super.execute();probe = CampaignProcessor.probe;}
}
