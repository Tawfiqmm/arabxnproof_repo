import Dashboard from   "../ux/account/Dashboard.jsx";
import UserProfile from "../ux/account/UserProfile.jsx"
import Simulator from   "../ux/systems/Simulator.jsx"
import Campaigns from   "../ux/demand/campaigns/Campaigns.jsx"
import Targets from     "../ux/demand/targets/Targets.jsx"
import Creatives from   "../ux/demand/creatives/Creatives.jsx"
import Rules from       "../ux/demand/filters/Filters.jsx"
import Sets from        "../ux/demand/sets/Sets.jsx"
import Reasons from     "../ux/demand/campaigns/Reasons.jsx"

var routes = [
  {
    path: "/dashboard",
    name: "Dashboard",
    icon: "tim-icons icon-sound-wave",
    component: Dashboard,
    layout: "/ux",
  },
  {
    path: "/campaigns",
    name: "Campaigns",
    icon: "bi bi-rocket-takeoff",
    component: Campaigns,
    layout: "/ux"
  },
  {
    path: "/creatives",
    name: "Creatives",
    icon: "bi bi-collection-play",
    component: Creatives,
    layout: "/ux"
  },
  {
    path: "/targets",
    name: "Targets",
    icon: "bi bi-arrow-up-right-circle",
    component: Targets,
    layout: "/ux"
  },
  {
    path: "/filters",
    name: "Filters",
    icon: "bi bi-check2-square",
    component: Rules,
    layout: "/ux"
  },
 /* {
    path: "/sets",
    name: "Sets",
    icon: "tim-icons icon-basket-simple",
    component: Sets,
    layout: "/ux"
  },*/
{
    path: "/reasons",
    name: "Reports",
    icon: "bi bi-graph-up-arrow",
    component: Reasons,
    layout: "/ux"
  },
 /* {
    path: "/simulator",
    name: "Simulator",
    icon: "tim-icons icon-light-3",
    component: Simulator,
    layout: "/ux"
  },*/
  {
    path: "/user-profile",
    name: "Account",
    icon: "tim-icons icon-credit-card",
    component: UserProfile,
    layout: "/ux"
  },
];

export default routes;
