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
            carArr: values.carArr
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

export let getExampleNameArrApi = () => {
    return (
        Axios.post("VrpController/getExampleNameArr", {})
    );
}