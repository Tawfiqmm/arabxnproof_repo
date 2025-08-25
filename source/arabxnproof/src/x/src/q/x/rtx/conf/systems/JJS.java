package q.x.rtx.conf;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;

public class JJS{
	static ScriptEngine engine = new ScriptEngineManager().getEngineByName("nashorn");
	public JJS(){}
	public JJS(String init, String exec) throws Exception {
		engine.eval(init);
		engine.eval(exec);
	}
	public Object callInit(Object in) throws Exception {
        return engine.eval("init("+in+");");
	}
	public Object callExec(Object in) throws Exception{
		String str = ("exec("+in+");");
		System.out.println(str);
		return engine.eval("exec("+in+");");
	}
	public Object exec(String str) throws Exception{return engine.eval(str);}
}
