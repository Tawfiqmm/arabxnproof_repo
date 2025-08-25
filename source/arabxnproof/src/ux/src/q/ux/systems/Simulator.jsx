import React, { useState, useEffect } from 'react';
import axios from 'axios';
import http from "stream-http";
import Endpoint from './simulator/Endpoint';
import Bideditor from './simulator/Bideditor';
import Windisplay from './simulator/Windisplay';
import { Logo, Tips, SampleBanner, SampleVideo, SampleAudio, SampleNative, Clipboard } from './simulator/Utils';
import { SSL_OP_LEGACY_SERVER_CONNECT } from "constants-browserify";
import { usePX } from "../../PX";

const httpAgent = new http.Agent({ keepAlive: true });
const axiosInstance = axios.create({
  httpAgent,  // httpAgent: httpAgent -> for non es6 syntax
});
const cannedResponse = {"response": "will go here"};

let ssp = "Nexage";
var undef;

const Simulator = (props) =>  {

  const vx = usePX();

  const [count, setCount] = useState(0);

  useEffect(() => {
    wClearHandler();
 }, []);

  const [vars, setVars] = useState({
    exchanges: [
      { name: 'Nexage', uri: '/rtx/qps/nexage' },
      { name: 'Bidswitch', uri: '/rtx/qps/bidswitch' },
      { name: 'Admedia', uri: '/rtx/qps/admedia'},
      { name: 'Adprudence', uri: '/rtx/qps/adprudence' },
      { name: 'Appnexus', uri: '/rtx/qps/appnexus' },
      { name: 'Adventurefeeds', uri: '/rtx/qps/adventurefeeds' },
      { name: 'Atomx', uri: '/rtx/qps/atomx' },
      { name: 'Axonix', uri: '/rtx/qps/axionix' },
      { name: 'Bidswitch', uri: '/rtx/qps/bidswitch' },
      { name: 'c1x', uri: '/rtx/qps/c1x' },
      { name: 'Cappture', uri: '/rtx/qps/cappture' },
      { name: 'Citenko', uri: '/rtx/qps/citenko' },
      { name: 'Epomx', uri: '/rtx/qps/epomx' },
      { name: 'Fyber', uri: '/rtx/qps/fyber' },
      { name: 'Gotham', uri: '/rtx/qps/gotham' },
      { name: 'Google', uri: '/rtx/qps/google' },
      { name: 'Index', uri: '/rtx/qps/index' },
      { name: 'Intango', uri: '/rtx/qps/intango' },
      { name: 'Kadam', uri: '/rtx/qps/kaddam' },
      { name: 'Medianexusnetwork', uri: '/rtx/qps/medianexusnetwork' },
      { name: 'Mobfox', uri: '/rtx/qps/mobfox' },
      { name: 'Openssp', uri: '/rtx/qps/openssp' },
      { name: 'Openx', uri: '/rtx/qps/openx' },
      { name: 'Pokkt', uri: '/rtx/qps/pookt' },
      { name: 'Pubmatic', uri: '/rtx/qps/pubmatic' },
      { name: 'Republer', uri: '/rtx/qps/republer' },
      { name: 'Smaato', uri: '/rtx/qps/smaato' },
      { name: 'Smartyads', uri: '/rtx/qps/smartyads' },
      { name: 'Smartadserver', uri: '/rtx/qps/smartadserver' },
      { name: 'Spotx', uri: '/rtx/qps/spotx' },
      { name: 'Ssphwy', uri: '/rtx/qps/ssphwy' },
      { name: 'Stroer', uri: '/rtx/qps/stroer' },
      { name: 'Taggify', uri: '/rtx/qps/taggify' },
      { name: 'Tappx', uri: '/rtx/qps/tappx' },
      { name: 'Vdopia', uri: '/rtx/qps/vdopia' },
      { name: 'Ventuno', uri: '/rtx/qps/ventuno' },
      { name: 'Vertamedia', uri: '/rtx/qps/vertamedia' },
      { name: 'Waardx', uri: '/rtx/qps/waardx' },
      { name: 'Wideorbit', uri: '/rtx/qps/wideorbit' }
    ],
    bidTypes: [
      { name: "Banner", file: SampleBanner },
      { name: "Video", file: SampleVideo },
      { name: "Audio", file: SampleAudio },
      { name: "Native", file: SampleNative },
      { name: "Freestyle", file: Clipboard }
    ],
    json: vx.bidobject, //SampleBanner,
    uri: vx.uri,
    url: vx.url,
    bid: vx.bidvalue, 
    response: vx.bidresponse,
    adm: vx.adm,
    nurl: vx.nurl,
    winSent: vx.winsent,
    selectedBidType: vx.bidtype,
    xtime: vx.xtime,
    jsonError: false,
    clipboard: false
  });

  const exchangeChangedHandler = (event, id) => {
    const name = event.target.value;
    var uri;
    for (var i in vars.exchanges) {
      var exchange = vars.exchanges[i]
      if (exchange.name === name) {
        vx.changeSsp(name);
        vx.changeUri(exchange.uri);
        uri = exchange.uri;
        ssp = name;
      }
    }

    vars.uri = uri;
    vars.url = vx.url;
    setVars(vars);

    console.log("NEW URI: " + vars.uri)
    redraw();
  }

  const redraw = () => {
    setCount(count + 1);
  }

  const fromClipboard = (e) => {
    try {
      vars.json = JSON.parse(e);
      vars.bid = JSON.stringify(vars.json,null,2);
    } catch(err) {
      vars.bid = e;
    }
    setVars(vars);
  }

  const bidTypeChangedHandler = async (event, id) => {
    const name = event.target.value;

    if (name === "Video") {
      vars.isVideo = true;
    } else {
      vars.isVideo = false;
    }

    var file = '?';
    for (var i in vars.bidTypes) {
      var bt = vars.bidTypes[i]
      if (bt.name === name) {
        file = bt.file;
        if (bt.name === "Freestyle") {
          vars.json = '';
          vars.clipboard = true;
        } else {
         vars.json = copy(file);
         vars.clipboard = false;
         vars.bid = JSON.stringify(vars.json, null, 2);
        }
        vx.changeBidtype(bt.name);
        vx.changeBidresponse(cannedResponse);
      }
    }
    vars.response = cannedResponse;
    vars.selectedBidType = name;

    vars.nurl = '';
    vars.adm = '';
    vars.creative = '';
    vars.winSent = false;
    vx.setWinSent = false;
    setVars(vars);


    redraw();
  }

  const copy = (obj) => {
    const s = JSON.stringify(obj);
    return JSON.parse(s);
  }

  const jsonChangedHandler = (obj) => {
    try {
     // var x = eval('(' + obj.plainText+ ')');
      var x = JSON.stringify(obj,null,2);
      console.log("CHANGED: " + x);    
      vx.changeBidvalue(x);
      vars.bid = x;
    } catch (e) {
      // is an error but the editor will handle it.
    }
    vars.jsonError = obj.error;
    setVars(vars);
  }

  const rootHandler = (event, id) => {
    const newval = event.target.value;
    vars.url = newval;
    vx.changeUrl(newval);
    console.log("ROOTHANDLER: " + event.target.value)
    setVars(vars);
    redraw();
  }

  const composite = () => {
    return vars.state.url + vars.state.uri;
  }


  const sendBid = async  (id) => {

    wClearHandler();
  
    console.log("SENDING A BID");
    if (vars.jsonError && vars.jsonError !== false) {
       alert("Can't send, error at line " + vars.jsonError.line + "\n" +
       vars.jsonError.reason);
      return;
    }
    const endpoint = document.getElementById('endpoint').value;

    var bid = vars.bid

    if (id !== undef) {
      bid = JSON.parse(bid)
      bid.id = "123";
      bid = JSON.stringify(bid);
   } else
    bid = JSON.stringify(JSON.parse(bid))
    console.log("THE BID IS: " + bid);

    vars.nurl = '';
    vars.adm = '';
    vars.creative = '';
    vars.winSent = false;
    vx.setWinSent = false;
    setVars(vars);
 
    var rtt =  performance.now();
    var xtime;
    var reason;
    
    try {
      const response = await axiosInstance.post(endpoint,bid);
      rtt = "rtt: " + (performance.now() - rtt);
      xtime = "xtime: " + response.headers['x-time'];
      vars.xtime = rtt + ", " + xtime;
      vx.changeXtime(rtt + ", " + xtime)
      var reason = "";
      if (response.headers["x-reason"] !== undef) {
        reason = vars.reason = response.headers["x-reason"];
        console.log("=====>'"+reason+"'");
        if (reason.indexOf("\n") > 1) {
          alert("Has multiples");
        }
      }
      if (response.status !== 200) {
        alert("NOBID: Response was: " + response.status + ", rtt: " + (performance.now()-rtt) + ", xtime: " + xtime +
          "\n" + reason);
        return;
      }
      //console.log("RESPONSE: " + JSON.stringify(response.data));
      vx.changeBidresponse(response.data);
      vars.nurl =  response.data.seatbid[0].bid[0].nurl;
      vx.changeNurl(vars.nurl);
      vars.response = response.data;
      vars.adm = response.data.seatbid[0].bid[0].adm;
      vars.creative = response.data.seatbid[0].bid[0].adm;
      vx.changeAdm(response.data.seatbid[0].bid[0].adm);
      setVars(vars);
      redraw();
    } catch (error) {
      vx.changeBidresponse({"oops": error});
      vars.nurl =  '';
      vars.response = {"oops": error};
      vars.adm = '';
      vars.creative = '';
      vars.winSent = false;
      vx.changeWinsent(false)
      setVars(vars);
      vx.changeXtime("rtt: 0, xtime: 0");
      vx.setAdm('');
      redraw();
      alert("ERROR: " + error + " " + endpoint);
    console.error(error);
  }
}

const sendPixel = async () => {
  var data = vx.adm; 
  // alert(data);
  var usesPixel = false;
  var i = data.indexOf("/pixel");
  if (i === -1) {
    i = data.indexOf("/callback?target=pixel");
    if (i === -1) {
      alert("ADM has no PIXEL FIRE");
      return;
    }
  } else {
    usesPixel = true;
  }

  var j = i;
  var q = undef;

  while(j>0 && q === undef) {
    if (j>0) 
      j--;
    if (data.charAt(j)==="'" || data.charAt(j)==='"')
      q = data.charAt(j);
  }

  if (j > 0)
    j++;
  
  var k = data.indexOf(q,i);
  k = k - j;

  var pixel=data.substr(j,k);
  pixel += "&debug=true"

  data = await vx.sendCallback(pixel);
  if (data === undef)
    alert("Pixel Fire failed!");
  else
    alert("OK, Pixel Fired!");

}

  const sendWinNotice = async (event, id) => {
    var nurl = vars.nurl
    if (nurl !== undef) {
      nurl = nurl.replace("${AUCTION_PRICE}", "1.23")
      vx.changeNurl(nurl);
      console.log("NURL: " + nurl)
    } else {
      alert("Use Pixel Fire instead");
      vars.winSent = true;
      vx.changeWinsent(true);
      setVars(vars);
      redraw();
      return;
    }

    try {
      const response = await axiosInstance.get(nurl);
      console.log("RESPONSE: " + response.data);
      vars.winSent = true;
      vx.changeWinsent(true);
      setVars(vars);
      redraw();
    } catch (error) {
      alert("ERROR: " + error);
    }
  }

  const restore = () => {

  }

  const brClearHandler = (event, id) => {
    vars.bid = '';
    vars.response = {};
    setVars(vars);

    redraw();
  }

  const wClearHandler = (event, id) => {
    vars.adm = '';
    vars.nurl = '';
    vars.response = cannedResponse;
    vx.changeAdm('');
    vx.changeNurl('');
    vx.changeBidresponse(cannedResponse);
    setVars(vars);

    redraw();
  }

    return (
        <>
            <div className="content">
              <Endpoint key={"ep-"+count} vars={vars} ssp={ssp} rootHandler={rootHandler} exchangeHandler={exchangeChangedHandler} />
              <Bideditor vars={vars} bidTypeChangedHandler={bidTypeChangedHandler}   clearHandler={wClearHandler} 
                jsonChangedHandler={jsonChangedHandler} sendBid={sendBid} restore={restore} fromClipboard={fromClipboard} />
              <Windisplay vars={vars} sendPixel={sendPixel} sendWinNotice={sendWinNotice} />
            </div>
        </>
    );
}


export default Simulator;
