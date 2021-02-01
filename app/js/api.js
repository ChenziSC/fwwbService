import { baseUrl } from "./config.js";
import Axios from "axios";


Axios.defaults.baseURL = baseUrl;

export let getVrpResultApi = (values) => {
    return (
        Axios.post("VrpController/getVrpResult", {
            baseSrc: values.baseSrc,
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