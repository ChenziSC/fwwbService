import React, { Component, Fragment } from "react";
import { Collapse, Empty, List, Card, Divider, Steps, Checkbox, Tag, } from "antd";

const { Panel } = Collapse;
const { Step } = Steps;

class ResultPanel extends Component {
    constructor(props) {
        super(props);
        this.props.onRef(this);
        this.state = {
            vrpData: props.vrpData,
            that: props.that,
            showOneRouteIndex: props.showOneRouteIndex,
            routeActiveKey: ['route0'],
            polylinesVisible: props.polylinesVisible,
            colors: props.colors
        }
    }

    static getDerivedStateFromProps(nextProps, preState) {
        return {
            vrpData: nextProps.vrpData,
            showOneRouteIndex: nextProps.showOneRouteIndex,
            polylinesVisible: nextProps.polylinesVisible
        }
    }

    routeCollapseOnChange = (key) => {
        this.setState({
            routeActiveKey: key
        })
    }

    linkRoute = (routeIndex) => {
        let timeout = null;
        let { routeActiveKey } = this.state;
        if (routeActiveKey.indexOf('route' + routeIndex) == -1) {
            routeActiveKey.push('route' + routeIndex);
        }
        this.setState({
            routeActiveKey
        }, () => {
            if (timeout) clearTimeout(timeout);
            timeout = setTimeout(() => {
                let routeDom = document.getElementById('route' + routeIndex);
                // console.log(this.getElementTop(routeDom, document.getElementById('infoWindow')))
                document.getElementById('infoWindow').scrollTo({
                    top: this.getElementTop(routeDom, document.getElementById('infoWindow')),
                    behavior: "smooth"
                })
            }, 800);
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
        return actualTop;
    }

    render() {
        const { vrpData, showOneRouteIndex, polylinesVisible, that,
            colors, routeActiveKey } = this.state;

        const staticData = [{
            title: '总车辆数',
            value: `${vrpData.carNum} 辆`,
        }, {
            title: '装载利用率',
            value: `${(vrpData.utilization * 100).toFixed(2)} %`,
        }, {
            title: '总工时 / 车均工时',
            value: `${vrpData.timeAll} / ${(vrpData.timeAll / vrpData.carNum).toFixed(2)} 小时`,
        }, {
            title: '总里程 / 车均里程',
            value: `${vrpData.distanceAll} / ${(vrpData.distanceAll / vrpData.carNum).toFixed(2)} 公里`,
        }, {
            title: '平衡指数',
            value: vrpData.balance + ' 分钟',
        }, {
            title: '车辆是否足够',
            value: vrpData.isCarEnough === true ?
                <span style={{ color: '#389e0d' }}>足够</span> : <span style={{ color: '#f5222d' }}>不足够</span>,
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
                    title: '车辆容量',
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
                        {index2 == 0 ? null : <span>{'->'}</span>}
                        <Tag
                            color='blue'
                            style={{ margin: 4, cursor: 'pointer' }}
                            onClick={() => that.openInfoWindow(d2)}>
                            {d2}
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
                            {index2 == 0 ? null : <span>{'->'}</span>}
                            <Tag
                                color='purple'
                                style={{ margin: 4, cursor: 'pointer' }}
                                onClick={() => that.openInfoWindow(d2)}>
                                {d2}
                            </Tag>
                        </span>
                    )
                }

                const extra = (
                    <Fragment>
                        <div
                            style={{
                                display: 'inline-block',
                                position: 'absolute',
                                width: 12,
                                height: 12,
                                marginTop: 5,
                                left: 100,
                                background: colors[index % colors.length],
                                borderRadius: '50%',
                                opacity: 0.8,
                            }} />
                        <Checkbox
                            onClick={(e) => that.singleRouteOnClick(e, index)}
                            checked={polylinesVisible[index]}>展示路线</Checkbox>
                        <Checkbox
                            onClick={(e) => that.onlyOneRouteOnClick(e, index)}
                            checked={showOneRouteIndex === index}>只看这条</Checkbox>
                    </Fragment>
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
                            title={'第一次配送 (实线)'}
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
                        {d.arrayTwice ?
                            <Card
                                title={'第二次配送 (虚线)'}
                                size='small'
                                style={{ marginTop: 12, background: '#f9f0ff', border: '1px solid #d3adf7', borderRadius: '10px' }}
                                headStyle={{ color: '#722ed1', borderBottom: '1px solid #d3adf7' }}
                                bodyStyle={{ color: '#722ed1' }}
                            >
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
                                </div>
                            </Card> : null
                        }
                    </Panel>
                )
            });
        }

        let allSteps = 4;
        if (vrpData.twiceStep) allSteps++;
        if (vrpData.balanceStep) allSteps++;

        return vrpData.route == undefined ? <Empty /> :
            <Fragment>
                <Divider>基础数据</Divider>
                <List
                    grid={{ gutter: 16, column: 2 }}
                    dataSource={staticData}
                    renderItem={item => (
                        <List.Item>
                            <Card title={item.title} size='small'>{item.value}</Card>
                        </List.Item>
                    )} />
                <Steps direction="vertical" size='small' current={allSteps}>
                    <Step title="读取数据" description={'花费时间 ' + (vrpData.timeInitData / 1000) + ' 秒'} />
                    <Step title="选择车型并考虑车辆的时间(里程)限制" description={'花费时间 ' + (vrpData.timeGetInitLines / 1000) + ' 秒'} />
                    {vrpData.twiceStep ?
                        <Step title="考虑二次配送的计算" description={'花费时间 ' + (vrpData.timeTwiceLine / 1000) + ' 秒'} /> : null
                    }
                    {vrpData.balanceStep ?
                        <Step title="考虑用时均衡的计算" description={'花费时间 ' + (vrpData.timeBalance / 1000) + ' 秒'} /> : null
                    }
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
                    destroyInactivePanel>
                    {routeCollapse}
                </Collapse>
            </Fragment>
    }
}

export default ResultPanel;