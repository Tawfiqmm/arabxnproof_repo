package q.x.px;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.io.IOUtils;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.AbstractHandler;
import org.eclipse.jetty.server.session.SessionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Px implements Runnable{
	protected static final Logger l = LoggerFactory.getLogger(Px.class);
	Thread t;
	protected static int i;
	static final ObjectMapper mapper = new ObjectMapper();
	static {
		mapper.setSerializationInclusion(Include.NON_NULL);
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	}
	 public Px(int i) throws Exception{this.i = i;t = new Thread(this);t.start();Thread.sleep(500);}
	 public void run(){
		Server s = new Server(i);
		l.info("API ACCESS ON PORT: {}", i);
		H h = new H();
		SessionHandler sh = new SessionHandler();
		sh.setHandler(h);
		s.setHandler(sh);
		try{s.start();s.join();}catch(Exception e){e.printStackTrace();}
	} 
}

@MultipartConfig
class H extends AbstractHandler{
	protected static final ObjectMapper mapper = new ObjectMapper();
	static {
		mapper.setSerializationInclusion(Include.NON_NULL);
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	}
	@Override
public void handle(String s, Request rq, HttpServletRequest q, HttpServletResponse r) throws IOException, ServletException{
		r.addHeader("Access-Control-Allow-Origin", "*");
		r.addHeader("Access-Control-Allow-Credentials","true");
		r.addHeader("Access-Control-Allow-Headers","Content-Type");
		r.setContentType("text/html;charset=utf-8");
		r.setStatus(HttpServletResponse.SC_OK);
		HttpSession ht = q.getSession();
		ht.setAttribute("path", s);
		if(s.equals("/px")){
			r.setContentType("application/json;charset=utf-8");
			rq.setHandled(true);
			try{r.getWriter().println(PxC.instantiate(getIpAddress(q), IOUtils.toString(q.getInputStream(), "UTF-8")).toJson());}
			catch(Exception e){e.printStackTrace();r.setStatus(500);r.getWriter().println(e.toString());}
			return;
		}
		rq.setHandled(true);
		r.setStatus(404);
	}
public String getIpAddress(HttpServletRequest q){
		String ip = q.getHeader("x-forwarded-for");
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)){ip = q.getHeader("Proxy-Client-IP");}
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)){ip = q.getHeader("WL-Proxy-Client-IP");}
		if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)){ip = q.getRemoteAddr();}
		ip += ":" + q.getRemotePort();
		return ip;
	}
}
