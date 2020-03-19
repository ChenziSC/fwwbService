package controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import domain.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import service.*;
import org.apache.http.HttpEntity;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;


import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;


@Controller
@RequestMapping(value = "/VrpController")
public class VrpController {
    public static final String SUCCESS = "success";
    public static final String FAIL = "fail";

    @Autowired
    private VrpService vrpService;

    @RequestMapping(value = "/getVrpResult", method = RequestMethod.POST)
    @ResponseBody
    public JSONObject getVrpResult(@RequestBody Vrp vrp) {
//        System.out.println(this.getClass().getClassLoader().getResource("/").getPath());
//        System.out.println(System.getProperty("user.dir"));

        try {
            return vrpService.getVrpResult(vrp);
        } catch (Exception e) {
            e.printStackTrace();
            JSONObject fail = new JSONObject();
            fail.put("fail", e.toString());
            return fail;
        }
    }

    @RequestMapping(value = "/uploadData", method = RequestMethod.POST)
    @ResponseBody
    public String uploadData(HttpServletRequest request) throws Exception {
        /** 获取到会议Id*/
        String name = request.getParameter("name");
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        List<MultipartFile> files = multipartRequest.getFiles("upfile");

//        String uploadPath = "../webapps/vrpData/" + name + "/";
        String uploadPath = this.getClass().getClassLoader().getResource("/").getPath();
        uploadPath = uploadPath.substring(0, uploadPath.indexOf("webapps")) + "webapps/vrpData/" + name;

//        File file = new File("../webapps/vrpData/" + name);
        File file = new File(uploadPath);
        if (!file.exists()) {//如果文件夹不存在
            file.mkdir();//创建文件夹
        } else {
            return "exist";
        }

        System.out.println("uploadName:" + name);

        for (MultipartFile currentFile : files) {
            try {
                String fileName = currentFile.getOriginalFilename();
                //判断是否有文件
                if (fileName != null) {
                    //输出到本地路径
                    File outFile = new File(uploadPath + "/" + fileName);
                    currentFile.transferTo(outFile);
                }
            } catch (Exception e) {
                e.printStackTrace();
                return "fail";
            }
        }
        return "success";
    }

    @RequestMapping(value = "/getExampleNameArr", method = RequestMethod.POST)
    @ResponseBody
    public JSONArray getExampleNameArr() {
        return vrpService.getExampleNameArr();
    }


    @RequestMapping(value = "/getPointData", method = RequestMethod.POST)
    @ResponseBody
    public JSONObject getPointData(@RequestBody Vrp vrp) {
        try {
            return vrpService.getPointData(vrp);
        } catch (Exception e) {
            e.printStackTrace();
            JSONObject fail = new JSONObject();
            fail.put("fail", e.toString());
            return fail;
        }
    }

    @RequestMapping(value = "/getCurrentPath", method = RequestMethod.POST)
    @ResponseBody
    public String getCurrentPath(@RequestBody Vrp vrp) {
        return this.getClass().getClassLoader().getResource("/").getPath();
    }
}
