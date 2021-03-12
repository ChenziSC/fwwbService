import React, { Component } from "react";
import {
    Icon, Table, Button, Divider, Popconfirm, Modal, message, Drawer,
    Skeleton, Collapse, Empty, List, Card
} from "antd";
import InputRouteData from "./InputRouteData.jsx";
import { getRouteDataApi, uploadDataApi, deleteDataApi, getVrpHistoryApi } from "../js/api.js";
import moment from 'moment';
import EventBus from 'react-native-event-bus';

import { iconFontUrl } from "../js/config.js";
const IconFont = Icon.createFromIconfontCN({
    scriptUrl: iconFontUrl,
});

const { Panel } = Collapse;

class RouteData extends Component {
    constructor(props) {
        super(props);

        this.state = {
            addVisible: false,
            tableLoading: true,
            routeData: [],
            uploading: false,

            currentName: '',
            drawerVisible: false,
            drawerLoading: false,
            historyData: [],
        };

    }

    componentDidMount() {
        this.refreshData();
    }

    refreshData() {
        this.setState({
            tableLoading: true
        });
        let routeData = [];
        getRouteDataApi().then((res) => {
            res.data.forEach((item, index) => {
                routeData.push({
                    key: index + 1,
                    name: item.name,
                    customerNum: item.customerNum,
                    uploadTime: item.uploadTime,
                });
            });
            this.setState({
                routeData: routeData,
                tableLoading: false
            });
        }).catch((e) => {
            if (e.response) {
                //请求已发出，服务器返回状态码不是2xx。
                console.info(e.response.data)
                console.info(e.response.status)
                console.info(e.response.headers)
            } else if (e.request) {
                // 请求已发出，但没有收到响应
                // e.request 在浏览器里是一个XMLHttpRequest实例，
                // 在node中是一个http.ClientRequest实例
                console.info(e.request)
            } else {
                //发送请求时异常，捕捉到错误
                console.info('error', e.message);
            }
            console.info(e.config)
        });
    }

    handleAddModal = () => {
        this.setState({
            addVisible: !this.state.addVisible
        })
    }

    handleDelete = (name) => {
        deleteDataApi(name).then((res) => {
            if (res.data == "success") {
                message.success("删除成功!");
                this.refreshData();
            } else {
                message.error('删除失败,请稍后再试!');
            }
        }).catch((e) => {
            if (e.response) {
                //请求已发出，服务器返回状态码不是2xx。
                console.info(e.response.data)
                console.info(e.response.status)
                console.info(e.response.headers)
            } else if (e.request) {
                // 请求已发出，但没有收到响应
                // e.request 在浏览器里是一个XMLHttpRequest实例，
                // 在node中是一个http.ClientRequest实例
                console.info(e.request)
            } else {
                //发送请求时异常，捕捉到错误
                console.info('error', e.message);
            }
            console.info(e.config)
        });
    }

    handleCompute = (name) => {
        this.props.history.push({
            pathname: '/compute',
            query: { name }
        });
        EventBus.getInstance().fireEvent("menuOnChange", 'compute');
        // console.log(this.props.history)
    }

    handleVisualization = (e, vrpData) => {
        e.stopPropagation();
        this.props.history.push({
            pathname: '/compute',
            query: { vrpData }
        });
        EventBus.getInstance().fireEvent("menuOnChange", 'compute');
    }

    drawerClose = () => {
        this.setState({
            currentName: '',
            drawerVisible: false,
            drawerLoading: false,
            historyData: [],
        })
    }

    drawerOpen = (name) => {
        this.setState({
            currentName: name,
            drawerVisible: true,
            drawerLoading: true,
        }, () => {
            getVrpHistoryApi(name).then((res) => {
                this.setState({
                    historyData: res.data,
                    drawerLoading: false
                });
            }).catch((e) => {
                if (e.response) {
                    //请求已发出，服务器返回状态码不是2xx。
                    console.info(e.response.data)
                    console.info(e.response.status)
                    console.info(e.response.headers)
                } else if (e.request) {
                    // 请求已发出，但没有收到响应
                    // e.request 在浏览器里是一个XMLHttpRequest实例，
                    // 在node中是一个http.ClientRequest实例
                    console.info(e.request)
                } else {
                    //发送请求时异常，捕捉到错误
                    console.info('error', e.message);
                }
                console.info(e.config)
            });
        });
    }

    onRefInputData = (ref) => {
        this.childInputData = ref
    }

    handleSubmit = e => {
        e.preventDefault();
        const { fileList } = this.childInputData.state;
        // console.log(fileList);
        const formData = new FormData();
        let set = new Set();
        // set.add('timeCu2Cu.txt');
        // set.add('distanceCu2Cu.txt');
        set.add('Cu2Cu.txt')
        set.add('order.txt');
        set.add('center.txt');

        let sendSize = set.size;

        fileList.forEach(file => {
            formData.append("upfile", file);
            set.delete(file.name);
        });

        this.childInputData.props.form.validateFields((err, values) => {
            if (!err) {
                if (fileList.length > sendSize) {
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
                            this.handleAddModal();
                            this.refreshData();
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

    handleReset = () => {
        this.childInputData.props.form.resetFields();
        this.childInputData.setState({
            fileList: [],
        })
    }

    render() {
        const { addVisible, tableLoading, routeData, uploading,
            currentName, drawerVisible, drawerLoading, historyData } = this.state;

        const columns = [{
            title: "序号",
            dataIndex: "key",
            key: "key"
        }, {
            title: "用例名称",
            dataIndex: "name",
            key: "name"
        }, {
            title: "客户数量",
            dataIndex: "customerNum",
            key: "customerNum"
        }, {
            title: "上传时间",
            dataIndex: "uploadTime",
            key: "uploadTime",
            render: text => moment(text).format('YYYY-MM-DD HH:mm:ss')
        }, {
            title: "操作详情",
            key: "action",
            render: (text, record) => (
                <span>
                    <a href="javascript:;" onClick={() => this.handleCompute(record.name)}>路径规划</a>
                    <Divider type="vertical" />
                    <a href="javascript:;" onClick={() => this.drawerOpen(record.name)}>查看规划历史</a>
                    <Divider type="vertical" />
                    <Popconfirm title="确定删除？" okText="确定" cancelText="取消"
                        onConfirm={() => this.handleDelete(record.name)}>
                        <a href="#">删除</a>
                    </Popconfirm>
                </span>
            )
        }];

        const inputCarColumns = [{
            title: '车型编号',
            dataIndex: 'index',
            key: 'index',
        }, {
            title: '容量',
            dataIndex: 'weight',
            key: 'weight',
        }, {
            title: '出行成本',
            dataIndex: 'cost',
            key: 'cost',
        }, {
            title: '提供数量',
            dataIndex: 'num',
            key: 'num',
        }, {
            title: '实际使用数量',
            dataIndex: 'usedNum',
            key: 'usedNum',
            render: (text, row) => {
                return row.usedNum > row.num ? <div style={{ color: 'red' }}>{text}</div> : row.usedNum
            }
        }]

        const collapseArr = historyData.map((vrpData, index) => {
            const extra = (
                <Button
                    type="primary"
                    onClick={(e) => this.handleVisualization(e, vrpData)}
                    style={{
                        marginTop: -6,
                        background: '#00AA55',
                        borderColor: "#00AA55"
                    }}
                >
                    <IconFont type="iconinput" />可视化
                </Button>
            );

            let inputData = [{
                title: '是否使用SPFA算法',
                value: vrpData.isSPFA ? '是' : '否',
            }, {
                title: '车辆续航约束类型',
                value: vrpData.constraintType === 'time' ? '行驶时间' : '行驶距离',
            }, {
                title: vrpData.constraintType === 'time' ? '限制时间' : '限制距离',
                value: vrpData.constraintType === 'time' ? `${vrpData.limitTime}小时` : `${vrpData.limitDistance}公里`,
            }, {
                title: '是否考虑二次配送',
                value: vrpData.isTwiceStep ? '是' : '否',
            },
            vrpData.isTwiceStep ? {
                title: '二次装载时间',
                value: vrpData.twiceLoadingTime + ' 分钟',
            } : null, {
                title: '是否均衡工作量',
                value: vrpData.isBalanceStep ? '是' : '否',
            },
            vrpData.isBalanceStep ? {
                title: '期望平衡指数',
                value: vrpData.balancePlan + ' 分钟',
            } : null];
            for (let i = 0; i < inputData.length; i++) {
                if (inputData[i] === null) {
                    inputData.splice(i, 1);
                    i--;
                }
            }

            let outputData = [{
                title: '总车辆数',
                value: `${vrpData.carNum} 辆`,
            }, {
                title: '车辆是否足够',
                value: vrpData.isCarEnough === true ?
                    <span style={{ color: '#389e0d' }}>足够</span> : <span style={{ color: '#f5222d' }}>不足够</span>,
            }, {
                title: '装载利用率',
                value: `${(vrpData.utilization * 100).toFixed(2)} %`,
            }, {
                title: '总工时 / 车均工时',
                value: `${vrpData.timeAll} / ${(vrpData.timeAll / vrpData.carNum).toFixed(2)} 小时`,
            }, {
                title: '总里程 / 车均里程',
                value: `${vrpData.distanceAll} / ${(vrpData.distanceAll / vrpData.carNum).toFixed(2)} 公里`,
            }];
            if (vrpData.isBalanceStep) {
                outputData.push({
                    title: '平衡指数',
                    value: vrpData.balance + ' 分钟',
                });
            }

            return (
                <Panel
                    className='historyPanel'
                    header={`规划时间：${vrpData.currentDate}`}
                    key={'index' + index}
                    extra={extra}
                >
                    <Divider>输入参数</Divider>
                    <List
                        grid={{ gutter: 12, column: 4 }}
                        dataSource={inputData}
                        renderItem={item => (
                            <List.Item>
                                <Card title={item.title} size='small'>{item.value}</Card>
                            </List.Item>
                        )} />

                    <Divider>规划结果</Divider>
                    <Table
                        columns={inputCarColumns}
                        dataSource={vrpData.carType}
                        rowClassName={(record, index) => index % 2 === 0 ? "rowOne" : "rowTwo"}
                        size="small"
                        style={{ marginBottom: 12 }}
                        pagination={{
                            defaultPageSize: 100,
                            hideOnSinglePage: true
                        }} />
                    <List
                        grid={{ gutter: 12, column: 3 }}
                        dataSource={outputData}
                        renderItem={item => (
                            <List.Item>
                                <Card title={item.title} size='small'>{item.value}</Card>
                            </List.Item>
                        )} />
                </Panel>
            )
        })

        return (
            <div style={{ margin: 24, padding: 24, backgroundColor: '#fff' }}>
                <div style={{ marginBottom: 16 }}>
                    <Button type="primary" onClick={() => this.handleAddModal()} size="large">
                        <Icon type="plus" />新增用例
                    </Button>
                </div>
                <Table
                    dataSource={routeData}
                    columns={columns}
                    loading={tableLoading}
                    locale={{ emptyText: '暂无数据' }}
                    rowClassName={(record, index) => index % 2 === 0 ? "rowOne" : "rowTwo"}
                    pagination={{  //分页
                        total: routeData.length, //数据总数量
                        defaultPageSize: 10, //默认显示几条一页
                        showTotal: function (total) {  //设置显示一共几条数据
                            return '共 ' + total + ' 条数据';
                        },
                        showSizeChanger: true,
                        showQuickJumper: true,
                        pageSizeOptions: [5, 10, 20, 30]
                    }}
                />
                <Modal
                    destroyOnClose={true}
                    title={"新增用例"}
                    width={600}
                    visible={addVisible}
                    onCancel={() => this.handleAddModal()}
                    closable
                    footer={[
                        <Button
                            key="reset"
                            style={{ marginRight: 12 }}
                            size="large"
                            disabled={uploading}
                            onClick={this.handleReset}>重置</Button>
                        ,
                        <Button
                            key="submit"
                            type="primary"
                            size="large"
                            loading={uploading}
                            onClick={this.handleSubmit}>上传</Button>
                    ]}
                >
                    <InputRouteData onRef={this.onRefInputData} that={this} />
                </Modal>
                <Drawer
                    bodyStyle={{ paddingBottom: 80 }}
                    width={800}
                    title={'用例 ' + currentName + ' 的路径规划历史记录'}
                    visible={drawerVisible}
                    onClose={() => this.drawerClose()}
                    destroyOnClose={true}
                    closable
                >
                    <Skeleton loading={drawerLoading} active>
                        {collapseArr.length > 0 ? (
                            <Collapse
                                defaultActiveKey={['index0']}
                                destroyInactivePanel>
                                {collapseArr}
                            </Collapse>
                        ) : <Empty />}
                    </Skeleton>
                    <div style={{
                        position: 'absolute',
                        left: 0,
                        bottom: 0,
                        width: '100%',
                        borderTop: '1px solid #e9e9e9',
                        padding: '10px 16px',
                        background: '#fff',
                        textAlign: 'right',
                    }}>
                        <Button
                            size="large"
                            type="primary"
                            onClick={() => this.drawerClose()}>关闭</Button>
                    </div>
                </Drawer>
            </div >
        );
    }
}

export default RouteData;