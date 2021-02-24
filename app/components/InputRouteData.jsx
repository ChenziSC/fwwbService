import React, { Component } from "react";
import {
    Icon, Form, Input, Upload, Button,
} from "antd";

class inputRouteData extends Component {
    constructor(props) {
        super(props);
        this.props.onRef(this);
        this.state = {
            fileList: [],
            that: props.that,
        };

    }

    componentDidMount() {

    }

    componentWillReceiveProps(nextProps) {
        this.setState({
            that: nextProps.that,
        });
    }

    render() {
        const { fileList, that } = this.state;
        const { getFieldDecorator } = this.props.form;
        const { uploading } = this.state.that;

        const formItemLayout = {
            labelCol: { span: 4 },
            wrapperCol: { span: 20 }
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
            <Form {...formItemLayout} onSubmit={that.handleSubmit}>
                <Form.Item label="用例名称">
                    {getFieldDecorator("name", {
                        rules: [{
                            required: true,
                            message: "请输入用例名称"
                        }]
                    })(
                        <Input
                            style={{
                                width: 540
                            }}
                            size="large"
                            placeholder="输入用例名称"
                        />
                    )}
                </Form.Item>
                <Form.Item
                    label="选择文件"
                    help='请上传包含名为以下3个文件的文件夹：Cu2Cu(距离信息)、order(订单)、center(配送中心)'
                >
                    {getFieldDecorator("data", {
                        rules: [{
                            required: true,
                            message: "请选择文件"
                        }]
                    })(
                        <Upload {...props}>
                            <Button
                                style={{
                                    width: 127,
                                    height: 127,
                                    margin: '12px 0',
                                    backgroundColor: '#fafafa'
                                }}
                                disabled={uploading}>
                                <Icon type="upload" />选择文件
                            </Button>
                        </Upload>
                    )}
                </Form.Item>
            </Form>
        )
    }
}

export default Form.create()(inputRouteData);