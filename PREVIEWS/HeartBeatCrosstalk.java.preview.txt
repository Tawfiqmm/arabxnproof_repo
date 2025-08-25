package q.x.rtx.commands;

import q.x.rtx.qps.Controller;
import q.x.rtx.conf.RTxCF;

public class HeartBeatCrosstalk extends BasicCommand {

    public HeartBeatCrosstalk() {
        this.from = RTxCF.instanceName;
        this.target = RTxCF.getIpAddress();
        this.logtype = "heartbeat-cx";
        this.cmd = Controller.HEARTBEAT_CROSSTALK;
        this.timestamp = System.currentTimeMillis();
    }

}
