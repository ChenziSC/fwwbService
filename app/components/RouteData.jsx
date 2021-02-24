import React, { Component } from "react";
import {
    Icon, Table, Button, Divider, Popconfirm, Modal, message,
} from "antd";
import InputRouteData from "./InputRouteData.jsx";
import { getRouteDataApi, uploadDataApi, deleteDataApi } from "../js/api.js";
import moment from 'moment';

class RouteData extends Component {
    constructor(props) {
        super(props);

        this.state = {
            addVisible: false,
            tableLoading: true,
            routeData: [],
            uploading: false,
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
        this.props.history.push({ pathname: '/compute', query: { name } })
        console.log(this.props.history)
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
                    <a href="javascript:;" onClick={() => this.handleCompute(record.name)}>计算路径</a>
                    <Divider type="vertical" />
                    <Popconfirm title="确定删除？" okText="确定" cancelText="取消"
                        onConfirm={() => this.handleDelete(record.name)}>
                        <a href="#">删除</a>
                    </Popconfirm>
                </span>
            )
        }];

        return (
            <div style={{ margin: 24, padding: 24, backgroundColor: '#fff' }}>
                <div style={{ marginBottom: 16 }}>
                    <Button type="primary" onClick={() => this.handleAddModal()} size="large">
                        <Icon type="plus" />新增用例
                    </Button>
                </div>
                <Table
                    dataSource={this.state.routeData}
                    columns={columns}
                    loading={this.state.tableLoading}
                    locale={{ emptyText: '暂无数据' }}
                    rowClassName={(record, index) => index % 2 === 0 ? "rowOne" : "rowTwo"}
                    pagination={{  //分页
                        total: this.state.routeData.length, //数据总数量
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
                    width={800}
                    visible={this.state.addVisible}
                    onCancel={() => this.handleAddModal()}
                    closable
                    footer={[
                        <Button
                            key="reset"
                            style={{ marginRight: 12 }}
                            size="large"
                            disabled={this.state.uploading}
                            onClick={this.handleReset}>重置</Button>
                        ,
                        <Button
                            key="submit"
                            type="primary"
                            size="large"
                            loading={this.state.uploading}
                            onClick={this.handleSubmit}>上传</Button>
                    ]}
                >
                    <InputRouteData onRef={this.onRefInputData} that={this} />
                </Modal>

            </div>
        );
    }
}

export default RouteData;