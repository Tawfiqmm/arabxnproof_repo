package q.x.rtx.conf;

import java.util.ArrayList;
import java.util.List;
public enum ExpireKeys {
    INSTANCE;
    private static volatile List<String> spec = new ArrayList<>();
    private static volatile List<String> expiry = new ArrayList<>();
    private static volatile List<String> tus = new ArrayList<>();
    private static final String SPEC = "SPEC";
    private static final String EXPIRY = "EXPIRY";
    private static final String TU = "TU";
    public static ExpireKeys getInstance() {
        if(spec.size()==0){compile(128);}
        return INSTANCE;
    }
    public static void compile(int size) {
        for (int i = spec.size(); i < size; i++) {
            spec.add(SPEC + i);
            expiry.add(EXPIRY + i);
            tus.add(TU + i);
        }
    }
    public String getSpecKey(int i) {
        if(i > spec.size())compile(i + 16);
        return spec.get(i);
    }
    public String getExpireKey(int i) {
        if(i > spec.size())compile(i + 16);
        return expiry.get(i);
    }
    public String getTimeUnitKey(int i) {
        if(i > spec.size())compile(i + 16);
        return tus.get(i);
    }
}
