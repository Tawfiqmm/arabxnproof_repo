package q.x.px;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.*;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.MissingNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class Packaging {
	public int id;
	public String customer_id ="root";	
	public String name;
	public String description ="";	
	public String status = "";
	public String type = "";
	public String floor = "";
	public Packaging() {}
}
