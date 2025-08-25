package q.x.rtx.commands;

import q.x.rtx.qps.Controller;

public class AddSSP extends BasicCommand {
    public AddSSP() {
        super();
        cmd = Controller.ADD_METASSP;
        status = "ok";
        msg = "An SSP is being added from the system";
        name = "AddSSP";
    }
    public AddSSP(String to, String id, String json) {
        super(to);
        this.id = id;
        target = json;
        cmd = Controller.ADD_METASSP;
        status = "ok";
        name = "AddSSP";
    }
}
