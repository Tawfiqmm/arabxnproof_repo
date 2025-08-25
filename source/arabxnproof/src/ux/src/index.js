import React from "react";
import { createRoot } from 'react-dom/client';
import {createBrowserHistory} from "history";
import { BrowserRouter, Route, Switch, Redirect } from "react-router-dom";
import Layout from "./q/html/Layout.jsx";
import "./q/assets/scss/ux.scss";
import "./q/assets/css/nucleo-icons.css";
import "./q/assets/css/bootstrap-icons.css";
import {usePX} from './q/PX'
const hist = createBrowserHistory();
document.body.classList.add("white-content");
const container = document.getElementById('root');
const root = createRoot(container);
root.render(
<BrowserRouter  history={hist}>
    <usePX.Provider>
    <Switch>
      <Route path="/ux" render={props => <Layout {...props} />} />
      <Redirect from="/" to="/ux/dashboard" />
    </Switch>
    </usePX.Provider>
</BrowserRouter>
);

