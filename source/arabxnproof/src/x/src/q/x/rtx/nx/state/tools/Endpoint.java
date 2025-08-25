package q.x.rtx.nx.state.tools;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.AbstractHandler;

public class Endpoint extends AbstractHandler
{
    String content;
    public Endpoint() throws Exception{}
    @Override
    public void handle( String target,
                        Request baseRequest,
                        HttpServletRequest request,
                        HttpServletResponse response ) throws IOException,
            ServletException
    {
        StringBuilder sb = new StringBuilder();
        sb.append("target: ");
        sb.append(target);
        sb.append("\n");
        sb.append("Local Address: ");
        sb.append(request.getServerName());
        sb.append("\n");
        System.out.println(sb.toString());
        response.setContentType("text/plain;");
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().println(sb.toString());
        baseRequest.setHandled(true);
    }
    public static void main( String[] args ) throws Exception
    {
        int port = 8080;
        System.out.println("Endpint is starting on port: " + port);
        Server server = new Server(port);
        server.setHandler(new Endpoint());
        server.start();
        server.join();
    }
}
