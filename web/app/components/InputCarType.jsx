import React, { Component } from "react";
import { Input, Row, Col, } from "antd";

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
                <Col span={8} style={{ width: '32%' }}>
                    <Input
                        onChange={(e) => this.limitWeightChange(e.target.value)}
                        value={limitWeight}
                        placeholder="车辆容量" />
                </Col>
                <Col span={8} style={{ width: '32%' }}>
                    <Input
                        onChange={(e) => this.costChange(e.target.value)}
                        value={cost}
                        placeholder="单车成本" />
                </Col>
                <Col span={8} style={{ width: '32%' }}>
                    <Input
                        onChange={(e) => this.carNumChange(e.target.value)}
                        value={carNum}
                        placeholder="提供数量" />
                </Col>
            </Row>
        )
    }
}

export default InputCarType;