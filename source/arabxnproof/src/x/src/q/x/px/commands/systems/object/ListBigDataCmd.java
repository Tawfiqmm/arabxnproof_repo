package q.x.px;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import q.x.rtx.filter.blocks.LookingGlass;
import q.x.rtx.nx.cache.shared.BidCachePool;

public class ListBigDataCmd extends PxC{
	public List<Map<String,String>> catalog;
	public TreeMap<String,Integer> hazelcast;
	public ListBigDataCmd(){}
	public String toJson() throws Exception {
		return Px.mapper.writeValueAsString(this);
	}
	@Override
		public void execute() {
			super.execute();
			try {
				catalog = new ArrayList<>(); 
				TreeMap<String,Object> map = new TreeMap(LookingGlass.symbols); // sort it
				map.forEach((key,value)-> {
					String 	type = value.getClass().getName();
					Map<String,String> m = new HashMap<>();
					m.put("name", key);
					m.put("type",type);
					LookingGlass x = (LookingGlass)value;
					m.put("file", x.fileName);
					m.put("s3",x.s3);
					m.put("size", "" + x.getMembers());
					catalog.add(m);
					hazelcast = new TreeMap<>(BidCachePool.getStats());
				});
				return;
			} catch (Exception err) {
				error = true;
				message = err.toString();
			}
			error = true;
		}
}
