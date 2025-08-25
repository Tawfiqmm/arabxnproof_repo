package q.x.px;

import q.x.rtx.conf.RTxCF;
import java.io.Serializable;
import java.util.TreeMap;

public class ListMacrosCmd extends PxC implements Serializable {
	public TreeMap<String,String> macros;
	public ListMacrosCmd(){}
	@Override
		public void execute() {
			super.execute();
			try{macros = new TreeMap(RTxCF.getInstance().getEnvironment());return;}
			catch(Exception err){
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
}
