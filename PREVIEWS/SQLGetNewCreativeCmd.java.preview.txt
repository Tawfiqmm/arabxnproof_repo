package q.x.px;

import java.sql.ResultSet;
import q.x.rtx.conf.Creative;
import q.x.rtx.format.text.json.openrtb.v25.ads.nativeads.creative.NativeCreative;

public class SQLGetNewCreativeCmd extends PxC{
	ResultSet rs = null;
	public String name;
	public Creative data;
	public String ctype;
	public SQLGetNewCreativeCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				data =  new Creative();
				switch(ctype.toLowerCase()) {
				case "banner":
					data.isBanner = true; break;
				case "video":
					data.isVideo = true; break;
				case "audio":
					data.isAudio = true; break;
				case "native": 
					data.isNative = true; 
					data.nativead = new NativeCreative();
					break;
				}

				data.name = name;
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
		}
	
}
