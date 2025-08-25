package q.x.rtx.conf;

public class Deal  {
	public String id;
	public double price;
	public Deal(){}
	public Deal(String id, double price){this.id = id;this.price = price;}
	@Override 
	public boolean equals(Object who){Deal x = (Deal)who;return x.id.equals(id);}
	public String toString(){return "id: " + id + ", price: " + price;}
}
