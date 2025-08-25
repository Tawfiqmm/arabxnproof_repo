package q.x.rtx.commands;

import q.x.rtx.conf.RTxCF;

/**
 * A logger for user conversions.
 * @author Ben M. Faul
 *
 */

public class ConvertLog extends PixelClickConvertLog {

	public ConvertLog() {
		super();
		type = CONVERT;
	}
	
	public ConvertLog(String payload) {
		this.payload = payload;
		type = CONVERT;
		instance = RTxCF.getInstance().instanceName;
		timestamp = System.currentTimeMillis();
	}
}
