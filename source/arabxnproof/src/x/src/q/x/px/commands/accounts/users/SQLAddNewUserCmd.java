package q.x.px;

public class SQLAddNewUserCmd extends PxC{
	public String user;
	public SQLAddNewUserCmd(){}
	@Override
		public void execute() {
			super.execute();
			try {
				System.out.println("NEW User: " + user);
				UserRecord u = mapper.readValue(user,UserRecord.class);
				u.toSql();
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
	
}
