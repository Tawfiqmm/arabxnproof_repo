package q.x.rtx.commands;

import q.x.rtx.qps.Controller;
import q.x.rtx.conf.RTxCF;

public class HeartBeat extends BasicCommand {

    public int port;
    public HeartBeat() {
        this.from = RTxCF.instanceName;
        this.target = RTxCF.getIpAddress();
        this.logtype = "heartbeat";
        this.cmd = Controller.HEARTBEAT;
        this.port = RTxCF.getInstance().swarmPort;
        this.timestamp = System.currentTimeMillis();
    }

}
