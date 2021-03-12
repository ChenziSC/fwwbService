import { baseUrl } from "./config.js";
import Axios from "axios";


Axios.defaults.baseURL = baseUrl;

export let getVrpResultApi = (values) => {
    return (
        Axios.post("VrpController/getVrpResult", {
            baseSrc: values.baseSrc,
            constraintType: values.constraintType,
            limitTime: values.limitTime,
            limitDistance: values.limitDistance,
            balancePlan: values.balancePlan,
            twiceLoadingTime: values.twiceLoadingTime,
            spfa: values.spfa,
            carArr: values.carType,
            twiceStep: values.twiceStep,
            balanceStep: values.balanceStep
        })
    );
}

export let uploadDataApi = (formData) => {
    return (
        Axios({
            method: 'post',
            url: 'VrpController/uploadData',
            headers: { "Content-Type": "multipart/form-data" },
            processData: false,
            data: formData
        })
    );
}

export let deleteDataApi = (exampleName) => {
    return (
        Axios.get("VrpController/deleteData", {
            params: {
                exampleName: exampleName,
            }
        })
    );
}

export let getExampleNameArrApi = () => {
    return (
        Axios.post("VrpController/getExampleNameArr", {})
    );
}

export let getRouteDataApi = () => {
    return (
        Axios.post("VrpController/getRouteData", {})
    );
}

export let getPointDataApi = (exampleName) => {
    return (
        Axios.post("VrpController/getPointData", {
            baseSrc: exampleName
        })
    );
}

export let getVrpHistoryApi = (name) => {
    return (
        Axios.post("VrpController/getVrpHistory", {
            baseSrc: name
        })
    );
}

//---------------------------------------------

export let getPathDataApi = () => {
    return (
        Axios.post("ClusterController/getPathData", {})
    );
}

export let uploadPathDataApi = (formData) => {
    return (
        Axios({
            method: 'post',
            url: 'ClusterController/uploadData',
            headers: { "Content-Type": "multipart/form-data" },
            processData: false,
            data: formData
        })
    );
}

export let deletePathDataApi = (exampleName) => {
    return (
        Axios.get("ClusterController/deleteData", {
            params: {
                exampleName: exampleName,
            }
        })
    );
}

export let getPathExampleNameArrApi = () => {
    return (
        Axios.post("ClusterController/getExampleNameArr", {})
    );
}

export let getClusterResultApi = (values) => {
    return (
        Axios.post("ClusterController/getClusterResult", {
            baseSrc: values.baseSrc,
            timeDiffLine: values.timeDiffLine,
            mdlDiffVal: values.mdlDiffVal,
            eps: values.eps,
            minLinesCluster: values.minLinesCluster,
            minLinesRepresentative: values.minLinesRepresentative,
        })
    );
}

export let getPathPointDataApi = (exampleName) => {
    return (
        Axios.post("ClusterController/getPointData", {
            baseSrc: exampleName
        })
    );
}