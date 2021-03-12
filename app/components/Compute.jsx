import React, { Component } from "react";
import { Icon, message, Collapse, Spin, } from "antd";
import UploadForm from "./UploadForm.jsx";
import ResultPanel from "./ResultPanel.jsx";
import CustomMap from "./CustomMap.jsx";
import { getVrpResultApi, getPointDataApi } from "../js/api.js";
import { Polyline } from 'react-amap';
// import testData2 from '../js/testData2.js'

const { Panel } = Collapse;


class Compute extends Component {
    constructor(props) {
        super(props);

        this.state = {
            loading: false,
            vrpData: {},
            exampleName: '',
            showOneRouteIndex: -1,

            //map相关
            markers: [],
            colors: ['#c23531', '#2f4554', '#61a0a8', '#d48265', '#ff927b', '#734a12',
                '#00c70f', '#ca8622', '#bda29a', '#6e7074', '#8a2be2', '#ff74dc'],
            Polylines: [],
            PolylinesTwice: [],
            polylinesVisible: [],

            //信息窗口
            infoWindowShow: true,
        };
    }

    handleSubmit = e => {
        this.childForm.props.form.getFieldValue('carType[0]');//需要这行

        e.preventDefault();
        this.childForm.props.form.validateFields((err, values) => {
            if (!err) {
                this.setState({
                    loading: true,
                });
                console.log(values)
                for (let i = 0; i < values.carType.length; i++) {
                    values.carType[i].limitWeight = parseFloat(values.carType[i].limitWeight);
                    values.carType[i].cost = parseFloat(values.carType[i].cost);
                    values.carType[i].carNum = parseInt(values.carType[i].carNum);
                }
                values.twiceStep = values.extraSteps.indexOf('twiceStep') >= 0 ? true : false;
                values.balanceStep = values.extraSteps.indexOf('balanceStep') >= 0 ? true : false;
                if (values.constraintType === 'distance') {
                    values.limitTime = values.limitDistance / 3600;
                } else if (values.constraintType === 'time') {
                    values.limitDistance = 10000000;
                }

                getVrpResultApi(values)
                    .then(res => {
                        if (!res.data.fail) {
                            let vrpData = JSON.parse(JSON.stringify(res.data));
                            vrpData.customerMarkersIndex = {};
                            // let markers = [];
                            let objLen = 0;
                            for (let customer in vrpData.pointData) {
                                // markers.push({
                                //     position: {
                                //         longitude: vrpData.pointData[customer].GpsX,
                                //         latitude: vrpData.pointData[customer].GpsY
                                //     },
                                //     offset: customer == vrpData.center ? { x: -15, y: -15 } : { x: -6, y: -6 },
                                //     zIndex: customer == vrpData.center ? 1000 : 100,

                                //     // 这个属性就可以用来确定点击的是哪个坐标点
                                //     customer: customer,
                                //     visible: true,
                                // });
                                vrpData.customerMarkersIndex[customer] = objLen;
                                objLen++;
                            }
                            // console.log(vrpData)

                            let { colors } = this.state;
                            let polylinesVisible = [];
                            for (let i = 0; i < vrpData.route.length; i++) {
                                polylinesVisible.push(true);
                            }
                            let Polylines = [];
                            let PolylinesTwice = [];
                            vrpData.route.forEach((d, index) => {
                                let firstPath = [];
                                for (let customer of d.arrayOnce) {
                                    firstPath.push({
                                        longitude: vrpData.pointData[customer].GpsX,
                                        latitude: vrpData.pointData[customer].GpsY,
                                    })
                                }
                                Polylines.push(
                                    <Polyline
                                        key={'first' + index}
                                        path={firstPath}
                                        visible={true}
                                        extData={{ routeIndex: index }}
                                        style={{
                                            geodesic: true,
                                            strokeColor: colors[index % colors.length],
                                            strokeOpacity: 0.8,
                                            strokeWeight: 2,
                                            strokeStyle: "solid",
                                            lineJoin: 'round',
                                            lineCap: 'round',
                                        }}
                                        index={index}
                                        events={this.childMap.lineEvents}
                                    />
                                );

                                if (d.arrayTwice) {
                                    let secondPath = [];
                                    for (let customer of d.arrayTwice) {
                                        secondPath.push({
                                            longitude: vrpData.pointData[customer].GpsX,
                                            latitude: vrpData.pointData[customer].GpsY,
                                        })
                                    }
                                    PolylinesTwice.push(
                                        <Polyline
                                            key={'second' + index}
                                            path={secondPath}
                                            visible={true}
                                            extData={{ routeIndex: index }}
                                            style={{
                                                geodesic: true,
                                                strokeColor: colors[index % colors.length],
                                                strokeOpacity: 0.8,
                                                strokeWeight: 2,
                                                strokeStyle: "dashed",
                                                lineJoin: 'round',
                                                lineCap: 'round',
                                            }}
                                            index={index}
                                            events={this.childMap.lineEvents}
                                        />
                                    );
                                } else {
                                    PolylinesTwice.push(null);
                                }
                            })
                            this.setState({
                                vrpData,
                                collapseActiveKey: ['result'],
                                // markers: markers,
                                Polylines: Polylines,
                                PolylinesTwice: PolylinesTwice,
                                polylinesVisible: polylinesVisible,
                                routeActiveKey: ['route0'],
                                loading: false,
                            }, () => {
                                // console.log(this.mapElement)
                                this.childMap.mapElement.setFitView();
                            });
                            // this.props.form.resetFields();
                            message.success("计算完成！");
                        } else {
                            message.error('发生错误：' + res.data.fail);
                            this.setState({ loading: false, })
                        }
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

    // handleSubmit = e => {
    //     e.preventDefault();
    //     let vrpData = JSON.parse(JSON.stringify(testData2));
    //     vrpData.customerMarkersIndex = {};
    //     let markers = [];
    //     let objLen = 0;
    //     for (let customer in vrpData.pointData) {
    //         markers.push({
    //             position: {
    //                 longitude: vrpData.pointData[customer].GpsX,
    //                 latitude: vrpData.pointData[customer].GpsY
    //             },
    //             offset: customer == vrpData.center ? { x: -15, y: -15 } : { x: -6, y: -6 },
    //             zIndex: customer == vrpData.center ? 1000 : 100,

    //             // 这个属性就可以用来确定点击的是哪个坐标点
    //             customer: customer,
    //             visible: true,
    //         });
    //         vrpData.customerMarkersIndex[customer] = objLen;
    //         objLen++;
    //     }
    //     // console.log(vrpData)

    //     let { colors } = this.state;
    //     let polylinesVisible = [];
    //     for (let i = 0; i < vrpData.route.length; i++) {
    //         polylinesVisible.push(true);
    //     }
    //     let Polylines = [];
    //     let PolylinesTwice = [];
    //     vrpData.route.forEach((d, index) => {
    //         let firstPath = [];
    //         for (let customer of d.arrayOnce) {
    //             firstPath.push({
    //                 longitude: vrpData.pointData[customer].GpsX,
    //                 latitude: vrpData.pointData[customer].GpsY,
    //             })
    //         }
    //         Polylines.push(
    //             <Polyline
    //                 key={'first' + index}
    //                 path={firstPath}
    //                 visible={true}
    //                 extData={{ routeIndex: index }}
    //                 style={{
    //                     geodesic: true,
    //                     strokeColor: colors[index % colors.length],
    //                     strokeOpacity: 0.8,
    //                     strokeWeight: 2,
    //                     strokeStyle: "solid",
    //                     lineJoin: 'round',
    //                     lineCap: 'round',
    //                 }}
    //                 index={index}
    //                 events={this.childMap.lineEvents}
    //             />
    //         );

    //         if (d.arrayTwice) {
    //             let secondPath = [];
    //             for (let customer of d.arrayTwice) {
    //                 secondPath.push({
    //                     longitude: vrpData.pointData[customer].GpsX,
    //                     latitude: vrpData.pointData[customer].GpsY,
    //                 })
    //             }
    //             PolylinesTwice.push(
    //                 <Polyline
    //                     key={'second' + index}
    //                     path={secondPath}
    //                     visible={true}
    //                     extData={{ routeIndex: index }}
    //                     style={{
    //                         geodesic: true,
    //                         strokeColor: colors[index % colors.length],
    //                         strokeOpacity: 0.8,
    //                         strokeWeight: 2,
    //                         strokeStyle: "dashed",
    //                         lineJoin: 'round',
    //                         lineCap: 'round',
    //                     }}
    //                     index={index}
    //                     events={this.childMap.lineEvents}
    //                 />
    //             );
    //         } else {
    //             PolylinesTwice.push(null);
    //         }
    //     })
    //     this.childMap.mapElement.clearMap()
    //     this.setState({
    //         vrpData,
    //         collapseActiveKey: ['result'],
    //         markers: markers,
    //         Polylines: Polylines,
    //         PolylinesTwice: PolylinesTwice,
    //         polylinesVisible: polylinesVisible,
    //         routeActiveKey: ['route0'],
    //         loading: false,
    //     }, () => {
    //         // console.log(this.mapElement)
    //         this.childMap.mapElement.setFitView();
    //     });
    //     // this.props.form.resetFields();
    //     message.success("计算完成！");
    // };

    onRefMap = (ref) => {
        this.childMap = ref
    }

    onRefForm = (ref) => {
        this.childForm = ref
    }

    onRefResultPanel = (ref) => {
        this.childResultPanel = ref
    }

    onlyPrintPoint = (exampleName) => {
        getPointDataApi(exampleName)
            .then(res => {
                if (!res.data.fail) {
                    this.childMap.closeInfoWindow();
                    let markers = [];
                    for (let customer in res.data.pointData) {
                        markers.push({
                            position: {
                                longitude: res.data.pointData[customer].GpsX,
                                latitude: res.data.pointData[customer].GpsY
                            },
                            offset: customer == res.data.center ? { x: -15, y: -15 } : { x: -5, y: -5 },
                            zIndex: customer == res.data.center ? 1000 : 100,

                            // 这个属性就可以用来确定点击的是哪个坐标点
                            customer: customer,
                            visible: true,
                        })
                    }
                    this.setState({
                        vrpData: JSON.parse(JSON.stringify(res.data)),
                        markers: markers,
                        Polylines: [],
                        PolylinesTwice: [],
                        polylinesVisible: [],
                        exampleName: exampleName,
                    }, () => {
                        this.childMap.mapElement.setFitView();
                    })
                } else {
                    message.error('发生错误：' + res.data.fail);
                }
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

    singleRouteOnClick = (e, index) => {
        e.stopPropagation();
        let { polylinesVisible, markers, Polylines, PolylinesTwice, vrpData } = this.state;
        let checked = e.target.checked;

        polylinesVisible[index] = checked;
        Polylines[index].props.visible = checked;
        if (vrpData.route[index].arrayTwice) {
            PolylinesTwice[index].props.visible = checked;
        }


        for (let i = 1; i < vrpData.route[index].arrayOnce.length - 1; i++) {
            let customer = vrpData.route[index].arrayOnce[i];
            let currentIndex = vrpData.customerMarkersIndex[customer];
            markers[currentIndex].visible = checked;
        }

        if (vrpData.route[index].arrayTwice) {
            for (let i = 1; i < vrpData.route[index].arrayTwice.length - 1; i++) {
                let customer = vrpData.route[index].arrayTwice[i];
                let currentIndex = vrpData.customerMarkersIndex[customer];
                markers[currentIndex].visible = checked;
            }
        }

        this.setState({
            polylinesVisible,
            markers,
            Polylines,
            PolylinesTwice,
            showOneRouteIndex: -1
        });
    }

    onlyOneRouteOnClick = (e, index) => {
        e.stopPropagation();
        let { polylinesVisible, markers, Polylines, PolylinesTwice, vrpData } = this.state;
        let checked = e.target.checked;
        let showOneRouteIndex;

        if (checked) {
            for (let i = 0; i < polylinesVisible.length; i++) {
                polylinesVisible[i] = false;
            }
            polylinesVisible[index] = true;
            showOneRouteIndex = index;
        } else {
            for (let i = 0; i < polylinesVisible.length; i++) {
                polylinesVisible[i] = true;
            }
            showOneRouteIndex = -1;
        }

        for (let i = 0; i < polylinesVisible.length; i++) {
            Polylines[i].props.visible = polylinesVisible[i];
            if (vrpData.route[i].arrayTwice) {
                PolylinesTwice[i].props.visible = polylinesVisible[i];
            }

            for (let j = 1; j < vrpData.route[i].arrayOnce.length - 1; j++) {
                let customer = vrpData.route[i].arrayOnce[j];
                let currentIndex = vrpData.customerMarkersIndex[customer];
                markers[currentIndex].visible = polylinesVisible[i];
            }

            if (vrpData.route[i].arrayTwice) {
                for (let j = 1; j < vrpData.route[i].arrayTwice.length - 1; j++) {
                    let customer = vrpData.route[i].arrayTwice[j];
                    let currentIndex = vrpData.customerMarkersIndex[customer];
                    markers[currentIndex].visible = polylinesVisible[i];
                }
            }
        }

        this.setState({
            showOneRouteIndex,
            polylinesVisible,
            markers,
            Polylines,
            PolylinesTwice,
        })
    }

    linkRoute = (routeIndex) => {
        this.childResultPanel.linkRoute(routeIndex);
    }

    openInfoWindow = (customer) => {
        this.childMap.openInfoWindow(customer);
    }

    infoWindowShowChange = () => {
        this.setState({
            infoWindowShow: !this.state.infoWindowShow
        })
    }

    directlyShowResult = (vrpData) => {
        new Promise((resolve, reject) => {
            this.setState({
                loading: true,
            });
            setTimeout(resolve, 1000);
        }).then(() => {
            vrpData.customerMarkersIndex = {};
            let markers = [];
            let objLen = 0;
            for (let customer in vrpData.pointData) {
                markers.push({
                    position: {
                        longitude: vrpData.pointData[customer].GpsX,
                        latitude: vrpData.pointData[customer].GpsY
                    },
                    offset: customer == vrpData.center ? { x: -15, y: -15 } : { x: -5, y: -5 },
                    zIndex: customer == vrpData.center ? 1000 : 100,

                    // 这个属性就可以用来确定点击的是哪个坐标点
                    customer: customer,
                    visible: true,
                })
                vrpData.customerMarkersIndex[customer] = objLen;
                objLen++;
            }

            let { colors } = this.state;
            let polylinesVisible = [];
            for (let i = 0; i < vrpData.route.length; i++) {
                polylinesVisible.push(true);
            }
            let Polylines = [];
            let PolylinesTwice = [];
            vrpData.route.forEach((d, index) => {
                let firstPath = [];
                for (let customer of d.arrayOnce) {
                    firstPath.push({
                        longitude: vrpData.pointData[customer].GpsX,
                        latitude: vrpData.pointData[customer].GpsY,
                    })
                }
                Polylines.push(
                    <Polyline
                        key={'first' + index}
                        path={firstPath}
                        visible={true}
                        extData={{ routeIndex: index }}
                        style={{
                            geodesic: true,
                            strokeColor: colors[index % colors.length],
                            strokeOpacity: 0.8,
                            strokeWeight: 2,
                            strokeStyle: "solid",
                            lineJoin: 'round',
                            lineCap: 'round',
                        }}
                        index={index}
                        events={this.childMap.lineEvents}
                    />
                );

                if (d.arrayTwice) {
                    let secondPath = [];
                    for (let customer of d.arrayTwice) {
                        secondPath.push({
                            longitude: vrpData.pointData[customer].GpsX,
                            latitude: vrpData.pointData[customer].GpsY,
                        })
                    }
                    PolylinesTwice.push(
                        <Polyline
                            key={'second' + index}
                            path={secondPath}
                            visible={true}
                            extData={{ routeIndex: index }}
                            style={{
                                geodesic: true,
                                strokeColor: colors[index % colors.length],
                                strokeOpacity: 0.8,
                                strokeWeight: 2,
                                strokeStyle: "dashed",
                                lineJoin: 'round',
                                lineCap: 'round',
                            }}
                            index={index}
                            events={this.childMap.lineEvents}
                        />
                    );
                } else {
                    PolylinesTwice.push(null);
                }
            })
            this.setState({
                vrpData,
                collapseActiveKey: ['result'],
                markers: markers,
                Polylines: Polylines,
                PolylinesTwice: PolylinesTwice,
                polylinesVisible: polylinesVisible,
                routeActiveKey: ['route0'],
                loading: false,
            }, () => {
                this.childMap.mapElement.setFitView();
            });
        });
    }

    render() {
        const { loading, vrpData, exampleName, colors, showOneRouteIndex, } = this.state;
        const { markers, Polylines, PolylinesTwice, polylinesVisible, infoWindowShow } = this.state;

        return (
            <div style={{ height: '100vh' }}>
                <div
                    id='infoWindow'
                    className='infoWindow'
                    style={{
                        maxHeight: '100%',
                        overflow: 'auto',
                        width: 420,
                        position: 'absolute',
                        zIndex: 200,
                        transform: infoWindowShow ? 'translateX(0)' : 'translateX(-400px)',
                        animation: infoWindowShow ? 'openWindow 500ms ease-in-out' : 'closeWindow 500ms ease-in-out',
                    }}>
                    <Collapse
                        defaultActiveKey={['form', 'result']}
                        style={{ backgroundColor: 'rgba(255,255,255,0.7)' }}>
                        <Panel id='form' header="条件提交表单" key="form" >
                            <UploadForm
                                onRef={this.onRefForm}
                                loading={loading}
                                that={this} />
                        </Panel>
                        <Panel id='result' header="数据结果" key="result">
                            <Spin spinning={loading} tip="后台正在计算结果...">
                                <ResultPanel
                                    onRef={this.onRefResultPanel}
                                    vrpData={vrpData}
                                    showOneRouteIndex={showOneRouteIndex}
                                    polylinesVisible={polylinesVisible}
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
                        <CustomMap
                            onRef={this.onRefMap}
                            exampleName={exampleName}
                            markers={markers}
                            colors={colors}
                            Polylines={Polylines}
                            PolylinesTwice={PolylinesTwice}
                            vrpData={vrpData}
                            infoWindowShow={infoWindowShow}
                            that={this} />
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
        );
    }
}

export default Compute;