package q.x.px;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import q.x.cx.CxC;
import q.x.rtx.qps.RTx;
import q.x.rtx.commands.BasicCommand;
import q.x.rtx.nx.cache.shared.BidCachePool;
import q.x.rtx.nx.cache.shared.TokenData;
import q.x.rtx.nx.state.tools.XORShiftRandom;

public class PxC implements Serializable {
    public static final String GetStatus = "GetStatus#";
    public static final String StartBidder = "StartBidder#";
    public static final String StopBidder = "StopBidder#";
    public static final String Refresh = "Refresh#";
    public static final String Ping = "Ping#";
    public static final String GetPrice = "GetPrice#";
    public static final String SetPrice = "SetPrice#";
    public static final String GetBudget = "GetBudget#";
    public static final String SetBudget = "SetBudget#";
    public static final String GetValues = "GetValues#";
    public static final String GetExecution = "GetExecution#";
    public static final String GetCampaignGraph = "GetCampaignGraph#";
    public static final String GetCreativeGraph = "GetCreativeGraph#";        
    public static final String Update = "Update#";
    public static final String Delete = "Delete#";
    public static final String GetJson = "GetJson#";
    public static final String Future = "Future#";
    public static final String GetCampaign = "GetCampaign#";
    public static final String GetReason = "GetReason#";
    public static final String Add = "AddCampaign#";
    public static final String ListCampaigns = "ListCampaigns#";
    public static final String ConfigureAws = "ConfigureAws#";
    public static final String Unknown = "Unknown#";
    public static final String SpendRate = "GetSpendRate#";
    public static final String Dump = "Dump#";
    public static final String GetBiddersStatus = "GetBiddersStatus#";
    public static final String SetWeights = "SetWeights#";
    public static final String GetWeights = "GetWeights#";
    public static final String GetAccounting = "GetAccounting#";
    public static final String  SQLLIST_CAMPAIGNS = "SQLListCampaigns#";
    public static final String SQLGET_NEW_CAMPAIGN = "SQLGetNewCampaign#";
    public static final String SQLGET_NEW_TARGET = "SQLGetNewTarget#";
    public static final String SQLGET_NEW_CREATIVE = "SQLGetNewCreative#";
    public static final String SQLGET_NEW_RULE = "SQLGetNewRule#";
    public static final String SQLLIST_CREATIVES = "SQLListCreatives#";
    public static final String SQLADD_NEW_CAMPAIGN= "SQLAddNewCampaign#";
    public static final String SQLDELETE_CAMPAIGN= "SQLDeleteCampaign#";
    public static final String SQLGET_CAMPAIGN= "SQLGetCampaign#";
    public static final String SQLADD_NEW_RULE= "SQLAddNewRule#";
    public static final String SQLLIST_RULES= "SQLListRules#";
    public static final String SQLGET_RULE = "SQLGetRule#";
    public static final String SQLDELETE_RULE = "SQLDeleteRule#";
    public static final String SQLADD_NEW_TARGET = "SQLAddNewTarget#";
    public static final String SQLDELETE_TARGET = "SQLDeleteTarget#";
    public static final String SQLLIST_TARGETS = "SQLListTargets#";
    public static final String SQLGET_TARGET = "SQLGetTarget#";
    public static final String SQLADD_NEW_CREATIVE = "SQLAddNewCreative#";
    public static final String SQLGET_CREATIVE = "SQLGetCreative#";
    public static final String SQLDELETE_CREATIVE = "SQLDeleteCreative#";
    public static final String MACROSUB = "MacroSub#";
    public static final String LIST_BIGDATA = "ListBigData#";
    public static final String DELETE_SYMBOL = "DeleteSymbol#";
    public static final String QUERY_SYMBOL = "QuerySymbol#";
    public static final String LIST_MACROS = "ListMacros#";
    public static final String GET_TOKEN = "GetToken#";
    public static final String GET_REGISTER = "GetRegister#";
    public static final String GET_USER = "SQLGetUser#";
    public static final String SET_USER = "SQLAddNewUser#";
    public static final String SQLDELETE_USER = "SQLDeleteUser#";
    public static final String SQLLIST_USERS = "SQLListUsers#";
    public static final String SQLLIST_AFFILIATES = "SQLListAffiliates#";
    public static final String SQLGET_AFFILIATES = "SQLGetAffiliate#";
    public static final String SQLDELETE_AFFILIATE = "SQLDeleteAffiliate#";
    public static final String SQLADD_AFFILIATE = "SQLAddNewAffiliate#";
    public static final String CREATIVESAVAILABLE = "CREATIVESAVAILABLE#";
    public static final String PROBE = "PROBE#";
    public static final String SQLGET_NEW_SITE = "SQLGetNewSite#";
    public static final String SQLGET_NEW_ADUNIT = "SQLGetNewAdunit#";    
    public static final String SQLGET_NEW_DEAL = "SQLGetNewDeal#";    
    public static final String SQLGET_NEW_PACKAGE = "SQLGetNewPackage#";
    public static final String SQLADD_NEW_SITE= "SQLAddNewSite#";    
    public static final String SQLADD_NEW_ADUNIT= "SQLAddNewAdunit#";
    public static final String SQLADD_NEW_DEAL= "SQLAddNewDeal#";    
    public static final String SQLADD_NEW_PACKAGE= "SQLAddNewPackage#";
    public static final String SQLLIST_SITES= "SQLListSites#";
    public static final String SQLLIST_ADUNITS= "SQLListAdunits#";
    public static final String SQLLIST_DEALS= "SQLListDeals#";
    public static final String SQLLIST_PACKAGES= "SQLListPackages#";
    public static final String SQLGET_SITE = "SQLGetSite#";
    public static final String SQLGET_ADUNIT = "SQLGetAdunit#";
    public static final String SQLGET_DEAL = "SQLGetDeal#";
    public static final String SQLGET_PACKAGE = "SQLGetPackage#";
    public static final String SQLDELETE_SITE = "SQLDeleteSite#";          
    public static final String SQLDELETE_ADUNIT = "SQLDeleteAdunit#";          
    public static final String SQLDELETE_DEAL = "SQLDeleteDeal#";      
    public static final String SQLDELETE_PACKAGE = "SQLDeletePackage#"; 
    static final Logger logger = LoggerFactory.getLogger(PxC.class);
    public Boolean error = false;
    public String message;
    public long timestamp = System.currentTimeMillis();
    public Boolean async = null;
    public String s = null;
    public String token = null;
    public String command = null;
    public Map map = null;
    public String customer;
    protected static final ObjectMapper mapper = new ObjectMapper();
    static {
        mapper.setSerializationInclusion(Include.NON_NULL);
    	mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    }
    public List<RefreshList> refreshList = null;
    protected static ConcurrentHashMap<String, BasicCommand> responses = new ConcurrentHashMap();
    protected static volatile Map<String, BasicCommand> futures = new HashMap<String, BasicCommand>();
    static volatile XORShiftRandom random = new XORShiftRandom();
    public String getBidder(){return bidder;}
    public void setBidder(String bidder){this.bidder = bidder;}
    public String getType(){return type;}
    public void setType(String type){this.type = type;}
    public String getCampaign(){return campaign;}
    public void setCampaign(String campaign) {this.campaign = campaign;}
    public void setCreative(String creative){this.creative = creative;}
    public String getCreative(){return creative;}
    protected String bidder;
    protected String type;
    protected String campaign;
    protected String creative;
    protected TokenData tokenData;
    public PxC(){}
    public static PxC instantiate(String ip, String data) throws Exception {
        logger.info("From IP: {}, size: {}, command: {}", ip, data.length(), data);
        int i = data.indexOf("\"type");
        int j = data.substring(i).indexOf("#");
        String token = data.substring(i + 8, i + j + 1).replaceAll("\"", "");
        PxC pxc = null;
        boolean rl = false;
        boolean rbc = false;
        switch(token){
            case Ping:
                pxc = mapper.readValue(data, PingCmd.class);
                break;
            case GetPrice:
                pxc = mapper.readValue(data, GetPriceCmd.class);
                break;
            case SetPrice:
                pxc = mapper.readValue(data, SetPriceCmd.class);
                rl = true;
                break;
            case GetBudget:
                pxc = mapper.readValue(data, GetBudgetCmd.class);
                break;
            case SetBudget:
                pxc = mapper.readValue(data, SetBudgetCmd.class);
                rl = true;
                break;
            case GetValues:
                pxc = mapper.readValue(data, GetValuesCmd.class);
                break;
            case GetExecution:
                pxc = mapper.readValue(data, GetExecutionCmd.class);
                break;   
                
            case GetCampaignGraph:
                pxc = mapper.readValue(data, GetCampaignGraphCmd.class);
                break;
                
            case GetCreativeGraph:
                pxc = mapper.readValue(data, GetCreativeGraphCmd.class);
                break;                                 
                     
            case Delete:
                pxc = mapper.readValue(data, DeleteCmd.class);
                rl = true;
                break;
            case GetCampaign:
                pxc = mapper.readValue(data, GetCampaignCmd.class);
                break;
            case ListCampaigns:
                pxc = mapper.readValue(data, ListCampaignsCmd.class);
                break;
            case GetReason:
                pxc = mapper.readValue(data, GetReasonCmd.class);
                break;
            case Add:
                pxc = mapper.readValue(data, AddCampaignCmd.class);
                rl = true;
                break;
            case ConfigureAws:
            	System.out.println("------>"+data);
                pxc = mapper.readValue(data, ConfigureAwsObjectCmd.class);
                rbc = true;
                break;
            case Future:
                pxc = mapper.readValue(data, FutureCmd.class);
                break;
            case SpendRate:
                pxc = mapper.readValue(data, GetSpendRateCmd.class);
                break;
            case GetBiddersStatus:
                pxc = mapper.readValue(data, GetBiddersStatusCmd.class);
                break;
            case SetWeights:
                pxc = mapper.readValue(data, SetWeightsCmd.class);
                rl = true;
                break;
            case GetWeights:
                pxc = mapper.readValue(data, GetWeightsCmd.class);
                break;
            case Refresh:
            	pxc = mapper.readValue(data, RefreshCmd.class);
            	rl = true;
            	break;
            case GetAccounting:
            	pxc = mapper.readValue(data,  GetAccountingCmd.class);
            	break;
            case SQLLIST_CAMPAIGNS:
            	pxc = mapper.readValue(data, SQLListCampaigns.class);
            	break;
            case SQLGET_NEW_CAMPAIGN:
            	pxc = mapper.readValue(data, SQLGetNewCampaignCmd.class);
            	break;
            case SQLGET_NEW_TARGET:
            	pxc = mapper.readValue(data, SQLGetNewTargetCmd.class);
            	break;
            case SQLGET_NEW_RULE:
            	pxc = mapper.readValue(data, SQLGetNewRuleCmd.class);
            	break;
            case SQLLIST_CREATIVES:
            	pxc = mapper.readValue(data, SQLListCreatives.class);
            	break;
            case SQLGET_NEW_CREATIVE:
                pxc = mapper.readValue(data, SQLGetNewCreativeCmd.class);
                break;
            case SQLADD_NEW_CAMPAIGN:
            	pxc = mapper.readValue(data, SQLAddNewCampaignCmd.class);
            	break;
            case SQLDELETE_CAMPAIGN:
            	pxc = mapper.readValue(data, SQLDeleteCampaignCmd.class);
            	rl = true;
            	break;
            case SQLGET_CAMPAIGN:
            	pxc = mapper.readValue(data, SQLGetCampaignCmd.class);
            	break;
            case SQLADD_NEW_RULE:
            	pxc = mapper.readValue(data, SQLAddNewRuleCmd.class);
            	rl = true;
            	break;
            case SQLLIST_RULES:
            	pxc = mapper.readValue(data, SQLListRulesCmd.class);
            	break;
            case SQLGET_RULE:
            	pxc = mapper.readValue(data, SQLGetRuleCmd.class);
            	break;
            case SQLDELETE_RULE:
            	pxc = mapper.readValue(data, SQLDeleteRuleCmd.class);
            	rl = true;
            	break;
            case SQLADD_NEW_TARGET:
            	pxc = mapper.readValue(data, SQLAddNewTargetCmd.class);
            	rl = true;
            	break;
            case SQLDELETE_TARGET:
            	pxc = mapper.readValue(data, SQLDeleteTargetCmd.class);
            	rl = true;
            	break;
            case SQLLIST_TARGETS:
            	pxc = mapper.readValue(data, SQLListTargetsCmd.class);
            	break;
            case SQLGET_TARGET:
            	pxc = mapper.readValue(data, SQLGetTargetCmd.class);
            	break;
            case SQLADD_NEW_CREATIVE:
            	System.out.println("\n\ntest = \"" + data + ";\n\n");
            	pxc = mapper.readValue(data, SQLAddNewCreativeCmd.class);
            	rl = true;
            	break;
            case SQLGET_CREATIVE:
            	pxc = mapper.readValue(data, SQLGetCreativeCmd.class);
            	break;
            case SQLDELETE_CREATIVE:
            	pxc = mapper.readValue(data, SQLDeleteCreativeCmd.class);
            	rl = true;
            	break;
            case MACROSUB:
            	pxc = mapper.readValue(data, MacroSubCmd.class);
            	break;
            case LIST_BIGDATA:
            	pxc = mapper.readValue(data, ListBigDataCmd.class);
            	break;
            case DELETE_SYMBOL:
            	pxc = mapper.readValue(data, DeleteSymbolCmd.class);
            	rl = true;
            	break;
            case QUERY_SYMBOL:
            	pxc = mapper.readValue(data, QuerySymbolCmd.class);
            	rl = true;
            	break;
            case LIST_MACROS:
            	pxc = mapper.readValue(data, ListMacrosCmd.class);
            	rl = true;
            	break;
            case GET_TOKEN:
            	pxc = mapper.readValue(data, GetTokenCmd.class);
            	break;
            case GET_REGISTER:
            	pxc = mapper.readValue(data, GetRegisterCmd.class);
            	break;            	
            case GET_USER:
            	pxc = mapper.readValue(data, SQLGetUserCmd.class);
            	break;
            case SET_USER:
            	pxc = mapper.readValue(data, SQLAddNewUserCmd.class);
            	break;
            case SQLDELETE_USER:
            	pxc = mapper.readValue(data, SQLDeleteUserCmd.class);
            	break;
            case SQLLIST_USERS:
            	pxc = mapper.readValue(data,  SQLListUsersCmd.class);
            	break;
            case SQLLIST_AFFILIATES:
            	pxc = mapper.readValue(data, SQLListAffiliatesCmd.class);
            	break;
            case SQLADD_AFFILIATE:
            	pxc = mapper.readValue(data,  SQLAddAffiliateCmd.class);
            	break;
            case SQLDELETE_AFFILIATE:
            	pxc = mapper.readValue(data,  SQLDeleteAffiliateCmd.class);
            	break;
            case CREATIVESAVAILABLE:
                pxc = mapper.readValue(data, CreativesAvailable.class);
                break;
            case PROBE:
                pxc = mapper.readValue(data, GetProbeCmd.class);
                break;
            case SQLGET_NEW_SITE:
            	pxc = mapper.readValue(data, SQLGetNewSiteCmd.class);
            	break;
            case SQLGET_NEW_ADUNIT:
            	pxc = mapper.readValue(data, SQLGetNewAdunitCmd.class);
            	break;
            case SQLGET_NEW_DEAL:
            	pxc = mapper.readValue(data, SQLGetNewDealCmd.class);
            	break; 
            case SQLGET_NEW_PACKAGE:
            	pxc = mapper.readValue(data, SQLGetNewPackageCmd.class);
            	break;            	           	
            case SQLADD_NEW_SITE:
            	pxc = mapper.readValue(data, SQLAddNewSiteCmd.class);
            	rl = true;
            	break;
            case SQLADD_NEW_ADUNIT:
            	pxc = mapper.readValue(data, SQLAddNewAdunitCmd.class);
            	rl = true;
            	break;
            case SQLADD_NEW_DEAL:
            	pxc = mapper.readValue(data, SQLAddNewDealCmd.class);
            	rl = true;
            	break;
            case SQLADD_NEW_PACKAGE:
            	pxc = mapper.readValue(data, SQLAddNewPackageCmd.class);
            	rl = true;
            	break;
            case SQLLIST_SITES:
            	pxc = mapper.readValue(data, SQLListSitesCmd.class);
            	break;
            case SQLLIST_ADUNITS:
            	pxc = mapper.readValue(data, SQLListAdunitsCmd.class);
            	break;
            case SQLLIST_DEALS:
            	pxc = mapper.readValue(data, SQLListDealsCmd.class);
            	break; 
            case SQLLIST_PACKAGES:
            	pxc = mapper.readValue(data, SQLListPackagesCmd.class);
            	break; 
            case SQLGET_SITE:
            	pxc = mapper.readValue(data, SQLGetSiteCmd.class);
            	break;
            case SQLGET_ADUNIT:
            	pxc = mapper.readValue(data, SQLGetAdunitCmd.class);
            	break;
            case SQLGET_DEAL:
            	pxc = mapper.readValue(data, SQLGetDealCmd.class);
            	break;
            case SQLGET_PACKAGE:
            	pxc = mapper.readValue(data, SQLGetPackageCmd.class);
            	break;
            case SQLDELETE_SITE:
            	pxc = mapper.readValue(data, SQLDeleteSiteCmd.class);
            	rl = true;
            	break; 
            case SQLDELETE_ADUNIT:
            	pxc = mapper.readValue(data, SQLDeleteAdunitCmd.class);
            	rl = true;
            	break; 
            case SQLDELETE_DEAL:
            	pxc = mapper.readValue(data, SQLDeleteDealCmd.class);
            	rl = true;
            	break; 
            case SQLDELETE_PACKAGE:
            	pxc = mapper.readValue(data, SQLDeletePackageCmd.class);
            	rl = true;
            	break; 
            default:
                pxc = new UnknownCmd(token);
                pxc.error = true;
                pxc.message = "Unknown command: " + token;
                return pxc;
        }      
if(token.equals(GET_TOKEN) == false && token.equals(GET_REGISTER) == false){
        	if(pxc.token == null){
        		pxc.error = true;
        		pxc.message = "You did not supply a token (" + token + ")";
        		return pxc;
        	}
        	pxc.tokenData = BidCachePool.getInstance().getToken(pxc.token);
        	if(pxc.tokenData == null){
        		pxc.error = true;
        		pxc.message = "Token expired";
        		return pxc;
        	}
        	pxc.customer = pxc.tokenData.customer;
        }
        if(rbc){pxc = CxC.getInstance().sc(pxc, 45000);} 
else{if(rl){if(!RTx.isLeader()){pxc = CxC.getInstance().sc(pxc, 45000);}else pxc.execute();}else{pxc.execute();}}
        if(pxc instanceof FutureCmd){pxc = ((FutureCmd) pxc).pxc;}
        return pxc;
    }
    public String toJson() throws Exception{try{return mapper.writeValueAsString(this);}catch(JsonProcessingException e){e.printStackTrace();}return null;}
    public void execute(){this.timestamp = System.currentTimeMillis();}
}
