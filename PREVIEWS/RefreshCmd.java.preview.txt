package q.x.px;

import java.util.List;
import q.x.cx.Cx;
public class RefreshCmd extends PxC{
	public List<String> updated;
	public List<String> campaigns;
	public List<RefreshList> getRefreshList() {
		return refreshList;
	}
	public void setBidders(List<RefreshList> refreshList) {
		this.refreshList = refreshList;
	}
	public RefreshCmd(){}
	@Override
	public void execute() {
		super.execute();
		try {	
			if (async == null || !async)
				updated = Cx.getInstance().refresh(customer);
			else {
				final Long id = random.nextLong();
				Thread thread = new Thread(new Runnable() {
				    @Override
				    public void run(){
				    	try {
							updated = Cx.getInstance().refresh(customer);
						} catch (Exception e) {
							error = true;
							message = e.toString();
						}
				    }
				});
				thread.start();
				s = "" + id;
			}
		} catch (Exception e){e.printStackTrace();}
	}
}
