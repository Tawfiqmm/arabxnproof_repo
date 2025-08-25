package q.x.rtx.conf;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.*;

public class DayPart {
    static ObjectMapper mapper = new ObjectMapper();
    static final List<String> DAYSOFWEEK = new ArrayList<>();
    static{
        DAYSOFWEEK.add("sunday");
        DAYSOFWEEK.add("monday");
        DAYSOFWEEK.add("tuesday");
        DAYSOFWEEK.add("wednesday");
        DAYSOFWEEK.add("thursday");
        DAYSOFWEEK.add("friday");
        DAYSOFWEEK.add("saturday");
    }
    transient Set<Integer> parts = new HashSet();
    Map<String,List<Integer>> map;
    public DayPart() {}
public DayPart(String data) throws Exception{map = mapper.readValue(data, Map.class);init();}
    protected void init() {
        for (int i=0;i<DAYSOFWEEK.size();i++) {
            List<Integer> list = map.get(DAYSOFWEEK.get(i));
            for (int time=0;time<list.size();time++) {
                int hour = list.get(time);
                if (hour == 1){parts.add((i*24)+time);}
            }
        }
    }
    public boolean isActive() {
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        int dayOfWeek = c.get(Calendar.DAY_OF_WEEK) - 1;
        int thisHourOfDay = c.get(Calendar.HOUR_OF_DAY);
        int hour = 24 * dayOfWeek + thisHourOfDay;
        if (parts.contains(hour)) return true;
        return false;
    }
}
