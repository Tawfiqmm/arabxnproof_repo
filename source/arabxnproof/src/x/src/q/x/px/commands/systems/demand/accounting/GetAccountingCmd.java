package q.x.px;

import java.util.HashMap;
import java.util.Map;
import q.x.cx.Cx;
import q.x.rtx.nx.cache.shared.AccountingCache;

public class GetAccountingCmd extends PxC{
	public Map<String,Double> accounting;
	public GetAccountingCmd(){}
	public String toJson() throws Exception {
		return Px.mapper.writeValueAsString(this);
	}
	@Override
		public void execute() {
			super.execute();
			try {
				accounting = new HashMap<>();
				Cx.shadow.entrySet(customer).forEach(entry->{
					String k = entry.getKey();
					Map<String,Double> value = AccountingCache.getInstance().get(k);
					set(k + ".bids", value);
					set(k + ".wins", value);
					set(k + ".pixels", value);
					set(k + ".clicks", value);
					accounting.put(k + ".total", entry.getValue().
							budget.totalCost.doubleValue());	
				});
	
				return;
			} catch (Exception err) {
				error = true;
				err.printStackTrace();
				message = err.toString();
			}
			error = true;
			if (message == null)
				message = "Timed out";
		}
	
	void set(String key, Map<String,Double> v) {
		if (v.get(key) != null) 
			accounting.put(key,v.get(key));
		else
			accounting.put(key,0.0);
	}
}
