package q.x.rtx.nx.cache.shared;

import java.io.Serializable;

public class TokenData implements Serializable {
	public String customer;
	public String username;
	public String role;
	public TokenData(){}
	public TokenData(String customer, String username, String role) {
		this.customer = customer;
		this.username = username;
		this.role = role;
	}
	public String getShadowCustomer(){return customer;}
	public static String getInstance(TokenData d){return null;}
	public boolean isRootSuperUser() {
	if (customer.equals("root") && role.equals("superuser"))return true;
		return false;
	}
	public boolean isAuthorized(String cid) {
		if (isRootSuperUser())return true;
		if (cid.equals(customer))return true;
		return false;
	}	
}
