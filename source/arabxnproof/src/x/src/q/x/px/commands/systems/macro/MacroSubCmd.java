package q.x.px;

import q.x.rtx.nx.state.tools.MacroProcessing;
import java.util.ArrayList;
import java.util.List;

public class MacroSubCmd extends PxC{
	public String data;
	public MacroSubCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				List<String> macros = new ArrayList<>();
				MacroProcessing.findMacros(macros,data);
				StringBuilder sb = new StringBuilder(data);
				MacroProcessing.replace(macros,sb);
				data = new String(sb);
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
		}
}
