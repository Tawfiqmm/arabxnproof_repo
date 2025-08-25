import React, { useState, useEffect } from "react";
import ReactDOM from "react-dom";
import MDEditor from '@uiw/react-md-editor';

// reactstrap components
import {
  FormGroup,
  InputGroup,
  Input,
  Row,
  Col
} from "reactstrap";
import DemoTag from "../../systems/simulator/DemoTag.jsx";
import {mimeTypes} from "../../systems/Utils";
import { usePX } from "../../../PX";

var undef;

const BannerEditor = (props) => {

  const vx = usePX();
  const [rSelected, setRSelected] = useState(props.creative.dealType);

  const setDealSelection = (r) => {
    setRSelected(r);
    props.selector(r);
  }

const substituteRedirect = (text) => {
  var cthru = props.creative.extensions["clickthrough_url"]
  if (cthru !== undef && cthru !== "") {
    var re = new RegExp("_REDIRECT_URL_");
    text = text.replace(re,cthru);
  }
  return text;  
}

const mangle = () => {
  var str = props.creative.htmltemplate.replace("{image_url}",props.creative.imageurl);
  return str;
}

  return(
    <>
    <Row>
    <Col className="pr-md-1" md="2">
      <FormGroup>
        <label>Content Type</label>
        <Input
          id="fixed-width"
          defaultValue={props.creative.contenttype}
          onChange={ (e) => props.callback(e,"contenttype")}
          type="select">
            {mimeTypes(props.creative.contenttype)}
        </Input>
      </FormGroup>
    </Col>
    <Col className="pr-md-1" md="5">
      <FormGroup>
        <label>Image Url</label>
        <Input
          id="height"
          onChange={ (e) => props.callback(e.target.value,"imageurl")}
          defaultValue={props.creative.imageurl}
          type="text"
        />
      </FormGroup>
   </Col>
   <Col className="pr-md-1" md="5">
      <FormGroup>
        <label>Click Through Url</label>
        <Input
          id="clickthrough_url"
          defaultValue={props.creative.extensions["clickthrough_url"]}
          type="text"
        />
      </FormGroup>
   </Col>
   </Row>
   <Row>
    <Col className="pr-md-1" md="6">

      <FormGroup>
        <label for="htmltemlate">HTML Template</label><div data-color-mode="light">
        <MDEditor
            value={props.creative.htmltemplate}
            commands={[]}
            height={300}
            preview="edit"
            onChange={(e)=>props.callback(e,"htmltemplate")}
        /></div>
     
      </FormGroup>
      </Col>

    <Col className="px-md-1" md="6">
        <FormGroup>
          <label>Visualization</label>
          <DemoTag isVideo={false} adm={substituteRedirect(vx.macroSub(mangle()))} />
        </FormGroup>
    </Col>
   </Row>
   </>
  );
};

export default BannerEditor;
