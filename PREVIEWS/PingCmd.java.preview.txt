package q.x.px;

public class PingCmd extends PxC{
	public PingCmd(){}
	@Override
	public void execute() {
		 super.execute();
		 refreshList = null;
	}
}
