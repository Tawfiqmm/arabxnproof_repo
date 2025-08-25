import React from "react";
import PropTypes from "prop-types";
import { Container, Row, Nav, NavItem, NavLink } from "reactstrap";

const Footer = () =>  {
    return (
<footer className="footer">
<Container fluid><div className="copyright">Copyright © {new Date().getFullYear()} ArabXn, All Rights Reserved.</div></Container>
</footer>
    );
}
export default Footer;
