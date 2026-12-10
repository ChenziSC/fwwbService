import React, { Component } from "react";
import { Icon, Form, Button, Row, Col, InputNumber, Select, Checkbox, } from "antd";
import InputCarType from "./InputCarType.jsx";
import { getExampleNameArrApi } from "../js/api.js";

class uploadForm extends Component {
    constructor(props) {
        super(props);
        this.props.onRef(this);
        this.state = {
            loading: props.loading,
            that: props.that,
            carTypeIndex: 1,
            exampleNameArr: [],

            defaultName: undefined,
            defaultSPFA: undefined,
            defaultConstraintType: 'time',
            defaultLimitTime: undefined,
            defaultLimitDistance: undefined,
            defaultExtraSteps: [],
            defaultTwiceLoadingTime: undefined,
            defaultBalancePlan: undefined,
            defaultCarType: [{ limitWeight: '', cost: '', carNum: '' }]
        }
    }

    componentDidMount() {
        this.refreshData();
        this.props.form.setFieldsValue({
            keys: [0],
        });

        if (!this.getDefaultName()) {
            this.getDefaultInputData();
        }
    }

    static getDerivedStateFromProps(nextProps, preState) {
        return {
            loading: nextProps.loading
        }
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

    getDefaultName = () => {
        const query = this.props.that.props.location.query;
        // console.log('query', query)
        let defaultName = query ? query.name : undefined;
        if (defaultName) {
            this.state.that.onlyPrintPoint(defaultName);
            this.props.form.setFieldsValue({
                baseSrc: defaultName,
            })
            return true;
        } else {
            return false
        }
    }

    getDefaultInputData = () => {
        const query = this.props.that.props.location.query;
        let vrpData = query ? query.vrpData : undefined;
        if (vrpData) {
            this.state.that.directlyShowResult(vrpData);

            let extraSteps = [];
            if (vrpData.isTwiceStep) extraSteps.push('twiceStep');
            if (vrpData.isBalanceStep) extraSteps.push('balanceStep');

            for (let i = 0; i < vrpData.carType.length - 1; i++) {
                this.addCarType();
            }

            new Promise((resolve, reject) => {
                setTimeout(resolve);
            }).then(() => {
                let carTypeFields = {};
                vrpData.carType.forEach((item, index) => {
                    carTypeFields[`carType[${index}]`] = {
                        limitWeight: vrpData.carType[index].weight,
                        cost: vrpData.carType[index].cost,
                        carNum: vrpData.carType[index].num
                    };
                });
                this.props.form.setFieldsValue(carTypeFields)
            })


            this.props.form.setFieldsValue({
                baseSrc: vrpData.baseSrc,
                spfa: vrpData.isSPFA,
                constraintType: vrpData.constraintType,
                limitTime: vrpData.limitTime,
                limitDistance: vrpData.limitDistance,
                extraSteps,
            })

            new Promise((resolve, reject) => {
                setTimeout(resolve);
            }).then(() => {
                this.props.form.setFieldsValue({
                    twiceLoadingTime: vrpData.twiceLoadingTime,
                    balancePlan: vrpData.balancePlan,
                })
            })
        }
    }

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

    resetForm = () => {
        this.props.form.resetFields();
        this.setState({
            carTypeIndex: 1,
        }, () => {
            this.props.form.setFieldsValue({
                keys: [0],
            }, () => {
                this.childInput.reset();
            });
        });
    };

    onRefInput = (ref) => {
        this.childInput = ref
    }

    render() {
        const { loading, that, exampleNameArr, defaultName } = this.state;
        const { getFieldDecorator, getFieldValue } = this.props.form;

        const formItemLayout = {
            labelCol: { span: 6 },
            wrapperCol: { span: 18 },
        };
        const formItemLayoutWithOutLabel = {
            wrapperCol: {
                offset: 6,
                span: 18,
            }
        };

        const exampleOptions = exampleNameArr.map((d, index) => <Option value={d} key={index}>{d}</Option>);

        getFieldDecorator('keys', { initialValue: [] });
        const keys = getFieldValue('keys');
        const carTypeFormItems = keys.map((k, index) => (
            <Form.Item
                {...formItemLayout}
                style={{ marginBottom: 4 }}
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
                    <InputCarType onRef={this.onRefInput} width={keys.length === 1 ? '100%' : '256px'} />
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

        const extraSteps = getFieldValue('extraSteps');

        return (
            <Form onSubmit={that.handleSubmit}>
                <Form.Item
                    {...formItemLayout}
                    label='实例名称'>
                    {getFieldDecorator("baseSrc", {
                        rules: [{
                            required: true,
                            message: "请选择实例名称!"
                        }]
                    })(
                        <Select
                            style={{ width: '100%' }}
                            onChange={that.onlyPrintPoint}
                            placeholder="选择实例名称">
                            {exampleOptions}
                        </Select>
                    )}
                </Form.Item>
                <Form.Item
                    {...formItemLayout}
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
                            <Option value={true}>使用</Option>
                            <Option value={false}>不使用</Option>
                        </Select>
                    )}
                </Form.Item>
                <Form.Item
                    {...formItemLayout}
                    label="约束类型"
                    help='根据实例对车辆的约束条件进行选择'>
                    {getFieldDecorator("constraintType", {
                        initialValue: 'time',
                        rules: [{
                            required: true,
                        }]
                    })(
                        <Select style={{ width: '100%' }}>
                            <Option value={'time'}>工作时间</Option>
                            <Option value={'distance'}>行驶里程</Option>
                        </Select>
                    )}
                </Form.Item>
                {this.props.form.getFieldValue('constraintType') === 'time' ? (
                    <Form.Item
                        {...formItemLayout}
                        label="限制工时"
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
                ) : (
                        <Form.Item
                            {...formItemLayout}
                            label="限制里程"
                            help='单位：公里'>
                            {getFieldDecorator("limitDistance", {
                                rules: [{
                                    required: true,
                                    message: "请输入限制行驶里程"
                                }]
                            })(
                                <InputNumber style={{ width: '100%' }} min={0} max={1000} />
                            )}
                        </Form.Item>
                    )
                }
                {carTypeFormItems}
                <Form.Item
                    {...formItemLayoutWithOutLabel}
                    style={{ marginBottom: 12 }}>
                    <Button type="dashed" onClick={this.addCarType} style={{ width: '100%' }}>
                        <Icon type="plus" /> 添加车型
                    </Button>
                </Form.Item>
                <Form.Item
                    {...formItemLayout}
                    label="扩展需求">
                    {getFieldDecorator('extraSteps', {
                        rules: [{
                            required: false,
                            message: "请选择扩展需求"
                        }]
                    })(
                        <Checkbox.Group style={{ width: '100%', marginTop: 10 }}>
                            <Row>
                                <Col span={12}>
                                    <Checkbox value="twiceStep">考虑二次配送</Checkbox>
                                </Col>
                                <Col span={12}>
                                    <Checkbox value="balanceStep">考虑用时均衡</Checkbox>
                                </Col>
                            </Row>
                        </Checkbox.Group>,
                    )}
                </Form.Item>
                {extraSteps && extraSteps.indexOf('twiceStep') >= 0 ?
                    <Form.Item
                        {...formItemLayout}
                        label="装载时间"
                        help={<div>单位：分钟<br />指车辆在第二次配送前的货物装填时间，假定所有车辆每次的装填时间固定</div>}>
                        {getFieldDecorator("twiceLoadingTime", {
                            rules: [{
                                required: true,
                                message: "请输入二次装载时间"
                            }]
                        })(
                            <InputNumber style={{ width: '100%' }} min={0} max={60} />
                        )}
                    </Form.Item> : null
                }
                {extraSteps && extraSteps.indexOf('balanceStep') >= 0 ?
                    <Form.Item
                        {...formItemLayout}
                        label="平衡指数"
                        help={<div>单位：分钟<br />指所有使用车辆的最大工时差，程序只会使结果尽量满足平衡条件，不确保一定满足</div>}>
                        {getFieldDecorator("balancePlan", {
                            rules: [{
                                required: true,
                                message: "请输入时间平衡指数"
                            }]
                        })(
                            <InputNumber style={{ width: '100%' }} min={0} max={60} />
                        )}
                    </Form.Item> : null
                }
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
                            onClick={this.resetForm}
                            disabled={loading}
                            size='large'>重置</Button>
                    </Col>
                </Row>
            </Form>
        )
    }
}

export default Form.create()(uploadForm);