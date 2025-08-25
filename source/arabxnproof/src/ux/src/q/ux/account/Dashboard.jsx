import React, { useState, useEffect } from "react";
import { Line, Bar } from "react-chartjs-2";
import classNames from "classnames";
import { VectorMap } from "react-jvectormap";
import {
  Badge,
  Button,
  ButtonGroup,
  ButtonToolbar,  
  Card,
  CardHeader,
  CardBody,
  CardFooter,
  CardTitle,
  DropdownToggle,
  DropdownMenu,
  DropdownItem,
  UncontrolledDropdown,
  Label,
  FormGroup,
  Input,
  Progress,
  Table,
  Row,
  Col,
  UncontrolledTooltip,
} from "reactstrap";


import {
  chartExample1,
  chartExample2,
  chartExample3,
  chartExample4,
} from "../systems/variables/charts.js";

import { usePX } from "../../PX";
import Logx from '../../Logx'
import Accounting from './Accounting';

var mapData = {
  AU: 760,
  BR: 550,
  CA: 120,
  DE: 1300,
  FR: 540,
  GB: 690,
  GE: 200,
  IN: 200,
  RO: 600,
  RU: 300,
  US: 2920,
};



var undef;

 const Dashboard = (props) => {

  const [bigChartData, setbigChartData] = React.useState("data1");
  const setBgChartData = (name) => {
    setbigChartData(name);
  };

  const vx = usePX();
  const [count, setCount] = useState(0);
  const [values, setValues] = useState([]);
  const [budget, setBudget] = useState([]);
  useEffect(() => {
    if (vx.loggedIn)
      refresh();
  }, []);

  const refresh = async() => {
    await vx.listCampaigns();
    await vx.getBidders();
    await vx.getAccounting();
    var x = await vx.getValues();
    if (x === undefined) {
      vx.accounting.loggeIn(false);
      return;
    }
    setValues(x.values);
    x = await vx.getBudget();
    setBudget(x.values);
    setCount(count+1);
  }

  const setInstances = () => {
    refresh();
  };

  const setBiddersView = (rows) => {
    console.log("ROWS: " + JSON.stringify(rows,null,2));
        if (rows === undef)
          return null;
        return(
          rows.map((row, index) => (
            <tr key={'bidders-' + index}>
              <td key={'bidders-index-' + index}>{index+1}</td>
              <td key={'bidders-address-' + index} className="text-left">{row.from}</td>
              <td key={'bidders-leader-' + index} className="text-right">{row.leader.toString()}</td>
              <td key={'bidders-stopped-' + index} className="text-right">{row.stopped.toString()}</td>
              <td key={'bidders-error-' + index} className="text-right">{row.request.toString()}</td>
              <td key={'bidders-bid-' + index} className="text-right">{row.bid.toString()}</td>
              <td key={'bidders-nobid-' + index} className="text-right">{row.nobid.toString()}</td>
              <td key={'bidders-qps-' + index} className="text-right">{row.qps.toString()}</td>
              <td key={'bidders-avgx-' + index} className="text-right">{row.avgx[row.avgx.length-1].toString()}</td>
            </tr>))
        )
      }

    const setCampaignsView = (rows,acc) => {
        //console.log("ACC: " + JSON.stringify(acc,null,2));
        //console.log("ROWS: " + JSON.stringify(rows,null,2));
        return(
          rows.map((row, index) => (
            <tr key={'camps-' + index}>
              <td key={'camps-index-' + index}>{index+1}</td>
              <td key={'camps-name-' + index} className="text-left">{row}</td> 
              <td key={'camps-bids-' + index} className="text-right">{vx.getCount(acc,row,".bids")}</td>
              <td key={'camps-wins-' + index} className="text-right">{vx.getCount(acc,row,".wins")}</td>
              <td key={'bidders-pixels-' + index} className="text-right">{vx.getCount(acc,row,".pixels")}</td>
              <td key={'bidders-clicks-' + index} className="text-right">{vx.getCount(acc,row,".clicks")}</td>
              <td key={'bidders-adspend-' + index} className="text-right">{vx.getCount(acc,row,".total")}</td>
            </tr>))
        );
      }

  return (
    <div className="content">
    { !vx.isLoggedIn && <Logx callback={setInstances} />}
        <Row>
            <Col xs="12">
            <Card className="card-chart">
              <CardHeader>
                <Row>
                  <Col className="text-left" sm="6">
                    <h5 className="card-category">Total</h5>
                    <CardTitle tag="h2">Real Time Bidding</CardTitle>
                  </Col>
                  <Col sm="6">
                    <ButtonGroup
                      className="btn-group-toggle float-right"
                      data-toggle="buttons"
                    >
                      <Button
                        color="info"
                        id="0"
                        size="sm"
                        tag="label"
                        className={classNames("btn-simple", {
                          active: bigChartData === "data1",
                        })}
                        onClick={() => setBgChartData("data1")}
                      >
                        <span className="d-none d-sm-block d-md-block d-lg-block d-xl-block">
                          Bids
                        </span>
                        <span className="d-block d-sm-none">
                          <i className="tim-icons icon-single-02" />
                        </span>
                      </Button>
                      <Button
                        color="info"
                        id="1"
                        size="sm"
                        tag="label"
                        className={classNames("btn-simple", {
                          active: bigChartData === "data2",
                        })}
                        onClick={() => setBgChartData("data2")}
                      >
                        <span className="d-none d-sm-block d-md-block d-lg-block d-xl-block">
                          Wins
                        </span>
                        <span className="d-block d-sm-none">
                          <i className="tim-icons icon-gift-2" />
                        </span>
                      </Button>
                      <Button
                        color="info"
                        id="2"
                        size="sm"
                        tag="label"
                        className={classNames("btn-simple", {
                          active: bigChartData === "data3",
                        })}
                        onClick={() => setBgChartData("data3")}
                      >
                        <span className="d-none d-sm-block d-md-block d-lg-block d-xl-block">
                          Spends
                        </span>
                        <span className="d-block d-sm-none">
                          <i className="tim-icons icon-tap-02" />
                        </span>
                      </Button>
                    </ButtonGroup>
                  </Col>
                </Row>
              </CardHeader>
              <CardBody>
                <div className="chart-area">
                  <Line
                    data={chartExample1[bigChartData]}
                    options={chartExample1.options}
                  />
                </div>
              </CardBody>
            </Card>
          </Col>
          <Col lg="3" md="6">
            <Card className="card-stats">
              <CardBody>
                <Row>
                  <Col xs="5">
                    <div className="info-icon text-center icon-warning">
                      <i className="tim-icons icon-chat-33" />
                    </div>
                  </Col>
                  <Col xs="7">
                    <div className="numbers">
                      <p className="card-category">Bids</p>
                      <CardTitle tag="h3">15m</CardTitle>
                    </div>
                  </Col>
                </Row>
              </CardBody>
              <CardFooter>
                <hr />
                <div className="stats">
                  <i className="tim-icons icon-watch-time" />  Total Bids
                </div>
              </CardFooter>
            </Card>
          </Col>
          <Col lg="3" md="6">
            <Card className="card-stats">
              <CardBody>
                <Row>
                  <Col xs="5">
                    <div className="info-icon text-center icon-primary">
                      <i className="tim-icons icon-shape-star" />
                    </div>
                  </Col>
                  <Col xs="7">
                    <div className="numbers">
                      <p className="card-category">Wins</p>
                      <CardTitle tag="h3">45k</CardTitle>
                    </div>
                  </Col>
                </Row>
              </CardBody>
              <CardFooter>
                <hr />
                <div className="stats">
                  <i className="tim-icons icon-trophy" /> Total Wins
                </div>
              </CardFooter>
            </Card>
          </Col>
          <Col lg="3" md="6">
            <Card className="card-stats">
              <CardBody>
                <Row>
                  <Col xs="5">
                    <div className="info-icon text-center icon-success">
                      <i className="tim-icons icon-single-02" />
                    </div>
                  </Col>
                  <Col xs="7">
                    <div className="numbers">
                      <p className="card-category">Pixels</p>
                      <CardTitle tag="h3">150,000</CardTitle>
                    </div>
                  </Col>
                </Row>
              </CardBody>
              <CardFooter>
                <hr />
                <div className="stats">
                  <i className="tim-icons icon-sound-wave" />  Total Pixels
                </div>
              </CardFooter>
            </Card>
          </Col>
          <Col lg="3" md="6">
            <Card className="card-stats">
              <CardBody>
                <Row>
                  <Col xs="5">
                    <div className="info-icon text-center icon-danger">
                      <i className="tim-icons icon-molecule-40" />
                    </div>
                  </Col>
                  <Col xs="7">
                    <div className="numbers">
                      <p className="card-category">Clicks</p>
                      <CardTitle tag="h3">12,000</CardTitle>
                    </div>
                  </Col>
                </Row>
              </CardBody>
              <CardFooter>
                <hr />
                <div className="stats">
                  <i className="tim-icons icon-refresh-01" />  Total Clicks
                </div>
              </CardFooter>
            </Card>
          </Col>

            <Col xs="12">
                <Card className="card-chart">
                    <CardBody>
                    <div className="row mb-3">
                    <div className="col-xl-12 col-lg-12" >
                        <strong className="h3">
                            Instances
                        </strong>
                    </div>
                </div>
                      <Table key={"bidders-table-"+count} size="sm">
                        <thead>
                          <tr>
                            <th>#</th>
                            <th className="text-center">Instance</th>
                            <th className="text-right">Leader</th>
                            <th className="text-right">Stopped</th>
                            <th className="text-right">Requests</th>
                            <th className="text-right">Bid</th>
                            <th className="text-right">Nobid</th>
                            <th className="text-right">QPS</th>
                            <th className="text-right">AVGX</th>
                          </tr>
                      </thead>
                      <tbody>
                        { setBiddersView(vx.bidders) }
                      </tbody>
                    </Table>
                  </CardBody>
                </Card>

                <Card className="card-chart">
                     <CardBody>
                                <div className="row mb-3">
                    <div className="col-xl-12 col-lg-12" >
                        <strong className="h3">
                            Running Campaigns
                        </strong>
                    </div>
                </div>
                      <Table key={"camps-table-"+count}size="sm">
                        <thead>
                          <tr>
                            <th>#</th>
                            <th className="text-center">Campaign</th>
                            <th className="text-right">Bids</th>
                            <th className="text-right">Wins</th>
                            <th className="text-right">Pixels</th>
                            <th className="text-right">Clicks</th>
                            <th className="text-right">Spend</th>
                          </tr>
                      </thead>
                      <tbody key={"div-"+count}>
                        { setCampaignsView(vx.runningCampaigns,vx.accounting) }
                      </tbody>
                    </Table>
                  </CardBody>
                </Card>
                <Accounting key={"accounting-"+count} values={values} budget={budget}/>
            </Col>

        </Row>
    </div>
  );
 }

 export default Dashboard;
