import React, { useState, useEffect } from "react";
import {
  Badge,
  Button,
  ButtonGroup,
  ButtonToolbar,
  Card,
  CardHeader,
  CardBody,
  CardTitle,
  Table,
  Row,
  Col
} from "reactstrap";
import { usePX } from "../../../PX";
import Logx from '../../../Logx'

var undef;

const Native = (props) => {

    const vx = usePX();

    const setInstances = () => {

    };

  return (
    <div className="content">
    { !vx.isLoggedIn && <Logx callback={setInstances} />}
        <Row>
            <Col xs="12">
                <Card className="card-chart">
                    <CardHeader>
                        <Row>
                            <CardTitle tag="h2">Native</CardTitle>
                        </Row>
                    </CardHeader>
                </Card>
            </Col>
        </Row>
    </div>
  );
 }

 export default Native;
