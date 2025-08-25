package q.x.rtx.commands;

import java.util.UUID;
import com.fasterxml.jackson.databind.ObjectMapper;

public class BasicCommand {
	public String name = null;
	public Integer cmd = -1;
	public String from = "na";
	public String to = "*";
	public String id = UUID.randomUUID().toString();
	public String msg = "undefined";
	public String status = "ok";
	public String logtype = "status";
	public long timestamp;
	public double price;
	public String target = "na";
	public BasicCommand(){}
	public BasicCommand(String to){this.to = to;}
	@Override
	public String toString() {
		ObjectMapper mapper = new ObjectMapper();
		String jsonString;
		try{jsonString = mapper.writeValueAsString(this);
		} catch(Exception e){e.printStackTrace();return null;
		}
		return jsonString;
	}
	public void setTarget(String target){this.target = target;}
}
