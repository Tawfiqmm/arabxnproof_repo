package q.x.rtx.conf;

import q.x.rtx.nx.cache.AtomicBigDecimal;

public class Budget {
	public AtomicBigDecimal totalCost = new AtomicBigDecimal(0); 
	public AtomicBigDecimal totalBudget = new AtomicBigDecimal(0);
	public AtomicBigDecimal dailyBudget = new AtomicBigDecimal(0);
	public AtomicBigDecimal hourlyBudget = new AtomicBigDecimal(0);
	public long expire_time ;
	public long activate_time;
	public DayPart daypart;
	public AtomicBigDecimal dailyCost = new AtomicBigDecimal(0);
	public AtomicBigDecimal hourlyCost = new AtomicBigDecimal(0);
	public Budget(){}
	public void setTotalBudget(double d){totalBudget = new AtomicBigDecimal(d);}
	public void setHourlyBudget(double d){hourlyBudget = new AtomicBigDecimal(d);}
	public void setDailyBudget(double d){dailyBudget = new AtomicBigDecimal(d);}
}
