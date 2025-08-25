package q.x.rtx.filter.blocks;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Set;
import com.amazonaws.services.s3.model.S3Object;
import com.google.common.collect.Sets;

public class SimpleSet extends LookingGlass {
	Set<String> set = Sets.newHashSet();
	String message;
	public SimpleSet(String name, String file) throws Exception {
		symbols.put(name,set);
		fileName  = file;
		BufferedReader br = new BufferedReader(new FileReader(file));
		message = "Initialize Simple Membership: " + file + " as " + name;
		makeSet(br);
	}
	public SimpleSet(String name, S3Object object) throws Exception {
		symbols.put(name, this);
		s3 = object.getBucketName() + "/" + object.getKey();
		InputStream objectData = object.getObjectContent();
		BufferedReader br=new BufferedReader(new InputStreamReader(objectData));
		message = "Initialize Simple Membership: " + object.getBucketName() + " as " + name;
		makeSet(br);
	}
	void makeSet(BufferedReader br) throws Exception {
		String[] parts = null;
		int i;
		for (String line; (line = br.readLine()) != null;) {
			parts = eatquotedStrings(line);
			for (i = 0; i < parts.length; i++) {
				parts[i] = parts[i].replaceAll("\"", "");
			}
			set.add(parts[0]);
		}
		br.close();
	}
	public int size(){return set.size();}
	public Set<String> getSet(){return set;}
	@Override
	public long getMembers(){return set.size();}
}
