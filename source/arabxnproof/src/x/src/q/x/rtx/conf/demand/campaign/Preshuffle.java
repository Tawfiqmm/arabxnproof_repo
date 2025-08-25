package q.x.rtx.conf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import q.x.rtx.nx.state.tools.XORShiftRandom;

public enum Preshuffle {
    INSTANCE;
    volatile List<List<Campaign>> list = new ArrayList<List<Campaign>>();
    XORShiftRandom xor = new XORShiftRandom();
    public static Preshuffle getInstance(){return INSTANCE;}
    public void compile() {
        list.clear();
        List<Campaign> org = RTxCF.getInstance().getCampaignsList();
        for (int i=0; i<org.size();i++) {
            List<Campaign> x = new ArrayList<Campaign>(org);
            Collections.shuffle(x);
            list.add(x);
        }
    }
    public List<Campaign> getPreShuffledCampaignList() {
        int x = xor.random(list.size());
        if (list.size()==0)return null;
        return list.get(x);
    }
}
