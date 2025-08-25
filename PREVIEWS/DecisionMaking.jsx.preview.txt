import React, { useState } from 'react';
import { Input, TextArea, Button, Modal, ModalHeader, ModalBody, ModalFooter } from 'reactstrap';
import {uuidv4} from "./Utils"

const DecisionMaking = (props) => {
  const [modal, setModal] = useState(true);
  const [inputValue, setInputValue] = useState();

  const toggle = (t) => {
    setModal(!modal);
    props.callback(t,inputValue);
  }

  const addToInput = (e) => {
    var s = e.target.value;
    setInputValue(s)
  }

    let estyle = {color: 'black'}

  return (
      <div>
      <Modal isOpen={modal} toggle={toggle}>
        <ModalHeader toggle={toggle}>{props.title}</ModalHeader>
        <ModalBody>
           {props.message}
           {(props.input) && 
              <Input
                style={estyle}
                type="textarea"
                id={"modal-input"}
                defaultValue={inputValue}
                onChange={(e) => addToInput(e)}/>
            }
        </ModalBody>
        <ModalFooter>
          <Button className="btn-simple"  size="sm" color="info" onClick={(e) => toggle(true)}>{props.name}</Button>{' '}
          <Button className="btn-simple"  size="sm" color="danger" onClick={(e) => toggle(false)}>Cancel</Button>
        </ModalFooter>
      </Modal>
    </div>
  );
}

export default DecisionMaking;
