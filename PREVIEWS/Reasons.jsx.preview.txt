import React, { useState, useEffect } from "react";
import {
  Row,
  Col
} from "reactstrap";
import { usePX } from "../../../PX";
import Logx from '../../../Logx';

var undef;

const Reasons = (props) => {

    const [count, setCount] = useState(0);
    const [reasons, setReasons] = useState([]);
    const vx = usePX();

    useEffect(() => {
        if (vx.loggedIn)
         refresh();
      }, []);
  
    const redraw = () => {
        setCount(count+1);
    }

    const refresh = async () => {
        setReasons(await vx.getReasons());
    }

  const ReasonsView = (props) => {
     return (reasons.map((row, index) => (
        <Row>
            {row}
        </Row>))
    ); 
  }

  const setInstances = () => {
    refresh();
  };


  return (
    <div className="content">
    { vx.loggedIn ?
        <ReasonsView view={reasons}/>
        :
        <Logx callback={setInstances} />
    }
    </div>
  );
 }

 export default Reasons;
