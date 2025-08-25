package q.x.px;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import q.x.cx.CxCF;
import q.x.rtx.conf.Campaign;
import q.x.rtx.conf.Creative;

public class GetExecutionCmd extends PxC{
	public Double total_campaign_costs;
	public Double monthly;
	public Double weekly;	
	public Double daily;
	public Double hourly;							
	public Double cost_per_mille;
	public Double cost_per_click;
	public Double cost_per_acquisition;
	public Double cost_per_view;                                        
	public Double cost_per_completed_view;
	public Double costs_per_ssp;
	public Double costs_per_publisher;
	public Double costs_per_deal;
	public Double average_bid_price;
	public Double sum_of_bid_costs;
	public Double average_win_price; 
	public Double sum_of_win_costs;
	public Double third_party_costs;
	public Integer total_campaign_clicks;
	public Integer clicks_per_month;
	public Integer clicks_per_week;
	public Integer clicks_per_day;
	public Integer clicks_per_hour;
	public Integer clicks_per_ad;
	public Integer click_through_rate;
	public Integer clicks_per_publisher;
	public Integer clicks_on_ad;
	public Integer clicks_per_device;
	public Integer ad_impressions;
	public Integer total_conversions;
	public Integer bids;
	public Integer wins;
	public Integer lost;


	public String adtype;
	public List<Map> values;
	public GetExecutionCmd() {}
	public String toJson() throws Exception {
		return mapper.writeValueAsString(this);
	}
	@Override
	public void execute() {
		super.execute();
		refreshList = null;
		if (campaign != null)
			getCampaignData();
		else
			getAllData();
	}

	private void getAllData() {
		String select = null;
		values = new ArrayList<>();
		try {
			if (tokenData.isRootSuperUser())
				select = "select * from campaigns";
			else
				select = "select * from campaigns where customer_id='" + tokenData.customer + "'";

			var conn = CxCF.getInstance().getConnection();
			var prep = conn.prepareStatement(select);
			ResultSet rs = prep.executeQuery();

			while (rs.next()) {
				int cid = rs.getInt("id");
				Campaign c = Campaign.getInstance(cid,tokenData);
				Map m = new HashMap<>();
				double total = 0;
				double daily = 0;
				double hourly = 0;
				String name = rs.getString("name");
				String customer = rs.getString("customer_id");
				if (c.budget != null) {
					if (c.budget.totalCost != null)
						total = c.budget.totalCost.getDoubleValue();
					if (c.budget.dailyCost != null)
						daily = c.budget.dailyCost.getDoubleValue();
					if (c.budget.hourlyCost != null)
						hourly = c.budget.hourlyCost.getDoubleValue();
				}
				m.put("total_value", total);
				m.put("daily_value", daily);
				m.put("hourly_value", hourly);
				m.put("id", cid);
				m.put("customer",customer);
				m.put("name", name);
				List creatives = new ArrayList();
				m.put("creatives",creatives);
				for (int i=0;i<c.creatives.size();i++) {
					Map mm = new HashMap();
					Creative cr = c.creatives.get(i);
					total = hourly = daily = 0;
					if (cr.budget.totalCost != null)
						total = cr.budget.totalCost.getDoubleValue();
					if (cr.budget.totalCost != null)
						daily = cr.budget.dailyCost.getDoubleValue();
					if (cr.budget.totalCost != null)
						hourly = cr.budget.hourlyCost.getDoubleValue();
					mm.put("total_value", total);
					mm.put("daily_value", daily);
					mm.put("hourly_value", hourly);
					mm.put("id", cr.id);
					mm.put("type", cr.type);
					creatives.add(mm);
				}
				values.add(m);
			}	
		} catch (Exception error) {
			this.error = true;
			message = error.toString();
		}
	}

	private void getCampaignData() {
		try {
			Campaign c = Campaign.getInstance(Integer.parseInt(campaign),tokenData);
			if (tokenData.isRootSuperUser() || tokenData.customer.equals(c.customer_id)) {
					total_campaign_costs = 1000.001;
					monthly = 100.000;
					weekly = 10.000;					
					daily = 1.000;														
                                        hourly = 0.100;
cost_per_mille=10.001;
cost_per_click=100.001;
cost_per_acquisition=100.001;
cost_per_view=100.001;                                        
cost_per_completed_view=100.001;
costs_per_ssp=100.001;
costs_per_publisher=100.001;
costs_per_deal=100.001;
average_bid_price=100.001;
sum_of_bid_costs=100.001;
average_win_price=100.001; 
sum_of_win_costs=100.001;
third_party_costs=100.001;


total_campaign_clicks=100000;
clicks_per_month=10000;
clicks_per_week=1000;
clicks_per_day=100;
clicks_per_hour=10;
clicks_per_ad=10;
click_through_rate=100;
clicks_per_publisher=100;
clicks_on_ad=1000;
clicks_per_device=100;
ad_impressions=1000;
total_conversions=100;
bids=100000;
wins=1000;
lost=10000;


			}
		} catch (Exception error) {
			this.error = true;
			message = error.toString();
		}
	}
}
