package q.x.px;

import q.x.rtx.commands.BasicCommand;

public class FutureCmd extends PxC{
	protected transient PxC pxc;
	public Boolean completed;
	public FutureCmd(){}
	@Override
		public void execute(){
			BasicCommand c = PxC.responses.get(s);
			if(c != null){PxC.responses.remove(s);
                if(c.status.equalsIgnoreCase("ok")==false)error = true;
                this.message = c.target;
			}else this.message = "Nothing found";}
}
