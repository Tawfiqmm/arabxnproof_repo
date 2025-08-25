package q.x.rtx.filter.blocks;

import q.x.rtx.qps.SelectedCreative;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Creative;
import q.x.rtx.conf.Weighted;
import q.x.rtx.format.text.json.openrtb.v25.BidRequest;
import q.x.rtx.nx.state.tools.AmalgamatedKey;
import org.slf4j.LoggerFactory;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class WeightedSelector extends LookingGlass {
    Map<String,Map<String,Integer>> wMap = new ConcurrentHashMap<String, Map<String, Integer>>();
    public WeightedSelector(String name) {
        logger = LoggerFactory.getLogger(WeightedSelector.class);
        symbols.put(name,this);
    }
    public void addWeight(String item) throws Exception {
       String [] parts = item.split(",");
       if (parts.length != 2) {
           throw new Exception("WeightedSelector requires a K/V entry");
       }
       String key = parts[0];
       String [] weights = parts[1].split(";");
       Map<String,Integer> m = new HashMap<String, Integer>();
       for (int i=0; i<weights.length;i++) {
           parts = weights[i].split("=");
           if (parts.length != 2) {
               throw new Exception("WeightedSelector requires weights in K=V; pairs");
           }
           try {
               Integer weight = Integer.parseInt(parts[1]);
               if (weight <= 1)
                   throw new Exception("WeightedSelector requires a weight of >= 1, not " + weights[i]);
               m.put(parts[0], weight);
           } catch (Exception error) {
               throw new Exception("WeightedSelector requires weights in K=INTEGER; pairs");
           }
       }
       wMap.put(key,m);
    }
    public Map<String,Integer> getWeight(String key) {
        Map<String, Integer> m = wMap.get(key);
        return m;
    }
    public static SelectedCreative applyAlgorithm(BidRequest br, List<SelectedCreative> list) throws Exception {
        Campaign c = list.get(0).getCampaign();
        if (c.weights == null)return list.get(0);
        String crid = c.weights.next();
        for (int i=0;i<list.size();i++) {
            SelectedCreative cr = list.get(i);
            if (cr.impid.equals(crid))
                return cr;
        }
        return null;
    }
    public static SelectedCreative applyAlgorithmTBD(BidRequest br, List<SelectedCreative> list) throws Exception {
        SelectedCreative sc = list.get(0);
        Campaign c = sc.getCampaign();
        Creative cr = sc.getCreative();
        String algorithm = c.algorithm;
        if (algorithm == null){return sc;}
        if (algorithm == "fixed"){return weightedPickHeavy(list);}
        Object ws = symbols.get(algorithm);
        if (ws == null) {
            if (cr.subCreatives == null)
                return list.get(0);
            else {
                logger.error("Error obtaining algorithm {} for campaign {}, choosing the deault", c.algorithm, c.name);
                return sc;
            }
        }
        ProportionalRandomCollection rc = (ProportionalRandomCollection)ws;
        if (rc == null) {
            logger.error("Error obtaining algorithm {} for campaign {}, choosing the deault", c.algorithm, c.name);
            return sc;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < c.algorithmKeys.size(); i++) {
            String key = c.algorithmKeys.get(i);
            key = AmalgamatedKey.asString(br.getNode(key));
            sb.append(key);
        }
        String key = sb.toString();
        String creativeName = rc.next(key);
        if (creativeName != null) {
            Creative copy = cr.copy();
            copy.adm = cr.subCreatives.get(creativeName).adm;
            copy.vasturl = cr.vasturl;
            copy.impid = cr.subCreatives.get(creativeName).impid;
            sc.impid = copy.impid;
            sc.setCreative(copy);
        }
        return sc;
    }
    public static void weightedSort2(List<Weighted> values) {
        int total = 0;
        for (int i=0;i<values.size(); i++) {
            total += values.get(i).getWeight();
        }
        List<Weighted> remaining = new ArrayList<Weighted>(values);
        int which = 0;
        do {
            Random rr = new Random();
            int random = rr.nextInt(total -  1) + 1;
            Weighted picked = null;
            int pos = 0;
            for (int i=0;i<remaining.size();i++) {
                Weighted v = remaining.get(i);
                if (pos + v.getWeight() > random) {
                    picked = v;
                    break;
                }
                pos += v.getWeight();
            }
            remaining.remove(picked);
            total -= picked.getWeight();
            values.set(which++,picked);
        } while (!remaining.isEmpty());
    }
    public static SelectedCreative weightedPickHeavy(List<SelectedCreative> values) {
        int total = 0;
        for (int i=0;i<values.size(); i++) {
            total += values.get(i).getWeight();
        }
        List<SelectedCreative> remaining = new ArrayList<SelectedCreative>(values);
        int which = 0;
        int random = (int) (Math.random() * total);
        SelectedCreative picked = null;
        int pos = 0;
        for (int i=0;i<remaining.size();i++) {
            SelectedCreative v = remaining.get(i);
            if (pos + v.getWeight() > random) {
                picked = v;
                break;
            }
            pos += v.getWeight();
        }
        remaining.remove(picked);
        total -= picked.getWeight();
        return picked;
    }
    @Override
    public long getMembers() {
    	return wMap.size();
    }
}
