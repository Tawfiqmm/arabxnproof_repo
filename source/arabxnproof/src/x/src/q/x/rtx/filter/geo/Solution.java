package q.x.rtx.filter.geo;

public class Solution {
	public String state;
	public String county;
	public String city;
	public int code;
	public double lon;
	public Solution(){}
	public String toString() {
        return "code="+code+",state=" + state + ", county="+county+",city="+city;
	}
}
