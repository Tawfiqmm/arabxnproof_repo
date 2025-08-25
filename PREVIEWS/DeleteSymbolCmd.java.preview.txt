package q.x.px;

import q.x.rtx.filter.blocks.LookingGlass;

public class DeleteSymbolCmd extends PxC{
	public String symbol;
	public DeleteSymbolCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				LookingGlass.symbols.remove(symbol);
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
			message = "Timed out";
		}
}
