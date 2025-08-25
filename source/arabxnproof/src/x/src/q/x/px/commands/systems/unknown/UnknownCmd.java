package q.x.px;

public class UnknownCmd extends PxC {
	public String command;
	public UnknownCmd() {}
	public UnknownCmd(String s){command = s;}
	@Override
		public void execute(){
			super.execute();
			message = "Unkown command: " + command;
			error = true;
		}
}
