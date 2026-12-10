import React, { Component } from "react";
import { Form, Button, Row, Col, InputNumber, Select, } from "antd";
import { getPathExampleNameArrApi } from "../js/api.js";
import EventBus from 'react-native-event-bus';

class uploadClusterForm extends Component {
    constructor(props) {
        super(props);
        this.props.onRef(this);
        this.state = {
            loading: props.loading,
            that: props.that,
            exampleNameArr: [],
            defaultName: undefined,
        }
    }

    componentDidMount() {
        this.refreshData();
        this.getDefaultName();
    }

    static getDerivedStateFromProps(nextProps, preState) {
        return {
            loading: nextProps.loading
        }
    }

    refreshData() {
        getPathExampleNameArrApi()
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

    getDefaultName = () => {
        const query = this.props.that.props.location.query;
        // console.log('query', query)
        let defaultName = query ? query.name : undefined;
        if (defaultName) {
            // this.state.that.onlyPrintPoint(defaultName);
            this.setState({ defaultName });
            EventBus.getInstance().fireEvent("menuOnChange", 'cluster')
        }
    }

    render() {
        const { loading, that, exampleNameArr, defaultName } = this.state;
        const { getFieldDecorator, resetFields } = this.props.form;

        const formItemLayout = {
            labelCol: { span: 7 },
            wrapperCol: { span: 17 },
        };

        const exampleOptions = exampleNameArr.map((d, index) => <Option value={d} key={index}>{d}</Option>);

        return (
            <Form onSubmit={that.handleSubmit222}>
                <Form.Item
                    {...formItemLayout}
                    label='实例名称'>
                    {getFieldDecorator("baseSrc", {
                        initialValue: defaultName,
                        rules: [{
                            required: true,
                            message: "请选择实例名称!"
                        }]
                    })(
                        <Select
                            style={{ width: '100%' }}
                            placeholder="选择实例名称">
                            {exampleOptions}
                        </Select>
                    )}
                </Form.Item>
                <Form.Item
                    {...formItemLayout}
                    label="分段阈值"
                    help={<div>单位：分钟，用于对同辆车进行分段的时间阈值</div>}>
                    {getFieldDecorator("timeDiffLine", {
                        rules: [{ required: false }]
                    })(
                        <InputNumber style={{ width: '100%' }} min={0} max={120} />
                    )}
                </Form.Item>
                <Form.Item
                    {...formItemLayout}
                    label="MDL值"
                    help={<div>最小描述长度(Minimum Description Length)</div>}>
                    {getFieldDecorator("mdlDiffVal", {
                        rules: [{ required: false }]
                    })(
                        <InputNumber style={{ width: '100%' }} min={0} max={50} step={0.01} />
                    )}
                </Form.Item>
                <Form.Item
                    {...formItemLayout}
                    label="EPS"
                    help={<div>计算线段局部密度范围阈值</div>}>
                    {getFieldDecorator("eps", {
                        rules: [{ required: true }]
                    })(
                        <InputNumber style={{ width: '100%' }} min={0} max={50} step={0.1} />
                    )}
                </Form.Item>
                <Form.Item
                    {...formItemLayout}
                    label="局部密度阈值"
                    help={<div>用于判断该局部的密度是否达到簇的标准</div>}>
                    {getFieldDecorator("minLinesCluster", {
                        rules: [{ required: true }]
                    })(
                        <InputNumber style={{ width: '100%' }} min={0} max={10} />
                    )}
                </Form.Item>
                <Form.Item
                    {...formItemLayout}
                    label="代表线段阈值"
                    help={<div>用于计算簇内的代表线段</div>}>
                    {getFieldDecorator("minLinesRepresentative", {
                        rules: [{ required: true }]
                    })(
                        <InputNumber style={{ width: '100%' }} min={0} max={10} />
                    )}
                </Form.Item>
                <Row gutter={16} style={{ marginTop: 20 }}>
                    <Col span={12}>
                        <Button
                            style={{ width: '100%' }}
                            size='large'
                            type="primary"
                            htmlType="submit"
                            loading={loading}>计算</Button>
                    </Col>
                    <Col span={12}>
                        <Button
                            style={{ width: '100%' }}
                            onClick={resetFields}
                            disabled={loading}
                            size='large'>重置</Button>
                    </Col>
                </Row>
            </Form>
        )
    }
}

export default Form.create()(uploadClusterForm);