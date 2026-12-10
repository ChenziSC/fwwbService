import React, { Component } from "react";
import {
    Icon, Table, Button, Divider, Popconfirm, message, Row, Col, Upload, List, Card,
} from "antd";
import { getPathDataApi, uploadPathDataApi, deletePathDataApi } from "../js/api.js";
import moment from 'moment';

class PathData extends Component {
    constructor(props) {
        super(props);

        this.state = {
            tableLoading: true,
            fileList: [],
            PathData: [],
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
        let PathData = [];
        getPathDataApi().then((res) => {
            res.data.forEach((item, index) => {
                PathData.push({
                    key: index + 1,
                    name: item.name,
                    pointNum: item.pointNum,
                    uploadTime: item.uploadTime,
                });
            });
            this.setState({
                PathData: PathData,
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

    handleDelete = (name) => {
        deletePathDataApi(name).then((res) => {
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

    handleCluster = (name) => {
        this.props.history.push({ pathname: '/cluster', query: { name } });
    }

    handleUpload = () => {
        const { fileList } = this.state;
        const file = fileList[0];
        const formData = new FormData();
        formData.append("upfile", file);

        if (JSON.stringify(file) === "{}") {
            message.error('上传文件为空！');
            return;
        } else if (file.name.indexOf('.csv') === -1) {
            message.error('目前暂只支持csv格式！');
            return;
        }

        this.setState({
            uploading: true
        });
        uploadPathDataApi(formData)
            .then(res => {
                if (res.data === "success") {
                    message.success("上传成功！");
                    this.setState({
                        fileList: []
                    })
                    this.refreshData();
                } else if (res.data === "exist") {
                    message.error("用例已存在!");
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


    render() {
        const { tableLoading, fileList, PathData, uploading } = this.state;

        const columns = [{
            title: "序号",
            dataIndex: "key",
            key: "key"
        }, {
            title: "用例名称",
            dataIndex: "name",
            key: "name"
        }, {
            title: "轨迹数量",
            dataIndex: "pointNum",
            key: "pointNum"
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
                    <a href="javascript:;" onClick={() => this.handleCluster(record.name)}>计算聚合轨迹</a>
                    <Divider type="vertical" />
                    <Popconfirm title="确定删除？" okText="确定" cancelText="取消"
                        onConfirm={() => this.handleDelete(record.name)}>
                        <a href="#">删除</a>
                    </Popconfirm>
                </span>
            )
        }];

        const uploadProps = {
            onRemove: file => {
                this.setState({ fileList: [] });
            },
            beforeUpload: file => {
                console.log(file)
                this.setState({ fileList: [file] });
                return false;
            },
            fileList,
        };

        let listData = [];
        if (fileList.length > 0) {
            const file = fileList[0];
            listData = [{
                title: '文件名',
                value: file.name,
            }, {
                title: '文件大小',
                value: (file.size / 1024 / 1024).toFixed(2) + " MB",
            }, {
                title: '最近修改时间',
                value: moment(file.lastModified).format("YYYY-MM-DD HH:mm:ss"),
            }];
        }


        return (
            <div style={{ margin: 24, padding: 24, backgroundColor: '#fff' }}>
                <div style={{ display: 'flex' }}>
                    <div style={{
                        textAlign: 'center',
                        width: 127,
                        flex: '0 1 120px'
                    }}>
                        <Upload {...uploadProps}>
                            <Button
                                style={{
                                    width: 127,
                                    height: 127,
                                    backgroundColor: '#fafafa',
                                    fontSize: 16
                                }}
                                disabled={uploading}>
                                <Icon type="upload" />选择文件
                            </Button>
                        </Upload>
                    </div>
                    {listData.length > 0 ?
                        <div style={{ flex: '1', padding: '0 24px' }}>
                            <List
                                grid={{ gutter: 18, column: 3 }}
                                dataSource={listData}
                                renderItem={item => (
                                    <List.Item>
                                        <Card title={item.title}>{item.value}</Card>
                                    </List.Item>
                                )} />
                            <Row gutter={24} style={{ textAlign: 'center' }}>
                                <Col span={12}>
                                    <Button
                                        style={{ width: '80%' }}
                                        type="primary"
                                        size='large'
                                        onClick={this.handleUpload}
                                        loading={uploading}
                                    >
                                        <Icon type="plus" />确认上传
                                    </Button>
                                </Col>
                                <Col span={12}>
                                    <Button
                                        style={{ width: '80%' }}
                                        size="large"
                                        loading={uploading}
                                        onClick={() => {
                                            this.setState({ fileList: [] })
                                        }}>放弃</Button>
                                </Col>
                            </Row>
                        </div> : null
                    }
                </div>

                <Table
                    style={{ marginTop: 24 }}
                    dataSource={PathData}
                    columns={columns}
                    loading={tableLoading}
                    locale={{ emptyText: '暂无数据' }}
                    rowClassName={(record, index) => index % 2 === 0 ? "rowOne" : "rowTwo"}
                    pagination={{  //分页
                        total: PathData.length, //数据总数量
                        defaultPageSize: 10, //默认显示几条一页
                        showTotal: function (total) {  //设置显示一共几条数据
                            return '共 ' + total + ' 条数据';
                        },
                        showSizeChanger: true,
                        showQuickJumper: true,
                        pageSizeOptions: [5, 10, 20, 30]
                    }}
                />

            </div>
        );
    }
}

export default PathData;