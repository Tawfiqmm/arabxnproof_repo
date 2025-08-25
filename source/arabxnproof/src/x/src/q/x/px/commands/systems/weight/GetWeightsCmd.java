package q.x.px;

import q.x.rtx.filter.blocks.ProportionalEntry;
import q.x.rtx.conf.RTxCF;

public class GetWeightsCmd extends PxC{
	public ProportionalEntry pe;
	public GetWeightsCmd(){}
	@Override
	public void execute() {
		super.execute();
		try {
			pe = RTxCF.getInstance().getWeights(campaign, tokenData);
		} catch (Exception err) {
			error = true;
			message = err.getMessage();
		}
	}

}
