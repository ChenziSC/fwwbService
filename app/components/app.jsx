import React, { Component } from "react";
import { BrowserRouter as Router, Route, Switch, Redirect, Link } from "react-router-dom";
import { Layout, Menu, Dropdown, Icon, Form, message, Input, Upload, Button } from "antd";
import { getVrpResultApi, uploadDataApi, getExampleNameArrApi } from "../js/api.js";
import { Map } from 'react-amap';
import { iconFontUrl } from "../js/config.js";

const { Content, Footer, Sider, Header } = Layout;

const IconFont = Icon.createFromIconfontCN({
    scriptUrl: iconFontUrl,
});


class App extends Component {
    constructor(props) {
        super(props);
        let url = document.location.href;
        let page = url.split("/")[4];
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
                            <IconFont type={'iconkuaidi'} className='icon' />
                            <div
                                id='logoName'
                                style={{
                                    verticalAlign: 'middle',
                                    display: 'inline-block',
                                    marginTop: '10px',
                                    paddingLeft: "5px",
                                    color: '#ffffff'
                                }}>
                                布里吉斯快递员-车辆路径算法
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
                                    <IconFont type={'iconinput'} className='icon' />
                                    <span className="nav-text">数据上传</span>
                                </Link>
                            </Menu.Item>
                            <Menu.Item key={'compute'}>
                                <Link to={'/compute'}>
                                    <IconFont type={'iconjisuanjisuanshu'} className='icon' />
                                    <span className="nav-text">计算路径</span>
                                </Link>
                            </Menu.Item>
                        </Menu>
                    </Sider>
                    <Layout style={{ height: "100vh" }}>
                        <Content style={{ margin: "24px", overflow: "initial" }}>
                            <div
                                id="right"
                                style={{
                                    padding: 24,
                                    background: "#fff",
                                    height: "auto",
                                    marginBottom: 24
                                }}>
                                <Switch>
                                    <Route path="/inputdata" component={InputData} />
                                    <Route path="/compute" component={Compute} />
                                    <Redirect path="/" to={{ pathname: '/inputdata' }} />
                                </Switch>
                            </div>
                            <div
                                style={{
                                    width: 'auto',
                                    height: 24,
                                    background: '#f0f2f5'
                                }}
                            ></div>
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
            <Form {...formItemLayout} onSubmit={this.handleSubmit}>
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
        )
    }
}
const InputData = Form.create()(inputData);

class Compute extends Component {
    constructor(props) {
        super(props);

        this.state = {
            exampleNameArr: [],
            loading: true,

        };

    }

    componentDidMount() {
        this.refreshData();
        this.initMap();
    }

    refreshData() {
        getExampleNameArrApi(this.state.departmentId)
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

    initMap() {



    }


    render() {
        return 2;
    }
}










export default App;