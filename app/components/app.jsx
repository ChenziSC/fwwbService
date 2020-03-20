import React, { Component } from "react";
import { BrowserRouter as Router, Route, Switch, Redirect, Link } from "react-router-dom";
import {
    Layout, Menu, Dropdown, Icon, Form, message, Input, Upload, Button, Row, Col, Collapse,
    InputNumber, Select, Empty, List, Card, Divider, Spin, Steps, Statistic, Switch as AntdSwitch,
    Checkbox, Tooltip, Tag,
} from "antd";
import { getVrpResultApi, uploadDataApi, getExampleNameArrApi, getPointDataApi } from "../js/api.js";
import { Map, Markers, Polyline, InfoWindow } from 'react-amap';
import { iconFontUrl } from "../js/config.js";

const { Content, Footer, Sider, Header } = Layout;
const { Panel } = Collapse;
const { Step } = Steps;
const IconFont = Icon.createFromIconfontCN({
    scriptUrl: iconFontUrl,
});


class App extends Component {
    constructor(props) {
        super(props);
        let url = document.location.href;
        let page = url.split("/")[3];
        console.log(page)
        this.state = {
            defaultSelectedKeys: [page || 'inputdata'],
            collapsed: false,
        };
    }

    componentDidMount() { }

    onCollapse = (collapsed) => {
        if (collapsed) {
            document.getElementById("logoName").style.display = "none";
        } else {
            document.getElementById("logoName").style.display = "inline-block";
        }
        this.setState({ collapsed });
    }

    MenuChange = (item) => {
        this.setState({
            defaultSelectedKeys: [item.key],
        });
    }

    render() {
        return (
            <Router>
                <Layout>
                    <Sider
                        collapsible
                        collapsed={this.state.collapsed}
                        onCollapse={this.onCollapse}
                        width={256}
                        style={{
                            overflow: "auto",
                            height: "100vh",
                            left: 0,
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
                                布里吉斯快递员<br />
                                车辆路径算法
                            </div>
                        </div>
                        <Menu
                            theme="dark"
                            mode="inline"
                            defaultSelectedKeys={this.state.defaultSelectedKeys}
                            selectedKeys={this.state.defaultSelectedKeys}
                            onClick={(item) => this.MenuChange(item)}>
                            <Menu.Item key={'inputdata'}>
                                <Link to={'/inputdata'}>
                                    <IconFont type={'iconinput'} style={{ fontSize: 16 }} />
                                    <span className="nav-text">数据上传</span>
                                </Link>
                            </Menu.Item>
                            <Menu.Item key={'compute'}>
                                <Link to={'/compute'}>
                                    <IconFont type={'iconjisuanjisuanshu'} style={{ fontSize: 16 }} />
                                    <span className="nav-text">计算路径</span>
                                </Link>
                            </Menu.Item>
                        </Menu>
                    </Sider>
                    <Layout style={{ height: "100vh" }}>
                        <Content style={{ overflow: "initial" }}>
                            <div
                                id="right"
                                style={{
                                    backgroundColor: '#f0f2f5',
                                    height: "100%",
                                }}>
                                <Switch>
                                    <Route path="/inputdata" component={InputData} />
                                    <Route path="/compute" component={Compute} />
                                    <Redirect path="/" to={{ pathname: '/inputdata' }} />
                                </Switch>
                            </div>
                        </Content>
                    </Layout>
                </Layout>
            </Router>
        );
    }
}

class inputData extends Component {
    constructor(props) {
        super(props);

        this.state = {
            fileList: [],
            uploading: false,
        };

    }

    componentDidMount() {

    }

    handleSubmit = e => {
        e.preventDefault();
        const { fileList } = this.state;
        // console.log(fileList);
        const formData = new FormData();
        let set = new Set();
        set.add('timeCu2Cu.txt');
        set.add('distanceCu2Cu.txt');
        set.add('order.txt');
        set.add('center.txt');

        fileList.forEach(file => {
            formData.append("upfile", file);
            set.delete(file.name);
        });



        this.props.form.validateFields((err, values) => {
            if (!err) {
                if (fileList.length > 4) {
                    message.error('文件数量错误');
                    return;
                }
                if (set.size > 0) {
                    let mes = '缺少如下文件:';
                    for (let a of set) {
                        mes += a + ' '
                    }
                    message.error(mes);
                    return;
                }
                this.setState({
                    uploading: true
                });
                formData.append("name", values.name);
                uploadDataApi(formData)
                    .then(res => {
                        if (res.data === "success") {
                            message.success("上传成功！");
                            this.setState({
                                fileList: []
                            });
                            this.props.form.resetFields();
                        } else if (res.data === "exist") {
                            message.error("已有同名用例，请更换用例名称!");
                        } else {
                            message.error(res.data);
                        }
                        this.setState({
                            uploading: false,
                        });
                    })
                    .catch(e => {
                        if (e.response) {
                            //请求已发出，服务器返回状态码不是2xx。
                            console.info(e.response.data);
                            console.info(e.response.status);
                            console.info(e.response.headers);
                        } else if (e.request) {
                            // 请求已发出，但没有收到响应
                            // e.request 在浏览器里是一个XMLHttpRequest实例，
                            // 在node中是一个http.ClientRequest实例
                            console.info(e.request);
                        } else {
                            //发送请求时异常，捕捉到错误
                            console.info("error", e.message);
                        }
                        console.info(e.config);
                    });
            }
        });
    };

    render() {
        const { uploading, fileList } = this.state;
        const { getFieldDecorator } = this.props.form;

        const formItemLayout = {
            labelCol: { span: 8 },
            wrapperCol: { span: 8 }
        };

        const tailFormItemLayout = {
            wrapperCol: {
                offset: 8,
                span: 8
            }
        };

        const props = {
            onRemove: file => {
                this.setState(state => {
                    const index = state.fileList.indexOf(file);
                    const newFileList = state.fileList.slice();
                    newFileList.splice(index, 1);
                    return {
                        fileList: newFileList
                    };
                });
            },
            beforeUpload: file => {
                // console.log(111, file)
                this.setState(state => ({
                    fileList: [...state.fileList, file]
                }));
                return false;
            },
            fileList,
            directory: true,
        };

        return (
            <div style={{ padding: 24, }}>
                <Form {...formItemLayout}
                    onSubmit={this.handleSubmit}
                    style={{ padding: '48px 24px 24px 24px', backgroundColor: '#ffffff' }}>
                    <Form.Item label="用例名称">
                        {getFieldDecorator("name", {
                            rules: [{
                                required: true,
                                message: "请输入用例名称"
                            }]
                        })(
                            <Input
                                style={{
                                    width: "100%"
                                }}
                                size="large"
                                placeholder="输入用例名称"
                            ></Input>
                        )}
                    </Form.Item>
                    <Form.Item
                        label="选择文件"
                        help='请仅上传4个txt文件，并与timeCu2Cu.txt、distanceCu2Cu.txt、order.txt、center.txt 一一对应'
                    >
                        {getFieldDecorator("data", {
                            rules: [{
                                required: true,
                                message: "请选择文件"
                            }]
                        })(
                            <Upload {...props}>
                                <Button loading={uploading}>
                                    <Icon type="upload" />选择文件
                            </Button>
                            </Upload>
                        )}
                    </Form.Item>
                    <Form.Item {...tailFormItemLayout}>
                        <Button type="primary" htmlType="submit" loading={uploading} >提交</Button>
                    </Form.Item>
                </Form>
            </div>
        )
    }
}
const InputData = Form.create()(inputData);

class compute extends Component {
    constructor(props) {
        super(props);

        this.state = {
            exampleNameArr: [],
            loading: false,
            collapseActiveKey: ['form'],
            carTypeIndex: 1,
            showOneRouteIndex: -1,
            routeActiveKey: ['route0'],

            vrpData: {},

            //map相关
            amapkey: '3d5dee6d42e340887ff3e61239126a34',
            version: '1.4.15',
            plugins: [
                'Scale',
                'OverView',
                // 'ControlBar', // v1.1.0 新增
                { name: 'ToolBar', }
            ],
            zoom: 14,
            center: [116.395577, 39.892257],
            mapStyle: 'light',
            features: ['bg', 'road', 'building'],
            infoWindowVisible: false,
            infoWindowCustomer: '',
            markers: [],
            colors: ['#c23531', '#2f4554', '#61a0a8', '#d48265', '#ff927b', '#734a12',
                '#00c70f', '#ca8622', '#bda29a', '#6e7074', '#8a2be2', '#ff74dc'],
            Polylines: [],
            polylinesVisible: [],
            useClusterChecked: true,
            useClusterLoading: false,

        };
        this.mapEvents = {
            created: (e) => {
                this.mapElement = e;
            }
        }
        this.markersEvents = {
            click: (MapsOption, marker) => {
                let extData = marker.getExtData();
                this.openInfoWindow(extData.customer);
            },
        }
        this.lineEvents = {
            click: (e) => {
                let routeIndex = e.target.w.extData.routeIndex;
                this.linkRoute(routeIndex);
            },
        }
        this.infoWindowEvents = {
            close: () => {
                this.closeInfoWindow();
            }
        }
    }

    componentDidMount() {
        this.refreshData();
        this.props.form.setFieldsValue({
            keys: [0],
        });
    }

    refreshData() {
        getExampleNameArrApi()
            .then(res => {
                this.setState({
                    exampleNameArr: [...res.data]
                });
            })
            .catch(e => {
                if (e.response) {
                    //请求已发出，服务器返回状态码不是2xx。
                    console.info(e.response.data);
                    console.info(e.response.status);
                    console.info(e.response.headers);
                } else if (e.request) {
                    // 请求已发出，但没有收到响应
                    // e.request 在浏览器里是一个XMLHttpRequest实例，
                    // 在node中是一个http.ClientRequest实例
                    console.info(e.request);
                } else {
                    //发送请求时异常，捕捉到错误
                    console.info("error", e.message);
                }
                console.info(e.config);
            });
    }

    CollapseOnChange = (key) => {
        this.setState({
            collapseActiveKey: key
        })
    }

    routeCollapseOnChange = (key) => {
        this.setState({
            routeActiveKey: key
        })
    }

    handleSubmit = e => {
        this.props.form.getFieldValue('carType[0]');//需要这行

        e.preventDefault();
        this.props.form.validateFields((err, values) => {
            if (!err) {
                this.setState({
                    loading: true,
                });
                console.log(values)
                for (let i = 0; i < values.carType.length; i++) {
                    values.carType[i].limitWeight = parseFloat(values.carType[i].limitWeight);
                    values.carType[i].cost = parseFloat(values.carType[i].cost);
                    values.carType[i].carNum = parseInt(values.carType[i].carNum);
                }
                getVrpResultApi(values)
                    .then(res => {
                        if (!res.data.fail) {
                            //do something
                            let markers = [];
                            for (let customer in res.data.pointData) {
                                markers.push({
                                    position: {
                                        longitude: res.data.pointData[customer].GpsX,
                                        latitude: res.data.pointData[customer].GpsY
                                    },
                                    offset: customer == res.data.center ? { x: -15, y: -15 } : { x: -6, y: -6 },
                                    zIndex: customer == res.data.center ? 1000 : 100,
                                    // 这个属性就可以用来确定点击的是哪个坐标点
                                    customer: customer
                                })
                            }

                            let { colors } = this.state;
                            let polylinesVisible = [];
                            for (let i = 0; i < res.data.route.length; i++) {
                                polylinesVisible.push(true);
                            }
                            this.setState({
                                polylinesVisible: polylinesVisible
                            }, () => {
                                let Polylines = [];
                                res.data.route.forEach((d, index) => {
                                    let firstPath = [];
                                    for (let customer of d.arrayOnce) {
                                        firstPath.push({
                                            longitude: res.data.pointData[customer].GpsX,
                                            latitude: res.data.pointData[customer].GpsY,
                                        })
                                    }
                                    Polylines.push(
                                        <Polyline
                                            path={firstPath}
                                            extData={{ routeIndex: index }}
                                            style={{
                                                geodesic: true,
                                                borderWeight: 3,
                                                strokeColor: colors[index % colors.length],
                                                strokeOpacity: 0.9,
                                                strokeWeight: 1,
                                                strokeStyle: "solid",
                                                lineJoin: 'round',
                                                lineCap: 'round',
                                            }}
                                            index={index}
                                            events={this.lineEvents}
                                        />
                                    );

                                    if (d.arrayTwice) {
                                        let secondPath = [];
                                        for (let customer of d.arrayTwice) {
                                            secondPath.push({
                                                longitude: res.data.pointData[customer].GpsX,
                                                latitude: res.data.pointData[customer].GpsY,
                                            })
                                        }
                                        Polylines.push(
                                            <Polyline
                                                path={secondPath}
                                                extData={{ routeIndex: index }}
                                                style={{
                                                    geodesic: true,
                                                    borderWeight: 3,
                                                    strokeColor: colors[index % colors.length],
                                                    strokeOpacity: 0.9,
                                                    strokeWeight: 1,
                                                    strokeStyle: "dashed",
                                                    lineJoin: 'round',
                                                    lineCap: 'round',
                                                }}
                                                index={index}
                                                events={this.lineEvents}
                                            />
                                        );
                                    }
                                })
                                this.setState({
                                    vrpData: JSON.parse(JSON.stringify(res.data)),
                                    collapseActiveKey: ['result'],
                                    markers: markers,
                                    Polylines: Polylines,
                                    infoWindowVisible: false,
                                    routeActiveKey: ['route0']
                                }, () => {
                                    // console.log(this.mapElement)
                                    this.mapElement.setFitView();
                                });
                                // this.props.form.resetFields();
                                message.success("计算完成！");
                            })
                        } else {
                            message.error('发生错误：' + res.data.fail);
                        }
                        this.setState({
                            loading: false,
                        });
                    })
                    .catch(e => {
                        if (e.response) {
                            //请求已发出，服务器返回状态码不是2xx。
                            console.info(e.response.data);
                            console.info(e.response.status);
                            console.info(e.response.headers);
                        } else if (e.request) {
                            // 请求已发出，但没有收到响应
                            // e.request 在浏览器里是一个XMLHttpRequest实例，
                            // 在node中是一个http.ClientRequest实例
                            console.info(e.request);
                        } else {
                            //发送请求时异常，捕捉到错误
                            console.info("error", e.message);
                        }
                        console.info(e.config);
                    });
            }
        });
    };

    removeCarType = k => {
        const { form } = this.props;

        // can use data-binding to get
        const keys = form.getFieldValue('keys');
        // We need at least one passenger
        if (keys.length === 1) {
            return;
        }

        for (let i = keys.indexOf(k); i < keys.length - 1; i++) {
            let str = 'carType[' + keys[i] + ']';
            let str2 = 'carType[' + keys[i + 1] + ']';
            form.setFieldsValue({
                [str]: form.getFieldValue(str2)
            })
        }

        k = keys[keys.length - 1];
        // can use data-binding to set
        form.setFieldsValue({
            keys: keys.filter(key => key !== k),
        }, () => {
            this.setState({ carTypeIndex: this.state.carTypeIndex - 1 })
        });
    };

    addCarType = () => {
        const { form } = this.props;
        let { carTypeIndex } = this.state;
        // can use data-binding to get
        const keys = form.getFieldValue('keys');
        const nextKeys = keys.concat(carTypeIndex);
        this.setState({
            carTypeIndex: carTypeIndex + 1
        })
        // can use data-binding to set
        // important! notify form to detect changes
        form.setFieldsValue({
            keys: nextKeys,
        });
    };

    resetForm = () => {
        this.props.form.resetFields();
        this.setState({
            carTypeIndex: 1,
        }, () => {
            this.props.form.setFieldsValue({
                keys: [0],
            }, () => {
                this.child.reset();
            });
        });

    };

    carTypeValidator = (rule, value, callback) => {
        let limitWeight = parseInt(value.limitWeight);
        let cost = parseInt(value.cost);
        let carNum = parseInt(value.carNum);

        if (isNaN(limitWeight) || isNaN(cost) || isNaN(carNum)) {
            callback('请填写数字！')
            return;
        } else if (limitWeight <= 0 || cost <= 0 || carNum <= 0) {
            callback('请填写正数！')
            return;
        }
        // 必须总是返回一个 callback，否则 validateFields 无法响应
        callback();
    }

    onRef = (ref) => {
        this.child = ref
    }

    openInfoWindow = (customer) => {
        this.setState({
            infoWindowVisible: true,
            infoWindowCustomer: customer,
        })
    }

    closeInfoWindow = () => {
        this.setState({
            infoWindowVisible: false
        })
    }

    markersRender = (extData) => {
        let customer = extData.customer;
        let { routeOfEveryCustomer } = this.state.vrpData;
        let { colors } = this.state;
        if (customer == this.state.vrpData.center) {
            return <IconFont type={'iconxing'} style={{ fontSize: 30 }} />
        } else {
            return (
                <div style={{
                    width: 12,
                    height: 12,
                    backgroundColor: routeOfEveryCustomer === undefined ?
                        '#333333' : colors[routeOfEveryCustomer[customer] % colors.length],
                    opacity: 0.7,
                    borderRadius: '50%'
                }} />
            )
        }
    }

    onlyPrintPoint = (exampleName) => {
        getPointDataApi(exampleName)
            .then(res => {
                if (!res.data.fail) {
                    let markers = [];
                    for (let customer in res.data.pointData) {
                        markers.push({
                            position: {
                                longitude: res.data.pointData[customer].GpsX,
                                latitude: res.data.pointData[customer].GpsY
                            },
                            offset: customer == res.data.center ? { x: -15, y: -15 } : { x: -5, y: -5 },
                            zIndex: customer == res.data.center ? 1000 : 100,
                            // 这个属性就可以用来确定点击的是哪个坐标点
                            customer: customer
                        })
                    }
                    this.setState({
                        vrpData: JSON.parse(JSON.stringify(res.data)),
                        infoWindowVisible: false,
                        infoWindowCustomer: '',
                        markers: markers,
                        Polylines: [],
                        polylinesVisible: []
                    }, () => { this.mapElement.setFitView(); })
                } else {
                    message.error('发生错误：' + res.data.fail);
                }
            })
            .catch(e => {
                if (e.response) {
                    //请求已发出，服务器返回状态码不是2xx。
                    console.info(e.response.data);
                    console.info(e.response.status);
                    console.info(e.response.headers);
                } else if (e.request) {
                    // 请求已发出，但没有收到响应
                    // e.request 在浏览器里是一个XMLHttpRequest实例，
                    // 在node中是一个http.ClientRequest实例
                    console.info(e.request);
                } else {
                    //发送请求时异常，捕捉到错误
                    console.info("error", e.message);
                }
                console.info(e.config);
            });
    }

    useClusterOnChange = (checked) => {
        this.setState({
            useClusterChecked: checked,
            useClusterLoading: true
        })
        setTimeout(() => {
            this.setState({
                useClusterLoading: false
            })
        }, 1000);
    }

    singleRouteOnClick = (e, index) => {
        e.stopPropagation();
        let { polylinesVisible } = this.state;
        polylinesVisible[index] = e.target.checked;
        this.setState({
            polylinesVisible: polylinesVisible,
            showOneRouteIndex: -1
        });
    }

    onlyOneRouteOnClick = (e, index) => {
        e.stopPropagation();
        let { polylinesVisible } = this.state;
        let checked = e.target.checked;

        if (checked) {
            for (let i = 0; i < polylinesVisible.length; i++) {
                polylinesVisible[i] = false;
            }
            polylinesVisible[index] = true;
            this.setState({
                showOneRouteIndex: index,
                polylinesVisible: polylinesVisible,
            })
        } else {
            for (let i = 0; i < polylinesVisible.length; i++) {
                polylinesVisible[i] = true;
            }
            this.setState({
                showOneRouteIndex: -1,
                polylinesVisible: polylinesVisible
            })
        }
    }

    linkRoute = (routeIndex) => {
        this.setState({
            routeActiveKey: ['route' + routeIndex]
        }, () => {
            setTimeout(() => {
                let routeDom = document.getElementById('route' + routeIndex);
                console.log(this.getElementTop(routeDom, document.getElementById('infoWindow')))
                document.getElementById('infoWindow').scrollTo({
                    top: this.getElementTop(routeDom, document.getElementById('infoWindow')),
                    behavior: "smooth"
                })
            }, 300)
        })
    }

    getElementTop = (element, rootElement) => {
        var actualTop = element.offsetTop
        var current = element.offsetParent

        while (current !== rootElement) {
            if (current === null) break;
            actualTop += current.offsetTop
            current = current.offsetParent
        }
        return actualTop
    }

    render() {
        const { loading, vrpData, exampleNameArr, collapseActiveKey,
            showOneRouteIndex, routeActiveKey } = this.state;
        const { amapkey, version, plugins, zoom, center, mapStyle, features,
            infoWindowVisible, infoWindowCustomer, useClusterChecked,
            useClusterLoading, markers, Polylines, polylinesVisible, } = this.state;
        const { getFieldDecorator, getFieldValue } = this.props.form;

        const formItemLayout = {
            labelCol: { span: 7 },
            wrapperCol: { span: 17 },
        };
        const formItemLayoutWithOutLabel = {
            wrapperCol: {
                span: 17,
                offset: 7
            }
        };

        const formStyle = { marginLeft: '-10px' };

        const exampleOptions = exampleNameArr.map((d, index) => <Option value={d} key={index}>{d}</Option>);

        getFieldDecorator('keys', { initialValue: [] });
        const keys = getFieldValue('keys');
        const carTypeFormItems = keys.map((k, index) => (
            <Form.Item
                {...formItemLayout}
                style={{ marginBottom: 4, marginLeft: -12 }}
                required={true}
                label={'车型' + (index + 1)}
                key={k}>
                {getFieldDecorator(`carType[${index}]`, {
                    initialValue: { limitWeight: '', cost: '', carNum: '' },
                    rules: [{
                        required: true,
                        message: "请输入车型相关数据！",
                    }, {
                        validator: (rule, value, callback) => this.carTypeValidator(rule, value, callback)
                    }],
                    validateTrigger: 'onSubmit'
                })(
                    <InputCarType onRef={this.onRef} width={keys.length === 1 ? '100%' : '254px'} />
                )}
                {keys.length > 1 ? (
                    <Icon
                        className="dynamic-delete-button"
                        type="minus-circle-o"
                        onClick={() => this.removeCarType(k)}
                    />
                ) : null}
            </Form.Item>
        ));

        const staticData = [{
            title: '总车辆数',
            value: vrpData.carNum + ' 辆',
        }, {
            title: '总成本',
            value: vrpData.costAll,
        }, {
            title: '总工作时长',
            value: vrpData.timeAll + ' 小时',
        }, {
            title: '车均工作时长',
            value: (vrpData.timeAll / vrpData.carNum).toFixed(2) + ' 小时',
        }, {
            title: '总里程',
            value: vrpData.distanceAll + ' 公里',
        }, {
            title: '车均里程',
            value: (vrpData.distanceAll / vrpData.carNum).toFixed(2) + ' 公里',
        }, {
            title: '平衡指数',
            value: vrpData.balance + ' 分钟',
        }, {
            title: '车辆是否足够',
            value: vrpData.isCarEnough === true ?
                <span style={{ color: '#52c41a' }}>足够</span> : <span style={{ color: '#f5222d' }}>不足够</span>,
        }];

        let routeCollapse;
        if (vrpData.route != undefined) {
            routeCollapse = vrpData.route.map((d, index) => {
                const singleRouteData = [{
                    title: '工作时长',
                    value: d.timeAll + ' 小时',
                }, {
                    title: '行驶里程',
                    value: d.distanceAll + ' 公里',
                }, {
                    title: '车辆载重量',
                    value: d.carLimitWeight,
                }];

                const firstData = [{
                    title: '工作时长',
                    value: d.timeOnce + ' 小时',
                }, {
                    title: '行驶里程',
                    value: d.distanceOnce + ' 公里',
                }, {
                    title: '运货量',
                    value: d.weightOnce,
                }];

                const firstRoute = d.arrayOnce.map((d2, index2) =>
                    <span style={{ display: 'inline-block' }}>
                        {index2 == 0 ? null : <span>-></span>}
                        <Tag color='blue' style={{ margin: 4 }}>
                            <a style={{ color: '#1890ff' }} onClick={() => this.openInfoWindow(d2)}>{d2}</a>
                        </Tag>
                    </span>
                )


                let secondData;
                let secondRoute;
                if (d.arrayTwice) {
                    secondData = [{
                        title: '工作时长',
                        value: d.timeTwice + ' 小时',
                    }, {
                        title: '行驶里程',
                        value: d.distanceTwice + ' 公里',
                    }, {
                        title: '运货量',
                        value: d.weightTwice,
                    }];
                    secondRoute = d.arrayTwice.map((d2, index2) =>
                        <span style={{ display: 'inline-block' }}>
                            {index2 == 0 ? null : <span>-></span>}
                            <Tag color='purple' style={{ margin: 4 }}>
                                <a style={{ color: '#722ed1' }} onClick={() => this.openInfoWindow(d2)}>{d2}</a>
                            </Tag>
                        </span>
                    )
                }

                const extra = (
                    <div>
                        <Checkbox
                            onClick={(e) => this.singleRouteOnClick(e, index)}
                            checked={polylinesVisible[index]}>展示路线</Checkbox>
                        <Checkbox
                            onClick={(e) => this.onlyOneRouteOnClick(e, index)}
                            checked={showOneRouteIndex === index}>只看这条</Checkbox>
                    </div>

                )

                return (
                    <Panel
                        id={'route' + index}
                        header={'路线 ' + (index + 1)}
                        key={'route' + index}
                        extra={extra}>
                        <List
                            grid={{ gutter: 8, column: 3 }}
                            dataSource={singleRouteData}
                            renderItem={item => (
                                <List.Item>
                                    <Card
                                        title={item.title}
                                        size='small'
                                        style={{ background: '#fff0f6', border: '1px solid #ffadd2', borderRadius: '10px', }}
                                        headStyle={{ color: '#eb2f96', borderBottom: '1px solid #ffadd2' }}
                                        bodyStyle={{ color: '#eb2f96' }}>{item.value}</Card>
                                </List.Item>
                            )} />
                        <Card
                            title={'一次运输 (实线)'}
                            size='small'
                            style={{ background: '#e6f7ff', border: '1px solid #91d5ff', borderRadius: '10px', }}
                            headStyle={{ color: '#1890ff', borderBottom: '1px solid #91d5ff' }}
                            bodyStyle={{ color: '#1890ff' }}>
                            <List
                                grid={{ gutter: 4, column: 3 }}
                                dataSource={firstData}
                                renderItem={item => (
                                    <List.Item>
                                        <Card
                                            title={item.title}
                                            size='small'
                                            style={{ background: '#e6f7ff', border: '1px solid #91d5ff', borderRadius: '10px', }}
                                            headStyle={{ color: '#1890ff', borderBottom: '1px solid #91d5ff' }}
                                            bodyStyle={{ color: '#1890ff' }}
                                        >{item.value}</Card>
                                    </List.Item>
                                )} />
                            <Card
                                title={'路线'}
                                size='small'
                                style={{ background: '#e6f7ff', border: '1px solid #91d5ff', borderRadius: '10px', }}
                                headStyle={{ color: '#1890ff', borderBottom: '1px solid #91d5ff' }}
                                bodyStyle={{ color: '#1890ff', padding: 8 }}>{firstRoute}</Card>
                        </Card>
                        <Card
                            title={'二次运输 (虚线)'}
                            size='small'
                            style={{ marginTop: 12, background: '#f9f0ff', border: '1px solid #d3adf7', borderRadius: '10px' }}
                            headStyle={{ color: '#722ed1', borderBottom: '1px solid #d3adf7' }}
                            bodyStyle={{ color: '#722ed1' }} >
                            {d.arrayTwice ?
                                <div>
                                    <List
                                        grid={{ gutter: 4, column: 3 }}
                                        dataSource={secondData}
                                        renderItem={item => (
                                            <List.Item>
                                                <Card
                                                    title={item.title}
                                                    size='small'
                                                    style={{ background: '#f9f0ff', border: '1px solid #d3adf7', borderRadius: '10px' }}
                                                    headStyle={{ color: '#722ed1', borderBottom: '1px solid #d3adf7' }}
                                                    bodyStyle={{ color: '#722ed1' }}
                                                >{item.value}</Card>
                                            </List.Item>
                                        )} />
                                    <Card
                                        title={'路线'}
                                        size='small'
                                        style={{ background: '#f9f0ff', border: '1px solid #d3adf7', borderRadius: '10px' }}
                                        headStyle={{ color: '#722ed1', borderBottom: '1px solid #d3adf7' }}
                                        bodyStyle={{ color: '#722ed1', padding: 8 }} >{secondRoute}</Card>
                                </div> : '无二次运输'
                            }
                        </Card>
                    </Panel>
                )
            });
        }

        let showedPolylines = Polylines.map((d) => {
            let index = d.props.index;
            d.props.visible = polylinesVisible[index];
            return d;
        })

        let showedMarkers;
        if (vrpData.routeOfEveryCustomer === undefined) {
            showedMarkers = markers;
        } else {
            showedMarkers = markers.map((d) => {
                if (d.customer === vrpData.center) {
                    d.visible = true;
                    return d;
                } else {
                    let index = vrpData.routeOfEveryCustomer[d.customer];
                    d.visible = polylinesVisible[index];
                    return d;
                }
            })
        }

        return (
            <div style={{ height: '100%', paddingLeft: 430 }}>
                <div
                    id='infoWindow'
                    className='infoWindow'
                    span={6}
                    style={{ height: '100%', overflow: 'auto', width: 430, marginLeft: '-430px', float: 'left' }}>
                    <Collapse
                        defaultActiveKey={collapseActiveKey}
                        activeKey={collapseActiveKey}
                        onChange={this.CollapseOnChange}>
                        <Panel id='form' header="条件提交表单" key="form">
                            <Form onSubmit={this.handleSubmit}>
                                <Form.Item
                                    {...formItemLayout}
                                    style={formStyle}
                                    label='用例名称'>
                                    {getFieldDecorator("baseSrc", {
                                        rules: [{
                                            required: true,
                                            message: "请选择用例名称!"
                                        }]
                                    })(
                                        <Select
                                            style={{ width: '100%' }}
                                            onChange={this.onlyPrintPoint}
                                            placeholder="选择用例名称">
                                            {exampleOptions}
                                        </Select>
                                    )}
                                </Form.Item>
                                <Form.Item
                                    {...formItemLayout}
                                    style={formStyle}
                                    label="限制工作时间"
                                    help='单位：小时'>
                                    {getFieldDecorator("limitTime", {
                                        rules: [{
                                            required: true,
                                            message: "请输入限制工作时间"
                                        }]
                                    })(
                                        <InputNumber style={{ width: '100%' }} min={0} max={24} step={0.1} />
                                    )}
                                </Form.Item>
                                <Form.Item
                                    {...formItemLayout}
                                    style={formStyle}
                                    label="限制行驶路程"
                                    help='单位：公里'>
                                    {getFieldDecorator("limitDistance", {
                                        rules: [{
                                            required: true,
                                            message: "请输入限制行驶路程"
                                        }]
                                    })(
                                        <InputNumber style={{ width: '100%' }} min={0} max={1000} />
                                    )}
                                </Form.Item>
                                <Form.Item
                                    {...formItemLayout}
                                    style={formStyle}
                                    label="平衡指数"
                                    help={<div>单位：分钟<br />指最长与最短工作时长之差，程序只会尽量满足平衡条件，结果不确保在给定条件范围内</div>}>
                                    {getFieldDecorator("balancePlan", {
                                        rules: [{
                                            required: true,
                                            message: "请输入时间平衡指数"
                                        }]
                                    })(
                                        <InputNumber style={{ width: '100%' }} min={0} max={60} />
                                    )}
                                </Form.Item>
                                <Form.Item
                                    {...formItemLayout}
                                    style={formStyle}
                                    label="二次装载时间"
                                    help='单位：分钟'>
                                    {getFieldDecorator("twiceLoadingTime", {
                                        rules: [{
                                            required: true,
                                            message: "请输入二次装载时间"
                                        }]
                                    })(
                                        <InputNumber style={{ width: '100%' }} min={0} max={60} />
                                    )}
                                </Form.Item>
                                {carTypeFormItems}
                                <Form.Item
                                    {...formItemLayoutWithOutLabel}
                                    style={{ marginBottom: 12, marginLeft: -12 }}>
                                    <Button type="dashed" onClick={this.addCarType} style={{ width: '100%' }}>
                                        <Icon type="plus" /> 添加车型
                                    </Button>
                                </Form.Item>
                                <Form.Item
                                    {...formItemLayout}
                                    style={formStyle}
                                    label='SPFA算法'
                                    help={<div>若距离和时间矩阵足够完整，可不选。<br />选择后适当延长计算时间</div>}>
                                    {getFieldDecorator("spfa", {
                                        rules: [{
                                            required: true,
                                            message: "请选择是否使用SPFA算法!"
                                        }]
                                    })(
                                        <Select
                                            style={{ width: '100%' }}
                                            placeholder="是否使用SPFA算法">
                                            <Option value={true} key={1}>使用</Option>
                                            <Option value={false} key={2}>不使用</Option>
                                        </Select>
                                    )}
                                </Form.Item>

                                <Row gutter={16} style={{ marginTop: 24 }}>
                                    <Col span={12}>
                                        <Button
                                            style={{ width: '100%' }}
                                            size='large'
                                            type="primary"
                                            htmlType="submit"
                                            loading={loading} >提交</Button>
                                    </Col>
                                    <Col span={12}>
                                        <Button
                                            style={{ width: '100%' }}
                                            onClick={this.resetForm}
                                            disabled={loading}
                                            size='large' >重置</Button>
                                    </Col>
                                </Row>
                            </Form>
                        </Panel>
                        <Panel id='result' header="数据结果" key="result">
                            <Spin spinning={loading} tip="后台正在计算结果...">
                                {vrpData.route == undefined ? <Empty /> :
                                    <div>
                                        <Divider>基础数据</Divider>
                                        <List
                                            grid={{ gutter: 16, column: 2 }}
                                            dataSource={staticData}
                                            renderItem={item => (
                                                <List.Item>
                                                    <Card title={item.title} size='small'>{item.value}</Card>
                                                </List.Item>
                                            )} />
                                        <Steps direction="vertical" size='small' current={6}>
                                            <Step title="读取数据" description={'花费时间 ' + (vrpData.timeInitData / 1000) + ' 秒'} />
                                            <Step title="考虑载重限制的初始化集群计算" description={'花费时间 ' + (vrpData.timeInitGroup / 1000) + ' 秒'} />
                                            <Step title="考虑时间限制的计算" description={'花费时间 ' + (vrpData.timeGetInitLines / 1000) + ' 秒'} />
                                            <Step title="考虑二次运输的计算" description={'花费时间 ' + (vrpData.timeTwiceLine / 1000) + ' 秒'} />
                                            <Step title="考虑用时平衡的计算" description={'花费时间 ' + (vrpData.timeBalance / 1000) + ' 秒'} />
                                            <Step title="完成计算" description={'本算法共花费时间 ' + (vrpData.timeAllSteps / 1000) + ' 秒'} />
                                        </Steps>
                                        <Divider>车辆使用情况</Divider>
                                        <List
                                            grid={{ gutter: 16, column: 2 }}
                                            dataSource={vrpData.carType}
                                            renderItem={item => (
                                                <List.Item>
                                                    <Card title={'载重量：' + item.weight} size='small'>
                                                        {'使用 ' + item.usedNum + ' 辆 / 提供 ' + item.num + ' 辆'}
                                                    </Card>
                                                </List.Item>
                                            )} />
                                        <Divider>路线详情</Divider>
                                        <Collapse
                                            defaultActiveKey={['route0']}
                                            activeKey={routeActiveKey}
                                            onChange={this.routeCollapseOnChange}
                                            destroyInactivePanel={true}>
                                            {routeCollapse}
                                        </Collapse>
                                    </div>
                                }
                            </Spin>
                        </Panel>
                    </Collapse>
                </div>
                <div style={{ height: '100%', float: 'left', width: '100%', position: 'relative' }}>
                    <Spin
                        spinning={loading}
                        size='large'
                        wrapperClassName={'spinWrapper'}
                        tip="后台正在计算结果..."
                        style={{ top: '50%', left: '50%', transform: 'translate(-50%,-50%)', position: 'absolute' }}>
                        <Map
                            amapkey={amapkey}
                            version={version}
                            plugins={plugins}
                            zoom={zoom}
                            center={center}
                            mapStyle={mapStyle}
                            features={features}
                            events={this.mapEvents}
                        >
                            <Tooltip title="可以提高性能，减少地图卡顿。">
                                <AntdSwitch
                                    style={{ position: 'absolute', top: 24, left: 24, zIndex: 1500 }}
                                    onChange={this.useClusterOnChange}
                                    loading={useClusterLoading}
                                    checkedChildren="聚合坐标点开"
                                    unCheckedChildren="聚合坐标点关"
                                    checked={useClusterChecked} />
                            </Tooltip>
                            <Markers
                                markers={showedMarkers}
                                useCluster={useClusterChecked}
                                events={this.markersEvents}
                                render={this.markersRender}
                            />
                            {showedPolylines}
                            <InfoWindow
                                position={{
                                    longitude: JSON.stringify(vrpData) !== '{}' && infoWindowCustomer !== '' ?
                                        vrpData.pointData[infoWindowCustomer].GpsX : 120,
                                    latitude: JSON.stringify(vrpData) !== '{}' && infoWindowCustomer !== '' ?
                                        vrpData.pointData[infoWindowCustomer].GpsY : 30
                                }}
                                visible={infoWindowVisible}
                                autoMove
                                events={this.infoWindowEvents}
                                closeWhenClickMap={true}
                                isCustom>
                                {infoWindowCustomer === vrpData.center ?
                                    <Row gutter={12} style={{ width: 220 }}>
                                        <Col span={24} style={{ marginBottom: 12 }}>
                                            <Statistic
                                                title={<span style={{ fontSize: '1.5em' }}>配送中心</span>}
                                                value={infoWindowVisible ? infoWindowCustomer : null}
                                                groupSeparator='' />
                                        </Col>
                                        <Col span={24} style={{ marginTop: 12 }}>
                                            <Button
                                                block
                                                style={{
                                                    color: '#ff7875',
                                                    border: '1px solid #ff7875',
                                                }}
                                                onClick={() => this.closeInfoWindow()}>关闭窗口</Button>
                                        </Col>
                                    </Row>
                                    :
                                    <Row gutter={12} style={{ width: 220 }}>
                                        <Col span={24} style={{ marginBottom: 12 }}>
                                            <Statistic
                                                title={<span style={{ fontSize: '1.5em' }}>客户名称</span>}
                                                value={infoWindowVisible ? infoWindowCustomer : null}
                                                groupSeparator='' />
                                        </Col>
                                        <Col span={12}>
                                            <Statistic
                                                title="所需货物数量"
                                                value={infoWindowVisible ? vrpData.pointData[infoWindowCustomer].weight : null}
                                                precision={2} />
                                        </Col>
                                        <Col span={12}>
                                            <Statistic
                                                title="服务时间"
                                                suffix='分钟'
                                                value={infoWindowVisible ? (vrpData.pointData[infoWindowCustomer].waitTime / 60).toFixed(2) : null} />
                                        </Col>
                                        {vrpData.routeOfEveryCustomer !== undefined ?
                                            <Col span={24} style={{ marginTop: 12 }}>
                                                <Button
                                                    block
                                                    type="primary"
                                                    onClick={() =>
                                                        this.linkRoute(vrpData.routeOfEveryCustomer[infoWindowCustomer])}>查看路线详情</Button>
                                            </Col> : null
                                        }
                                        <Col span={24} style={{ marginTop: 12 }}>
                                            <Button
                                                block
                                                style={{
                                                    color: '#ff7875',
                                                    border: '1px solid #ff7875',
                                                }}
                                                onClick={() => this.closeInfoWindow()}>关闭窗口</Button>
                                        </Col>
                                    </Row>
                                }
                            </InfoWindow>
                        </Map>
                    </Spin>
                </div>
            </div>
        );
    }
}
const Compute = Form.create()(compute);

class InputCarType extends Component {
    constructor(props) {
        super(props);
        this.props.onRef(this);
        const value = props.value || {}
        this.state = {
            limitWeight: value.limitWeight || '',
            cost: value.cost || '',
            carNum: value.carNum || '',
            width: props.width || '100%',
        }
    }

    static getDerivedStateFromProps(nextProps) {
        if ('value' in nextProps) {
            return {
                ...(nextProps.value || {}),
                width: nextProps.width || '100%'
            }
        }
        return null
    }

    limitWeightChange = value => {
        if (!('value' in this.props)) {
            this.setState({ limitWeight: value });
        }
        this.triggerChange({ limitWeight: value });
    }

    costChange = value => {
        if (!('value' in this.props)) {
            this.setState({ cost: value });
        }
        this.triggerChange({ cost: value });
    }

    carNumChange = value => {
        if (!('value' in this.props)) {
            this.setState({ carNum: value });
        }
        this.triggerChange({ carNum: value });
    }

    triggerChange = changedValue => {
        const { onChange } = this.props
        if (onChange) {
            onChange({
                ...this.state,
                ...changedValue
            })
        }
    }

    reset = () => {
        this.setState({
            limitWeight: '',
            cost: '',
            carNum: '',
        });
        this.triggerChange({
            limitWeight: '',
            cost: '',
            carNum: '',
        });
    }

    render() {
        const { limitWeight, cost, carNum, width } = this.state;
        return (
            <Row style={{ width: width, float: 'left' }} type="flex" justify="space-between">
                <Col span={8} style={{ width: '31.5%' }}>
                    <Input
                        onChange={(e) => this.limitWeightChange(e.target.value)}
                        value={limitWeight}
                        placeholder="载重量"
                    />
                </Col>
                <Col span={8} style={{ width: '31.5%' }}>
                    <Input
                        onChange={(e) => this.costChange(e.target.value)}
                        value={cost}
                        placeholder="单辆成本"
                    />
                </Col>
                <Col span={8} style={{ width: '31.5%' }}>
                    <Input
                        onChange={(e) => this.carNumChange(e.target.value)}
                        value={carNum}
                        placeholder="车辆数"
                    />
                </Col>
            </Row>
        )
    }
}







export default App;