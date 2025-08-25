package q.x.rtx.nx.state.tools;

import q.x.rtx.commands.BasicCommand;
import q.x.rtx.nx.mq.MessageListener;
import q.x.rtx.nx.mq.RTopic;

public class WatchLogs implements MessageListener<BasicCommand> {
    static String endpoint;
    public static void main(String[] args) throws Exception {
        String endpoint = "tcp://*:5580";
        int i = 0;
        WatchLogs tool = null;
        if (args.length > 0) {
            while (i < args.length) {
                if (args[i].equals("-endpoint")) {
                    endpoint = args[i + 1];
                    i += 2;
                } else {
                    System.err.println("Unknown directive: " + args[i]);
                    System.exit(1);
                }
            }
        }
        tool = new WatchLogs(endpoint);
    }
    public WatchLogs(String endpoint) throws Exception {
        RTopic responses = new RTopic(endpoint);
        responses.subscribe("commands");
        responses.addListener(this);
    }
    @Override
    public void onMessage(String channel, BasicCommand msg) {
        try {
            String content = DbTools.mapper
                    .writer()
                    .withDefaultPrettyPrinter()
                    .writeValueAsString(msg);
            System.out.println("<<<<<" + content);
        } catch (Exception error) {
            error.printStackTrace();
        }
    }
}
