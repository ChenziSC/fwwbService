import React, { Component } from "react";
import { BrowserRouter as Router, Route, Switch, Redirect, Link } from "react-router-dom";
import { Layout, Menu, Icon } from "antd";
import RouteData from "./RouteData.jsx";
import Compute from "./Compute.jsx";
import PathData from "./PathData.jsx";
import Cluster from "./Cluster.jsx";
import { iconFontUrl } from "../js/config.js";
import EventBus from 'react-native-event-bus';

const { Content, Footer, Sider, Header } = Layout;
const { SubMenu } = Menu;

const IconFont = Icon.createFromIconfontCN({
    scriptUrl: iconFontUrl,
});

class App extends Component {
    constructor(props) {
        super(props);
        let url = document.location.href;
        let page = url.split("/")[3];
        console.log(page)
        let defaultSelectedKeys = [page || 'routedata'];
        this.state = {
            defaultSelectedKeys: defaultSelectedKeys,
            selectedKeys: defaultSelectedKeys,
            collapsed: false,
        };
    }

    componentDidMount() {
        EventBus.getInstance().addListener("menuOnChange", this.listener = data => {
            this.setState({
                selectedKeys: [data],
            });
        })
    }

    componentWillUnmount() {
        EventBus.getInstance().removeListener(this.listener);
    }

    onCollapse = (collapsed) => {
        if (collapsed) {
            document.getElementById("logoName").style.display = "none";
        } else {
            document.getElementById("logoName").style.display = "inline-block";
        }
        this.setState({ collapsed });
    }

    menuChange = (item) => {
        this.setState({
            selectedKeys: [item.key],
        });
    }

    render() {
        const { collapsed } = this.state;

        return (
            <Router>
                <Layout>
                    <Sider
                        collapsible
                        collapsed={collapsed}
                        onCollapse={this.onCollapse}
                        width={240}
                        style={{
                            overflow: "auto",
                            height: "100vh",
                            left: 0,
                            zIndex: 300
                        }}>
                        <div className="logo" >
                            <IconFont type={'iconkuaidi'} className='icon' style={{ display: 'block' }} />
                            <div
                                id='logoName'
                                style={{
                                    verticalAlign: 'middle',
                                    display: 'inline-block',
                                    marginTop: '10px',
                                    paddingLeft: "5px",
                                    color: '#ffffff',
                                    fontSize: 24
                                }}>
                                车辆路径展示系统
                            </div>
                        </div>
                        <Menu
                            theme="dark"
                            mode="inline"
                            defaultSelectedKeys={this.state.defaultSelectedKeys}
                            defaultOpenKeys={['vrp', 'path']}
                            selectedKeys={this.state.selectedKeys}
                            onClick={(item) => this.menuChange(item)}
                        >
                            <SubMenu
                                key="vrp"
                                title={
                                    <span>
                                        <Icon type="radar-chart" style={{ fontSize: 16 }} />
                                        <span>车辆路径问题</span>
                                    </span>
                                }
                            >
                                <Menu.Item key={'routedata'}>
                                    <Link to={'/routedata'}>
                                        <IconFont type={'iconinput'} style={{ fontSize: 16 }} />
                                        <span className="nav-text">用例数据</span>
                                    </Link>
                                </Menu.Item>
                                <Menu.Item key={'compute'}>
                                    <Link to={'/compute'}>
                                        <IconFont type={'iconjisuanjisuanshu'} style={{ fontSize: 16 }} />
                                        <span className="nav-text">路径规划可视化</span>
                                    </Link>
                                </Menu.Item>
                            </SubMenu>
                            <SubMenu
                                key="path"
                                title={
                                    <span>
                                        <Icon type="car" style={{ fontSize: 16 }} />
                                        <span>车辆轨迹聚合</span>
                                    </span>
                                }
                            >
                                <Menu.Item key={'pathdata'}>
                                    <Link to={'/pathdata'}>
                                        <IconFont type={'iconinput'} style={{ fontSize: 16 }} />
                                        <span className="nav-text">用例数据</span>
                                    </Link>
                                </Menu.Item>
                                <Menu.Item key={'cluster'}>
                                    <Link to={'/cluster'}>
                                        <IconFont type={'iconjisuanjisuanshu'} style={{ fontSize: 16 }} />
                                        <span className="nav-text">轨迹聚类可视化</span>
                                    </Link>
                                </Menu.Item>
                            </SubMenu>
                        </Menu>
                    </Sider>
                    <Layout style={{ height: "100vh" }}>
                        <Content style={{ overflow: "initial" }}>
                            <div id="right">
                                <Switch>
                                    <Route path="/routedata" component={RouteData} />
                                    <Route path="/compute" component={Compute} />
                                    <Route path="/pathdata" component={PathData} />
                                    <Route path="/cluster" component={Cluster} />
                                    <Redirect path="/" to={{ pathname: '/routedata' }} />
                                </Switch>
                            </div>
                        </Content>
                    </Layout>
                </Layout>
            </Router>
        );
    }
}

export default App;