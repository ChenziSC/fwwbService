import React, { Component } from "react";
import { Icon, message, Collapse, Spin, } from "antd";
import UploadClusterForm from "./UploadClusterForm.jsx";
import ResultClusterPanel from "./ResultClusterPanel.jsx";
import ClusterMap from "./ClusterMap.jsx";
import { getClusterResultApi, getPathPointDataApi } from "../js/api.js";
import { Polyline } from 'react-amap';
import testData from '../js/testDataCluster.js'

const { Panel } = Collapse;


class Cluster extends Component {
    constructor(props) {
        super(props);

        this.state = {
            loading: false,
            clusterData: {},
            exampleName: '',

            //map相关
            markers: [],
            Polylines: [],
            showOneRouteIndex: -1,
            colors: ['#c23531', '#2f4554', '#61a0a8', '#d48265', '#ff927b', '#734a12',
                '#00c70f', '#ca8622', '#bda29a', '#6e7074', '#8a2be2', '#ff74dc'],

            //信息窗口,抽屉
            infoWindowShow: true,
        };
    }


    // onlyPrintPoint = (exampleName) => {
    //     getPathPointDataApi(exampleName).then(res => {
    //         if (res.data.length > 0) {
    //             let markers = res.data.map((d) => {
    //                 return {
    //                     position: {
    //                         longitude: d.GpsX,
    //                         latitude: d.GpsY
    //                     },
    //                     offset: { x: -2, y: -2 },

    //                     // // 这个属性就可以用来确定点击的是哪个坐标点
    //                     divLength: 4,
    //                     clusterId: 0,
    //                 }
    //             })

    //             this.setState({
    //                 clusterData: {},
    //                 exampleName: exampleName,
    //                 markers: markers,
    //                 Polylines: [],
    //                 showOneRouteIndex: -1,
    //             }, () => {
    //                 this.childMap.closeInfoWindow();
    //                 this.childMap.mapElement.setFitView();
    //             })
    //         } else {
    //             message.error('发生错误！');
    //         }
    //     }).catch(e => {
    //         if (e.response) {
    //             //请求已发出，服务器返回状态码不是2xx。
    //             console.info(e.response.data);
    //             console.info(e.response.status);
    //             console.info(e.response.headers);
    //         } else if (e.request) {
    //             // 请求已发出，但没有收到响应
    //             // e.request 在浏览器里是一个XMLHttpRequest实例，
    //             // 在node中是一个http.ClientRequest实例
    //             console.info(e.request);
    //         } else {
    //             //发送请求时异常，捕捉到错误
    //             console.info("error", e.message);
    //         }
    //         console.info(e.config);
    //     });
    // }

    handleSubmit = e => {
        e.preventDefault();
        this.childForm.props.form.validateFields((err, values) => {
            if (!err) {
                console.log('handleSubmit', values)
                this.setState({
                    loading: true,
                });

                if (!values.mdlDiffVal) {
                    values.mdlDiffVal = 15.15;
                }
                if (!values.timeDiffLine) {
                    values.timeDiffLine = 10;
                }

                getClusterResultApi(values).then(res => {
                    if (!res.data.fail) {
                        let clusterData = JSON.parse(JSON.stringify(res.data));

                        let { colors } = this.state;
                        let Polylines = [];
                        let markers = [];

                        clusterData.route.forEach((everyRoute, index) => {
                            let path = [];
                            for (let p of everyRoute.line) {
                                path.push({
                                    longitude: p.GpsX,
                                    latitude: p.GpsY
                                });

                                let divLength = p.clusterPointSize * 2;
                                markers.push({
                                    position: {
                                        longitude: p.GpsX,
                                        latitude: p.GpsY
                                    },
                                    offset: { x: -divLength / 2, y: -divLength / 2 },
                                    divLength,
                                    clusterId: everyRoute.clusterId,
                                    visible: true,
                                })
                            }

                            Polylines.push(
                                <Polyline
                                    key={'path' + index}
                                    path={path}
                                    visible={true}
                                    style={{
                                        geodesic: true,
                                        strokeColor: colors[everyRoute.clusterId % colors.length],
                                        strokeOpacity: 0.7,
                                        strokeWeight: 2,
                                        strokeStyle: "dashed",
                                        lineJoin: 'round',
                                        lineCap: 'round',
                                    }} />
                            );
                        });

                        this.setState({
                            clusterData,
                            markers,
                            Polylines,
                            showOneRouteIndex: -1,
                            loading: false,
                        }, () => {
                            this.childMap.closeInfoWindow();
                            this.childMap.mapElement.setFitView();
                        });
                        message.success("计算完成！");
                    } else {
                        message.error('发生错误：' + res.data.fail);
                        this.setState({ loading: false, })
                    }
                }).catch(e => {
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

    handleSubmit222 = e => {
        e.preventDefault();
        this.childForm.props.form.validateFields((err, values) => {
            if (!err) {
                this.setState({
                    loading: true,
                });

                if (!values.mdlDiffVal) {
                    values.mdlDiffVal = 15.15;
                }
                if (!values.timeDiffLine) {
                    values.timeDiffLine = 10;
                }

                let clusterData = JSON.parse(JSON.stringify(testData));

                const { colors } = this.state;
                let Polylines = [];
                let markers = [];

                clusterData.route.forEach((everyRoute, index) => {
                    let path = [];
                    for (let p of everyRoute.line) {
                        path.push({
                            longitude: p.GpsX,
                            latitude: p.GpsY
                        });

                        let divLength = p.clusterPointSize * 2;
                        markers.push({
                            position: {
                                longitude: p.GpsX,
                                latitude: p.GpsY
                            },
                            offset: { x: -divLength / 2, y: -divLength / 2 },
                            divLength,
                            clusterId: everyRoute.clusterId,
                            visible: true,
                        })
                    }

                    Polylines.push(
                        <Polyline
                            key={'path' + index}
                            path={path}
                            visible={true}
                            style={{
                                geodesic: true,
                                strokeColor: colors[everyRoute.clusterId % colors.length],
                                strokeOpacity: 0.7,
                                strokeWeight: 2,
                                strokeStyle: "dashed",
                                lineJoin: 'round',
                                lineCap: 'round',
                            }} />
                    );
                });

                this.setState({
                    clusterData,
                    markers,
                    Polylines,
                    showOneRouteIndex: -1,
                    loading: false,
                }, () => {
                    this.childMap.closeInfoWindow();
                    this.childMap.mapElement.setFitView();
                });
                message.success("计算完成！");
            }
        });
    };

    onlyOneRouteOnClick = (clusterId) => {
        this.setState({
            showOneRouteIndex: this.state.showOneRouteIndex === clusterId ? -1 : clusterId
        }, () => {
            const { clusterData, colors, showOneRouteIndex } = this.state;
            let Polylines = [];
            let markers = [];

            clusterData.route.forEach((everyRoute, index) => {
                if (showOneRouteIndex === -1 || everyRoute.clusterId === showOneRouteIndex) {
                    let path = [];
                    for (let p of everyRoute.line) {
                        path.push({
                            longitude: p.GpsX,
                            latitude: p.GpsY
                        });

                        let divLength = p.clusterPointSize * 2;
                        markers.push({
                            position: {
                                longitude: p.GpsX,
                                latitude: p.GpsY
                            },
                            offset: { x: -divLength / 2, y: -divLength / 2 },
                            divLength,
                            clusterId: everyRoute.clusterId,
                        })
                    }

                    Polylines.push(
                        <Polyline
                            key={'path' + index}
                            path={path}
                            visible={true}
                            style={{
                                geodesic: true,
                                strokeColor: colors[everyRoute.clusterId % colors.length],
                                strokeOpacity: 0.5,
                                strokeWeight: 1,
                                strokeStyle: "dashed",
                                lineJoin: 'round',
                                lineCap: 'round',
                            }}
                        />
                    );
                }
            });

            this.setState({
                markers,
                Polylines,
            }, () => {
                this.childMap.closeInfoWindow();
                this.childMap.mapElement.setFitView();
            });
        });
    }

    onRefMap = (ref) => {
        this.childMap = ref
    }

    onRefForm = (ref) => {
        this.childForm = ref
    }

    onRefResultPanel = (ref) => {
        this.childResultPanel = ref
    }

    //抽屉开关
    infoWindowShowChange = () => {
        this.setState({
            infoWindowShow: !this.state.infoWindowShow
        })
    }


    render() {
        const { loading, clusterData, exampleName, colors, showOneRouteIndex } = this.state;
        const { markers, Polylines, infoWindowShow } = this.state;


        return (
            <div style={{ height: '100vh' }}>
                <div
                    id='infoWindow'
                    className='infoWindow'
                    style={{
                        maxHeight: '100%',
                        overflow: 'auto',
                        width: 400,
                        position: 'absolute',
                        zIndex: 200,
                        transform: infoWindowShow ? 'translateX(0)' : 'translateX(-400px)',
                        animation: infoWindowShow ? 'openWindow 500ms ease-in-out' : 'closeWindow 500ms ease-in-out',
                    }}>
                    <Collapse
                        defaultActiveKey={['form', 'result']}
                        style={{ backgroundColor: 'rgba(255,255,255,0.7)' }}>
                        <Panel id='form' header="条件提交表单" key="form" >
                            <UploadClusterForm
                                onRef={this.onRefForm}
                                loading={loading}
                                that={this} />
                        </Panel>
                        <Panel id='result' header="数据结果" key="result">
                            <Spin spinning={loading} tip="后台正在计算结果...">
                                <ResultClusterPanel
                                    onRef={this.onRefResultPanel}
                                    clusterData={clusterData}
                                    showOneRouteIndex={showOneRouteIndex}
                                    colors={colors}
                                    that={this} />
                            </Spin>
                        </Panel>
                    </Collapse>
                </div>
                <div style={{ height: '100%', overflow: 'hidden' }}>
                    <Spin
                        spinning={loading}
                        size='large'
                        wrapperClassName={'spinWrapper'}
                        tip="后台正在计算结果..."
                        style={{ top: '50%', left: '50%', transform: 'translate(-50%,-50%)', position: 'absolute' }}>
                        <ClusterMap
                            onRef={this.onRefMap}
                            markers={markers}
                            colors={colors}
                            Polylines={Polylines} />
                    </Spin>
                </div>


                <div style={{
                    position: 'absolute',
                    fontSize: 24,
                    color: '#999999',
                    backgroundColor: 'rgba(255,255,255,0.8)',
                    padding: 4,
                    top: '50%',
                    transform: infoWindowShow ? 'translate(400px,-50%)' : 'translate(0,-50%)',
                    borderColor: '#d9d9d9',
                    borderStyle: 'solid',
                    borderWidth: 1,
                    borderLeftWidth: 0,
                    borderTopRightRadius: 10,
                    borderBottomRightRadius: 10,
                    animation: infoWindowShow ? 'openWindowIcon 500ms ease-in-out' : 'closeWindowIcon 500ms ease-in-out'
                }}>
                    <Icon
                        type={"left"}
                        style={{
                            transform: infoWindowShow ? 'rotate(0deg)' : 'rotate(180deg)',
                            animation: infoWindowShow ? 'openIcon 500ms ease-in-out' : 'closeIcon 500ms ease-in-out'
                        }}
                        onClick={() => this.infoWindowShowChange()} />
                </div>
            </div>
        )
    }
}

export default Cluster;