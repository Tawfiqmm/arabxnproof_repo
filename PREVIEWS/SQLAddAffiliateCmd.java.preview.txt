package q.x.px;

public class SQLAddAffiliateCmd extends PxC{
	public String affiliate;
	public SQLAddAffiliateCmd() {}
	@Override
		public void execute() {
			super.execute();
			try {
				System.out.println("NEW Affiliate: " + affiliate);
				AffiliateRecord u = mapper.readValue(affiliate,AffiliateRecord.class);
				u.toSql();
				return;
			} catch (Exception err) {
				err.printStackTrace();
				error = true;
				message = err.toString();
			}
		}
}
