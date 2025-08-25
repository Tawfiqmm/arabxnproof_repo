package q.x.rtx.commands;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.config.Config;
import com.hazelcast.nio.serialization.ClassDefinition;
import com.hazelcast.nio.serialization.ClassDefinitionBuilder;
import com.hazelcast.nio.serialization.Portable;
import com.hazelcast.nio.serialization.PortableReader;
import com.hazelcast.nio.serialization.PortableWriter;
import q.x.rtx.qps.Controller;
import q.x.rtx.probe.Probe;
import q.x.rtx.nx.cache.shared.PortableJsonFactory;
import q.x.rtx.nx.state.tools.DbTools;

public class Echo extends BasicCommand implements Portable {
	public static final int CLASS_ID = 2;
	public List<String> campaigns = new ArrayList();
	public int percentage;
	public boolean stopped;
	public long request;
	public long bid;
	public long nobid;
	public long win;
	public long error;
	public long handled;
	public long unknown;
	public int loglevel;
	public long clicks;
	public long pixels;
	public double adspend;
	public double qps;
	public List<Double> avgx = new ArrayList();
	public long fraud;
	public List<Integer>threads = new ArrayList();
	public List<String> memory = new ArrayList();
	public List<String> freeDisk = new ArrayList();
	public List<String> cpu = new ArrayList();
	public List<Map>exchanges;
	public Probe probe;
	public String ipaddress;
	public boolean leader;
	public long lastupdate;
	public long total;
	public int cores;
	public int ncampaigns;
	public int ecampaigns;
	public boolean nobidreason;
	public List<Map<String,String>> events = new ArrayList();
	public transient String json;
	public static void registerWithHazelCast(ClientConfig config) {
        config.getSerializationConfig().addPortableFactory(PortableJsonFactory.FACTORY_ID, new PortableJsonFactory());
        ClassDefinitionBuilder portableEchoClassBuilder = new ClassDefinitionBuilder(PortableJsonFactory.FACTORY_ID, Echo.CLASS_ID);
		portableEchoClassBuilder.addUTFField("json");
		ClassDefinition portableEchoClassDefinition = portableEchoClassBuilder.build();
	    config.getSerializationConfig().addClassDefinition(portableEchoClassDefinition);
	}
	public static void registerWithHazelCast(Config config) {
		config.getSerializationConfig().addPortableFactory(PortableJsonFactory.FACTORY_ID, new PortableJsonFactory());
	    ClassDefinitionBuilder portableEchoClassBuilder = new ClassDefinitionBuilder(PortableJsonFactory.FACTORY_ID, Echo.CLASS_ID);
	    portableEchoClassBuilder.addUTFField("json");
		ClassDefinition portableEchoClassDefinition = portableEchoClassBuilder.build();
		config.getSerializationConfig().addClassDefinition(portableEchoClassDefinition);
	}
	public Echo() {
		super();
		cmd = Controller.ECHO;
		status = "ok";
	}
	public Echo(String s) {
		super(s);
		cmd = Controller.ECHO;
		status = "ok";
	}
	public String toJson() {
		try {
			return DbTools.mapper.writer().withDefaultPrettyPrinter().writeValueAsString(this);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		return null;
	}
	public static void main(String [] args) {
		Echo e = new Echo();
		System.out.println(e);
	}

	@Override
	public int getFactoryId() {
		return PortableJsonFactory.FACTORY_ID;
	}

	@Override
	public int getClassId() {
		 return CLASS_ID;
	}
	@Override
	public void writePortable(PortableWriter writer) throws IOException {
		json = DbTools.mapper.writeValueAsString(this);
		writer.writeUTF("json",json);
	}
	@Override
	public void readPortable(PortableReader reader) throws IOException {
		json = reader.readUTF("json");
		Echo e = DbTools.mapper.readValue(json, Echo.class);
		for (String c : e.campaigns){campaigns.add(c);}
		for(Map<String,String> m : e.events){events.add(m);}
		timestamp = e.timestamp;
		name = e.name;
		percentage = e.percentage;
		stopped = e.stopped;
		request = e.request;
		bid = e.bid;
		nobid = e.nobid;
		win = e.win;
		error = e.error;
		handled = e.handled;
		unknown = e.unknown;
		loglevel = e.loglevel;
		clicks = e.clicks;
		pixels = e.pixels;
		adspend = e.adspend;
		qps = e.qps;
		avgx = e.avgx;
		fraud = e.fraud;
		threads = e.threads;
		memory = e.memory;
		freeDisk = e.freeDisk;
		cpu = e.cpu;
		ipaddress = e.ipaddress;
		leader = e.leader;
		lastupdate = e.lastupdate;
		total = e.total;
		cores = e.cores;
		ncampaigns = e.ncampaigns;
		ecampaigns = e.ecampaigns;
		nobidreason = e.nobidreason;
		events = e.events;
		probe = e.probe;
		exchanges = e.exchanges;
	}
}
