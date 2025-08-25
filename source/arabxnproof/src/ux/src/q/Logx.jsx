import React, { useState, useEffect } from 'react';
import {Alert, Button, ButtonGroup, Card, CardHeader, CardBody, CardFooter, CardText, Col, FormGroup, Form, Input, InputGroup, InputGroupAddon, Label, Modal, ModalHeader, ModalBody, ModalFooter, Row, Table} from 'reactstrap';
import {usePX } from "./PX";
var undef;
var index=1;
var row =1;
const Logx = (props) => {
  useEffect(() => {
    var c = localStorage.getItem('root_x:customer');
    var u = localStorage.getItem('root_x:username');
    var p = localStorage.getItem('root_x:password');
    var s = localStorage.getItem('root_x:server');
    if (! (c == null || u == null || p == null || s == null)) {
      setCustomer(c);
      setName(u);
      setPassword(p);
      setServer(s);
      setRemembered(true);
    } else{setRemembered(false);}
  }, []);
  const vx = usePX();
  const [customer, setCustomer] = useState('root');
  const [name, setName] = useState('m@maettaan.com');
  const [password, setPassword] = useState('root');
  const [server, setServer] = useState('https://x.arabxn.net/px');
//  const [server, setServer] = useState('http://localhost:3300/px');
  const [remembered, setRemembered] = useState(false);
  const changeCustomer = (event) => { setCustomer(event.target.value); }
  const changeName = (event) => { setName(event.target.value); }
  const changePassword = (event) => { setPassword(event.target.value); }
  const changeServer = (event) => { setServer(event.target.value); }
  const login = async () => {
    if (remembered) {
      localStorage.setItem('root_x:customer',customer);
      localStorage.setItem('root_x:username',name);
      localStorage.setItem('root_x:password',password);
      localStorage.setItem('root_x:server',server);
    } else {
      localStorage.removeItem('root_x:customer');
      localStorage.removeItem('root_x:username');
      localStorage.removeItem('root_x:password');
      localStorage.removeItem('root_x:server');
    }
    if(customer === undef || customer === ''){alert("Please provide an Org value");return;}
    if (name === undef || name === ''){alert("Please provide a User value");return;}
    if (password === undef || password === ''){alert("Please provide a Password value");return;}
    if (server === undef || server === ''){alert("Please provide a Server value");return;}
    var jwt = await vx.getToken(customer,name,password,server);
    if (jwt === undef){alert("Could not login...");return;}
    await vx.getUser();
    await vx.getAccounting();
    await vx.getDbCampaigns();
    await vx.listRules();
    await vx.listTargets();
    await vx.listCreatives();
    await vx.listMacros();
    var mx = await vx.getBidders();
    if (mx === undef)return;
    console.log("Bidders = " + mx.length);
    vx.changeLoginState(true);
    props.callback(mx,server);
  }
    const [rcustomer, setrCustomer] = useState('');  
    const [rname,setrName] = useState('');
    const [rpassword,setrPassword] = useState('');
  
  
  const changerCustomer = (event) => { setrCustomer(event.target.value); }
  const changerName = (event) => { setrName(event.target.value); }
  const changerPassword = (event) => { setrPassword(event.target.value); }

  const register = async () => {

    if (rcustomer === undef || rcustomer === '') {
      alert("Please input a new Account ID");
      return;
    }
    if (rname === undef || rname === '') {
      alert("Please input the Email");
      return;
    }
    if (rpassword === undef || rpassword === '') {
      alert("Please input the Password");
      return;
    }
    
    console.log("JWT: " + JSON.stringify(jwt,null,2));
    var jwt = await vx.getRegister(rcustomer,rname,rpassword,server);
        console.log("JWT1: " + JSON.stringify(jwt,null,2));
    if (jwt === undef) { alert("Could not Register..."); return; }
    console.log("JWT2: " + JSON.stringify(jwt,null,2));
    alert("Your account has been successfully registered");
    toggleNested();
  }
  
  
  
  const [modal, setModal] = useState(false);
  const [nestedModal, setNestedModal] = useState(false);
  const [closeAll, setCloseAll] = useState(false);
  
  const toggle = () => setModal(!modal);
  const toggleNested = () => {
    setNestedModal(!nestedModal);
    setCloseAll(false);
  }

  const toggleAll = () => {
    setNestedModal(!nestedModal);
    setCloseAll(true);
  }


let estyle = {color:'black'}

  return ( 
    <>
    <div>
      <Modal isOpen={!vx.loggedIn}>
      

      
      
        <ModalBody>
        <FormGroup row>
            <Label for="customer" sm={3}>Company</Label>
            <Col sm={9}>
                <Input style={estyle} 
                  type="text" id="customer" 
                  defaultValue={customer}
                  placeholder={customer} onChange={changeCustomer}/>
            </Col>
        </FormGroup>
        <FormGroup row>
            <Label for="username" sm={3}>Username</Label>
            <Col sm={9}>
                <Input style={estyle} 
                  type="text" id="username" 
                  defaultValue={name}
                  placeholder={name} onChange={changeName}/>
            </Col>
        </FormGroup>
        <FormGroup row>
            <Label for="password" sm={3}>Password</Label>
            <Col sm={9}>
                <Input style={estyle} type="password" 
                  id="password"  placeholder="********"  
                  defaultValue={password}
                  onChange={changePassword} />
            </Col>
        </FormGroup>
         <FormGroup row>
            <Label for="password" sm={3}></Label>
            <Col sm={9}>
<a className="small text-muted" href="#">Forgot password?</a>
            </Col>
        </FormGroup>       
                      
        <FormGroup row hidden>
            <Label for="server" sm={2}>Server:</Label>
            <Col sm={9}>
             <Input style={estyle} 
              type="text" id="server"  
              placeholder={server}  
              defaultValue={server}
              onChange={changeServer} />
            </Col>
        </FormGroup>
              
        </ModalBody>
        
        <ModalFooter>
          <Button color="info" className="btn-simple" size="sm" onClick={login}>Login</Button>{' '}
          <Label check><Input id="remember-me" type="checkbox" onChange={()=> setRemembered(!remembered)} checked={remembered} />{' '} Remember Me </Label>
        </ModalFooter>
        <ModalBody>     
      <FormGroup>             
              <p>Don't have an account? <a href="#" onClick={toggleNested}>Register here</a></p>
         <a href="#" className="small text-muted me-1">Terms of use.</a> <a href="#" className="small text-muted"> Privacy policy</a>
         </FormGroup>            
        </ModalBody>        
      </Modal>
      
      
      
      
<Modal isOpen={nestedModal} toggle={toggleNested} onClosed={closeAll ? toggle : undefined}>
            <ModalBody>

           <FormGroup row>
            <Label for="customer" sm={4}>Account Type</Label>
            <Col sm={7}>
<select>
  <option value="2" selected>Advertiser Account</option>
  <option value="3" hidden>Publisher Account</option>
</select>
            </Col>
        </FormGroup>            
            
           <FormGroup row>
            <Label for="customer" sm={3}>Company</Label>
            <Col sm={9}>
                <Input style={estyle} 
                  type="text" id="rcustomer" 
                  defaultValue=""
                  placeholder="Input a new Account ID" onChange={changerCustomer}/>
            </Col>
        </FormGroup>
        <FormGroup row>
           <Label for="username" sm={3}>Username</Label>
            <Col sm={9}>
                <Input style={estyle} 
                  type="text" id="rname" 
                  defaultValue=""
                  placeholder="Input the Email" onChange={changerName}/>
            </Col>
        </FormGroup>        
        <FormGroup row>
            <Label for="password" sm={3}>Password</Label>
            <Col sm={9}>
                <Input style={estyle} type="password" 
                  id="rpassword"  placeholder="Input the password"  
                  defaultValue=""
                  onChange={changerPassword} />
            </Col>
        </FormGroup>
                 <FormGroup row>

            <Col sm={12}> <p>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;<Input id="agree" type="checkbox" checked="checked" />{' '}
         Yes, I understand and agree to the <a href="#" className="small text-muted me-1">Terms of service</a> and <a href="#" className="small text-muted"> Privacy policy</a></p> 
            </Col>
        </FormGroup> 
            </ModalBody>
            <ModalFooter>
              <Button color="info" className="btn-simple" size="sm" onClick={register}>Register</Button>
              <Button color="warning" className="btn-simple" size="sm" onClick={toggleNested}>Cancel</Button>  
              <p> Already have an account? <a href="#" onClick={toggleNested}>Log In</a></p> 
                                                 
            </ModalFooter>              <br/>                      
              <br/>                      
              <br/>               <br/>                      

          </Modal>
    </div>
    </>
  );
}

export default Logx;
