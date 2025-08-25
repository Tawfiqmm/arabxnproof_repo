package q.x.px;

public class SQLGetUserCmd extends PxC{
	public String user;
	public SQLGetUserCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				System.out.println("Get User: " + user);
				UserRecord u = new UserRecord(tokenData);
				user = mapper.writeValueAsString(u);
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
	
}
