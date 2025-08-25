import React , { useState, useEffect } from "react";
import {usePX } from "../../PX";
import Logx from '../../Logx'

import {
  Alert,
  Button,
  ButtonGroup,
  Card,
  CardHeader,
  CardBody,
  CardFooter,
  CardText,
  FormGroup,
  Form,
  Input,
  Row,
  Table,
  Col
} from "reactstrap";
import ViewAssets from "../demand/editors/ViewAssets";
import {uuidv4, customerIds, customerNames, undef, whiteStyle, blackStyle, getRole} from "../systems/Utils"
import DecisionMaking from "../systems/DecisionMaking";


const ESUser = (props) => {

    const vx = usePX();

    const showUsers = () => {
        var items  =[];
        props.users.map((row, index) => {
            items.push(
            <Alert color="" key={"alert-users-"+index}>
              <Row>
                <Col className="pr-md-1" md="2">
                <FormGroup>
                        <label>Customer ID</label>
                    <Input 
                        style={(document.body.classList.contains("white-content")) 
                            ? blackStyle : whiteStyle}
                        disabled={vx.user.customer_id != 'root'}
                        onChange={(e) =>props.changeUserField(e,index,'customer_id')}
                        type="select">
                        { customerIds(props.affiliates,row.customer_id) }
                      </Input>
                </FormGroup>
                </Col>
                  <Col className="pr-md-1" md="2">
                      <FormGroup>
                        <label>Username</label>
                          <Input 
                            defaultValue={row.username}
                            onChange={(e) => props.changeUserField(e,index,'username')}/>
                      </FormGroup>
                  </Col>
                  <Col className="pr-md-1" md="2">
                      <FormGroup>
                        <label>Role</label>
                          <Input type="select" id="role"
                              onChange={(e) => props.changeUserField(e,index,'sub_id')}>
                                {getRole(row.sub_id)}
                          </Input> 
                        </FormGroup>
                    </Col>
                    <Col className="pr-md-1" md="2">
                      <FormGroup>
                        <label>Password</label>
                          <Input  type="password"
                            defaultValue={row.password}
                            onChange={(e) => props.changeUserField(e,index,'password')}/>
                      </FormGroup>
                    </Col>
                                        <Col className="pr-md-1" md="2">
                      <Button className="btn-simple" color="info" size="sm" onClick={()=>props.editUser(row.id)}>Save</Button>
                      &nbsp;
                      <Button className="btn-simple" size="sm" color="warning" size="sm" onClick={()=>props.deleteUser(row.id)}>Delete</Button>
                                          </Col>
                    </Row>
            </Alert>
            )
        });
        return items;
    }

    return (
        <>
        { 
          showUsers() 
        }
        </>
    );
}

export default ESUser;
