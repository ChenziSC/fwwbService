import React, { PureComponent } from "react";
import { Button, Row, Col, Statistic, Switch as AntdSwitch, Tooltip, Icon } from "antd";
import { Map as AMap, Markers, InfoWindow } from 'react-amap';
import { iconFontUrl } from "../js/config.js";
const IconFont = Icon.createFromIconfontCN({
    scriptUrl: iconFontUrl,
});

class ClusterMap extends PureComponent {
    constructor(props) {
        super(props);
        this.props.onRef(this);
        this.state = {
            //map相关
            amapkey: '3d5dee6d42e340887ff3e61239126a34',
            version: '1.4.15',
            plugins: [
                'Scale',
                'OverView',
                // 'ControlBar', // v1.1.0 新增
                { name: 'ToolBar', }
            ],
            zoom: 14,
            center: [116.395577, 39.892257],
            mapStyle: 'light',
            features: ['bg', 'road', 'building'],

            infoWindowVisible: false,
            infoWindowClusterId: -1,
            infoWindowClusterPointSize: 0,
            infoWindowX: 120,
            infoWindowY: 30,

            markers: props.markers,
            colors: props.colors,
            Polylines: props.Polylines,
            useClusterChecked: true,
        };
        this.mapEvents = {
            created: (e) => {
                this.mapElement = e;
            }
        };
        this.markersEvents = {
            click: (MapsOption, marker) => {
                let extData = marker.getExtData();
                this.openInfoWindow(extData);
            },
        };
    }

    // componentWillReceiveProps(nextProps) {
    //     console.log(JSON.stringify(nextProps.markers))
    //     console.log(JSON.stringify(nextProps.Polylines))
    //     this.setState({
    //         markers: nextProps.markers,
    //         Polylines: nextProps.Polylines,
    //     });
    //     console.log('componentWillReceiveProps')
    // }

    static getDerivedStateFromProps(nextProps, preState) {
        return {
            markers: nextProps.markers,
            Polylines: nextProps.Polylines
        }
    }

    useClusterOnChange = (checked) => {
        this.setState({
            useClusterChecked: checked,
        })
    }

    markersRender = (extData) => {
        let { colors } = this.state;
        let backgroundColor = colors[extData.clusterId % colors.length]

        return (
            <div style={{
                width: extData.divLength,
                height: extData.divLength,
                backgroundColor: backgroundColor,
                opacity: 0.7,
                borderRadius: '50%',
            }} />
        )
    }

    openInfoWindow = (extData) => {
        console.log(extData)
        this.setState({
            infoWindowVisible: true,
            infoWindowClusterId: extData.clusterId,
            infoWindowClusterPointSize: extData.divLength / 2,
            infoWindowX: extData.position.longitude,
            infoWindowY: extData.position.latitude,
        })
    }

    closeInfoWindow = () => {
        this.setState({
            infoWindowVisible: false,
            infoWindowClusterId: -1,
            infoWindowClusterPointSize: 0,
        })
    }

    render() {
        const { amapkey, version, plugins, zoom, center, mapStyle, features } = this.state;
        const { useClusterChecked, markers, Polylines, } = this.state;
        const { infoWindowVisible, infoWindowClusterId, infoWindowClusterPointSize,
            infoWindowX, infoWindowY } = this.state;

        // console.log(markers)
        let m = <Markers
            markers={markers}
            render={this.markersRender}
            useCluster={useClusterChecked}
            events={this.markersEvents}
        />

        return (
            <AMap
                amapkey={amapkey}
                version={version}
                zoom={zoom}
                center={center}
                plugins={plugins}
                mapStyle={mapStyle}
                features={features}
                events={this.mapEvents}>
                <Tooltip title="可以提高性能，减少地图卡顿。">
                    <AntdSwitch
                        style={{ position: 'absolute', top: 24, right: 24, zIndex: 1500 }}
                        onChange={this.useClusterOnChange}
                        defaultChecked={true}
                        checkedChildren="聚合坐标点 开"
                        unCheckedChildren="聚合坐标点 关" />
                </Tooltip>
                {m}
                {Polylines}
                <InfoWindow
                    position={{
                        longitude: infoWindowX,
                        latitude: infoWindowY
                    }}
                    visible={infoWindowVisible}
                    isCustom>
                    <Row gutter={12} style={{ width: 220 }}>
                        <Col span={9}>
                            <Statistic
                                title={<span style={{ fontSize: '1.2em' }}>轨迹编号</span>}
                                value={infoWindowClusterId} />
                        </Col>
                        <Col span={15}>
                            <Statistic
                                title="包含原数据点数量"
                                value={infoWindowClusterPointSize} />
                        </Col>
                        <Col span={24} style={{ marginTop: 12 }}>
                            <Button
                                block
                                style={{
                                    color: '#ff7875',
                                    border: '1px solid #ff7875',
                                }}
                                onClick={() => this.closeInfoWindow()}>关闭窗口</Button>
                        </Col>
                    </Row>
                </InfoWindow>
            </AMap>
        )
    }
}

export default ClusterMap;