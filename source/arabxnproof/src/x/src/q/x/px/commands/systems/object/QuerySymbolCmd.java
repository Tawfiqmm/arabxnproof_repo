package q.x.px;

import com.google.common.hash.BloomFilter;
import q.x.rtx.filter.blocks.LookingGlass;
import q.x.rtx.filter.blocks.Membership;
import q.x.rtx.filter.blocks.NavMap;
import q.x.rtx.filter.blocks.SimpleSet;
import q.x.rtx.ix.adx.AdxGeoCodes;
import q.x.rtx.nx.cache.shared.BidCachePool;
import q.x.rtx.nx.state.tools.IsoTwo2Iso3;

public class QuerySymbolCmd extends PxC{
	public String symbol;
	public String value;
	public String predicate;
	public String reply;
	public long nano;
	public QuerySymbolCmd(){}
	@Override
	public void execute() {
		super.execute();
		try {
			if (predicate != null) {
				String[] parts = predicate.split(" ");
				Object rets = null;
				if (parts.length == 1 && predicate.length() != 0) { // query by key
					rets = BidCachePool.getInstance().get(symbol, predicate);
				} else {
					rets = BidCachePool.getInstance().query(symbol, predicate);
				}
				if (rets != null) {
					if (rets instanceof String)
						reply = (String) rets;
					else
						reply = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(rets);
				}
				return;

			} else {

				Object rets = null;
				Object x = LookingGlass.symbols.get(symbol);
				if (x == null) {
					error = true;
					message = "No such symbol: " + symbol;
					return;
				}

				nano = System.nanoTime();
				if (x instanceof BloomFilter) {
					BloomFilter f = (BloomFilter) x;
					rets = f.mightContain(value);
				} else if (x instanceof Membership) {
					Membership f = (Membership) x;
					if (f.get(value) == null)
						rets = false;
					else
						rets = true;
				} else if (x instanceof SimpleSet) {
					SimpleSet f = (SimpleSet) x;
					if (f.query(value) == null)
						rets = false;
					else
						rets = true;
				} else if (x instanceof IsoTwo2Iso3) {
					IsoTwo2Iso3 f = (IsoTwo2Iso3) x;
					rets = f.query(value);
				} else if (x instanceof AdxGeoCodes) {
					AdxGeoCodes f = (AdxGeoCodes) x;
					rets = f.query(value);
				} else {
					NavMap f = (NavMap) x;
					rets = f.query(value);
				}
				nano = System.nanoTime() - nano;

				if (rets instanceof String)
					reply = (String) rets;
				else
					reply = mapper.writeValueAsString(rets);
			}
			return;
		} catch (Exception err) {
			error = true;
			message = err.toString();
		}
		message = "Timed out";
	}
}
