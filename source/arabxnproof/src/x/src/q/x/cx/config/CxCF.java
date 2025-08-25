package q.x.cx;

import java.util.Map;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.Connection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.annotation.JsonIgnore;
import q.x.px.Px;
import q.x.rtx.nx.state.tools.DbTools;

public enum CxCF{
	CONFIGURATION;
	protected static final Logger l = LoggerFactory.getLogger(CxCF.class);
	static Statement s;
	static Connection c;
	public static String region;
	static CxD d;
	public static CxCF getInstance(Map cx) throws Exception{
		Map sql = (Map)cx.get("sql");
		var driver = sql.get("jdbcdriver");
		if (driver == null) throw new Exception("jdbcdriver == null");
		Class.forName((String)driver);
		DriverManager.setLoginTimeout(20);
		var jdbc = sql.get("login");
		if (jdbc == null) throw new Exception("jdbc == null");
		region = (String)cx.get("region");
		if (region == null) throw new Exception("region == null");
		c = DriverManager.getConnection((String)jdbc);
		s = c.createStatement();
		if (cx.get("elk")==null) throw new Exception("elk==null"); 
		d = CxD.build((Map)cx.get("elk"));System.out.println("Cx DMP:"+d);
		String px = (String)cx.get("px");
		if(px != null && px.length() != 0){
			new Px(Integer.parseInt(px));
			l.info("Px port: {}", px);System.out.println("programmable exchange px on port:"+px);
		}
		return CONFIGURATION;
	}	
	public static CxCF getInstance(){return CONFIGURATION;}
	public static Connection getConnection(){return c;}
	public static String getRegion(){return region;}
	public Statement getStatement(){return s;}
}

class CxD{
	public String elastic_host;
	public String elastic_port;
	public String elastic_ssl_enabled;
	public String elastic_user;
	public String elastic_password;
	public String elastic_ca_path;
	public String simFile;
	public CxD(){}
	public static CxD build(Map m) throws Exception { 
		String s = DbTools.mapper.writeValueAsString(m);
		CxD e = DbTools.mapper.readValue(s, CxD.class);
		return e;
	}
	@JsonIgnore
	public int getPort() {
		if (elastic_port == null){return 9200;}
		if (elastic_port.startsWith("$")) {
			String test = System.getenv(elastic_port.substring(1));
			if(test == null)return 9200;			
			return Integer.parseInt(System.getenv(elastic_port.substring(1)));
		}
		else return Integer.parseInt(elastic_port);
	}
	@JsonIgnore
	public String getHost() {
		if (elastic_host == null) return "localhost";		
		if (elastic_host.startsWith("$")) {
			String name = elastic_host.substring(1);
			elastic_host = System.getenv(name);
			if (elastic_host == null) elastic_host = "localhost";
		}
		return elastic_host;
	}
	public boolean getElasticSslEnabled() {
		if (elastic_ssl_enabled == null) return false;
		if (elastic_ssl_enabled.startsWith("$")) {
			String name = elastic_ssl_enabled.substring(1);
			elastic_ssl_enabled = System.getenv(name);
		}
		if (elastic_ssl_enabled == null) return false;
		return Boolean.parseBoolean(elastic_ssl_enabled);
	}
	public String getElasticUser() {
		if (elastic_user.startsWith("$")) {
			String name = elastic_user.substring(1);
			elastic_user = System.getenv(name);
		}
		return elastic_user;
	}
	public String getElasticPassword() {
		if (elastic_password.startsWith("$")) {
			String name = elastic_password.substring(1);
			elastic_password = System.getenv(name);
		}
		return elastic_password;
	}
	public String getElasticCaPath() {
		if (elastic_ca_path.startsWith("$")) {
			String name = elastic_ca_path.substring(1);
			elastic_ca_path = System.getenv(name);
		}
		return elastic_ca_path;
	}
}
