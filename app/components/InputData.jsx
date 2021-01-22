import React, { Component } from "react";
import {
    Icon, Form, message, Input, Upload, Button,
} from "antd";
import { uploadDataApi } from "../js/api.js";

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



        this.props.form.validateFields((err, values) => {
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
                        help='请上传以下3个txt文件：Cu2Cu.txt(距离信息)、order.txt(订单)、center.txt(配送中心)'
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

export default Form.create()(inputData);