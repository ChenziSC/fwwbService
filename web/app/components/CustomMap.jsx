import React, { PureComponent } from "react";
import { Button, Row, Col, Statistic, Switch as AntdSwitch, Tooltip, Icon } from "antd";
import { Map as AMap, Markers, InfoWindow } from 'react-amap';
import { iconFontUrl } from "../js/config.js";
const IconFont = Icon.createFromIconfontCN({
    scriptUrl: iconFontUrl,
});

class CustomMap extends PureComponent {
    constructor(props) {
        super(props);
        this.props.onRef(this);
        this.state = {
            vrpData: props.vrpData,
            that: props.that,
            exampleName: props.exampleName,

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
            infoWindowCustomer: '',
            markers: props.markers,
            colors: props.colors,
            Polylines: props.Polylines,
            PolylinesTwice: props.PolylinesTwice,
            useClusterChecked: true,

            lastInfoWindowCustomer: '',
        };
        this.mapEvents = {
            created: (e) => {
                this.mapElement = e;
                // console.log('mapElement', e)
            }
        }
        this.markersEvents = {
            click: (MapsOption, marker) => {
                let extData = marker.getExtData();
                console.log(extData)
                this.openInfoWindow(extData.customer);
            },
        }
        this.lineEvents = {
            click: (e) => {
                let routeIndex = e.target.w.extData.routeIndex;
                props.that.linkRoute(routeIndex);
            },
        }
    }

    componentWillReceiveProps(nextProps) {
        if (this.props.infoWindowShow !== nextProps.infoWindowShow) return;

        let { lastInfoWindowCustomer, } = this.state;
        if (nextProps.exampleName !== this.state.exampleName) {
            lastInfoWindowCustomer = '';
        }
        this.setState({
            vrpData: nextProps.vrpData,
            exampleName: nextProps.exampleName,
            markers: [...nextProps.markers],
            Polylines: nextProps.Polylines,
            PolylinesTwice: nextProps.PolylinesTwice,
            lastInfoWindowCustomer,
        });
        console.log('componentWillReceiveProps')
    }

    shouldComponentUpdate(nextProps, nextState) {
        if (this.props.infoWindowShow !== nextProps.infoWindowShow) return false;
        return true;
    }

    useClusterOnChange = (checked) => {
        this.setState({
            useClusterChecked: checked,
        })
    }

    markersRender = (extData) => {
        let customer = extData.customer;
        let visible = extData.visible;
        let { routeOfEveryCustomer, indexOfEveryCustomerInRoute } = this.state.vrpData;
        let { colors } = this.state;
        if (customer === this.state.vrpData.center) {
            return <IconFont key='center' type={'iconxing'} style={{ fontSize: 30 }} />
        } else if (!visible) {
            return null;
        } else {
            let backgroundColor;
            let afterCompute = true;
            if (routeOfEveryCustomer === undefined) {
                backgroundColor = '#1890ff';
                afterCompute = false;
            } else {
                backgroundColor = colors[routeOfEveryCustomer[customer] % colors.length];
            }

            return (
                <div
                    key={customer + backgroundColor}
                    style={{
                        width: 10,
                        height: 10,
                        backgroundColor: backgroundColor,
                        opacity: 0.7,
                        borderRadius: '50%',
                        border: '0.5px dashed'
                    }} >
                    {/* {afterCompute ?
                        <span style={{
                            color: '#000000',
                            position: 'absolute',
                            fontSize: 12,
                            transform: 'scale(0.8) translate3d(12px, -12px, 0px)',
                            zIndex: 100,
                        }}>{indexOfEveryCustomerInRoute[customer]}</span> : null
                    } */}
                </div>
            )
        }
    }

    openInfoWindow = (customer) => {
        this.setState({
            infoWindowVisible: true,
            infoWindowCustomer: customer,
        })
    }

    closeInfoWindow = () => {
        let { infoWindowCustomer } = this.state;
        this.setState({
            infoWindowCustomer: '',
            infoWindowVisible: false,
            lastInfoWindowCustomer: infoWindowCustomer
        })
    }

    render() {
        console.log('render')
        const { vrpData, that } = this.state;
        const { amapkey, version, plugins, zoom, center, mapStyle, features } = this.state;
        const { infoWindowVisible, infoWindowCustomer, lastInfoWindowCustomer, useClusterChecked,
            markers, Polylines, PolylinesTwice, } = this.state;

        let InfoWindowX, InfoWindowY;
        if (JSON.stringify(vrpData) === '{}') {
            InfoWindowX = 120;
            InfoWindowY = 30;
        } else {
            if (infoWindowCustomer !== '') {
                InfoWindowX = vrpData.pointData[infoWindowCustomer].GpsX;
                InfoWindowY = vrpData.pointData[infoWindowCustomer].GpsY;
            } else if (lastInfoWindowCustomer === '') {
                InfoWindowX = vrpData.pointData[vrpData.center].GpsX;
                InfoWindowY = vrpData.pointData[vrpData.center].GpsY;
            } else {
                InfoWindowX = vrpData.pointData[lastInfoWindowCustomer].GpsX;
                InfoWindowY = vrpData.pointData[lastInfoWindowCustomer].GpsY;
            }
        }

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
                {PolylinesTwice}
                <InfoWindow
                    position={{
                        longitude: InfoWindowX,
                        latitude: InfoWindowY
                    }}
                    visible={infoWindowVisible}
                    isCustom>
                    {infoWindowCustomer === vrpData.center ?
                        <Row gutter={12} style={{ width: 220 }}>
                            <Col span={24} style={{ marginBottom: 12 }}>
                                <Statistic
                                    title={<span style={{ fontSize: '1.5em' }}>配送中心</span>}
                                    value={infoWindowVisible ? infoWindowCustomer : null}
                                    groupSeparator='' />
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
                        :
                        <Row gutter={12} style={{ width: 220 }}>
                            <Col span={24} style={{ marginBottom: 12 }}>
                                <Statistic
                                    title={<span style={{ fontSize: '1.5em' }}>客户名称</span>}
                                    value={infoWindowVisible ? infoWindowCustomer : null}
                                    groupSeparator='' />
                            </Col>
                            <Col span={12}>
                                <Statistic
                                    title="所需货物数量"
                                    value={infoWindowVisible ? vrpData.pointData[infoWindowCustomer].weight : null}
                                    precision={2} />
                            </Col>
                            <Col span={12}>
                                <Statistic
                                    title="服务时间"
                                    suffix='分钟'
                                    value={infoWindowVisible ? (vrpData.pointData[infoWindowCustomer].waitTime / 60).toFixed(2) : null} />
                            </Col>
                            {vrpData.routeOfEveryCustomer !== undefined ?
                                <Col span={24} style={{ marginTop: 12 }}>
                                    <Button
                                        block
                                        type="primary"
                                        onClick={() =>
                                            that.linkRoute(vrpData.routeOfEveryCustomer[infoWindowCustomer])}>查看路线详情</Button>
                                </Col> : null
                            }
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
                    }
                </InfoWindow>
            </AMap>
        )
    }
}

export default CustomMap;