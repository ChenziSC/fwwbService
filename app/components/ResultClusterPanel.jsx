import React, { Component, Fragment } from "react";
import { Empty, List, Card, Divider, Tooltip, Descriptions, } from "antd";

class ResultClusterPanel extends Component {
    constructor(props) {
        super(props);
        this.props.onRef(this);
        this.state = {
            clusterData: props.clusterData,
            that: props.that,
            showOneRouteIndex: props.showOneRouteIndex,
            colors: props.colors,

        }
    }

    static getDerivedStateFromProps(nextProps, preState) {
        return {
            clusterData: nextProps.clusterData,
            showOneRouteIndex: nextProps.showOneRouteIndex,
            polylinesVisible: nextProps.polylinesVisible
        }
    }

    render() {
        const { clusterData, that, showOneRouteIndex, colors } = this.state;

        const staticData = [{
            title: '算法花费时间',
            value: clusterData.computeTime / 1000 + ' 秒',
        }, {
            title: '原数据车辆总数',
            value: clusterData.carNum
        }, {
            title: '原数据轨迹点数量',
            value: clusterData.prePointNum,
        }, {
            title: '剩余轨迹点数量',
            value: clusterData.afterPointNum,
        }, {
            title: '轨迹聚类簇数量',
            value: clusterData.clusterNum,
        }, {
            title: '剩余有效路径数量',
            value: clusterData.lineNum,
        }];

        let representative;
        if (Array.isArray(clusterData.route)) {
            representative = clusterData.route.map((d, index) =>
                <Tooltip
                    placement='right'
                    title={showOneRouteIndex === d.clusterId ? '已展示此轨迹' : '点击查看单条轨迹'}>
                    <div className='repDiv' onClick={() => that.onlyOneRouteOnClick(d.clusterId)}>
                        <Descriptions
                            className='representative'
                            style={{
                                cursor: 'pointer',
                                backgroundColor: showOneRouteIndex === d.clusterId ? '#f3f3f3' : '#fcfdfc',
                                border: '1px solid #aaaaaa',
                                borderRadius: 8,
                                padding: 8,
                                marginBottom: 8,
                            }}
                            title={
                                <Fragment>
                                    {"轨迹 " + d.clusterId}
                                    <div style={{
                                        display: 'inline-block',
                                        position: 'absolute',
                                        width: 12,
                                        height: 12,
                                        left: 100,
                                        marginTop: 6,
                                        background: colors[index % colors.length],
                                        borderRadius: '50%',
                                        opacity: 0.8,
                                    }} />
                                </Fragment>

                            }
                            size='small'
                            column={2}>
                            <Descriptions.Item label="所含路径数量">{d.lineSize}</Descriptions.Item>
                            <Descriptions.Item label="轨迹长度">{d.pointNum}</Descriptions.Item>
                        </Descriptions>
                    </div>
                </Tooltip>
            )
        }

        return clusterData.route == undefined ? <Empty /> :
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

                <Divider>代表路径</Divider>
                {representative}
            </Fragment>
    }
}
export default ResultClusterPanel;