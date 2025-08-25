import React, { useState, useEffect } from "react";
import {Badge, Button, ButtonGroup, ButtonToolbar, Card, CardHeader, CardBody, CardTitle, Table, Row, Col} from "reactstrap";
import { usePX } from "../../../PX";
var undef;
const RulesView = (props) => {
    const vx = usePX();
    const getRulesView = () => {
        if (vx.rules === undef)return(null);
        var rules = vx.rules;
        rules.sort(function(a, b) {
         a = a.customer_id + a.name;
         b = b.customer_id + b.name;
         return (a > b) - (a < b);
        });
        return(
           rules.map((row, index) => (
             <tr key={'rulesview-' + row}>
               <td>{index}</td>
               <td key={'rules-name-' + index} className="text-left">{row.name}</td>
               {vx.user.sub_id === 'superuser' && <td key={'rules-cust-' + index} className="text-left">{row.customer_id}</td>}
               <td key={'rules-id-' + index} className="text-right">{row.id}</td>
               <td key={'rules-hierarchy' + index} className="text-right">{row.hierarchy}</td>
               <td key={'rules-edit-'+ index} className="text-center">
                 <Button color="info" className="btn-simple" size="sm" onClick={()=>props.viewRule(row.id)}><i class="bi bi-eye"></i> View</Button>
                 &nbsp;
                 <Button color="warning"  className="btn-simple" size="sm" onClick={()=>props.editRule(row.id)}><i class="bi bi-pencil"></i> Edit</Button>
                 &nbsp;
                 <Button color="danger" className="btn-simple" size="sm" onClick={()=>props.deleteRule(row.id)}> - Delete</Button>
               </td>
             </tr>))
         ); 
       }
    return(
    <Row>
    <Col xs="12">
        <Card className="card-chart">
            <CardBody>
            
                    <div className="row mb-3">
            <div className="col-xl-12 col-lg-12" >
                <strong className="h3">
                    Filters{' '}
                </strong>{' '}
                <Button size="sm" style={{float: 'none'}} className="btn-simple" color="info" onClick={props.makeNew}>+ New</Button>
            </div>
        </div>
            
              <Table size="sm">
                <thead>
                  <tr>
                    <th>#</th>
                    <th className="text-center">Name</th>
                    {vx.user.sub_id === 'superuser' &&
                        <th className="text-center">Account</th>
                    }
                    <th className="text-right">ID</th>
                    <th className="text-right">Hierarchy</th>
                    <th className="text-center">Actions</th>
                  </tr>
              </thead>
              <tbody>
                { getRulesView() }
              </tbody>
            </Table>
          </CardBody>
        </Card>
    </Col>
</Row>
    );
}

export default RulesView;
