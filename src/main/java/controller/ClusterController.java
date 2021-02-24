package controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import domain.Cluster;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import service.ClusterService;

import javax.servlet.http.HttpServletRequest;
import java.io.File;


@Controller
@RequestMapping(value = "/ClusterController")
public class ClusterController {
    public static final String SUCCESS = "success";
    public static final String FAIL = "fail";

    @Autowired
    private ClusterService ClusterService;

    @RequestMapping(value = "/getClusterResult", method = RequestMethod.POST)
    @ResponseBody
    public JSONObject getClusterResult(@RequestBody Cluster cluster) {
        try {
            return ClusterService.getClusterResult(cluster);
        } catch (Exception e) {
            e.printStackTrace();
            JSONObject fail = new JSONObject();
            fail.put(FAIL, e.toString());
            return fail;
        }
    }


    @RequestMapping(value = "/uploadData", method = RequestMethod.POST)
    @ResponseBody
    public String uploadData(HttpServletRequest request) {
        /** 获取到会议Id*/
        MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
        MultipartFile upFile = multipartRequest.getFile("upfile");

        String uploadPath = this.getClass().getClassLoader().getResource("/").getPath();
        uploadPath = uploadPath.substring(0, uploadPath.indexOf("webapps")) + "webapps/clusterData";
        File folder = new File(uploadPath);
        if (!folder.exists()) {//如果文件夹不存在
            folder.mkdir();//创建文件夹
        }

        try {
            String fileName = upFile.getOriginalFilename();
            System.out.println("uploadName: " + fileName);
            File file = new File(uploadPath + "/" + fileName);
            if (file.exists()) {
                return "exist";
            } else {
                upFile.transferTo(file);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return FAIL;
        }

        return SUCCESS;
    }


    @RequestMapping(value = "/deleteData", method = RequestMethod.GET)
    @ResponseBody
    public String deleteData(String exampleName) {
        try {
            String uploadPath = this.getClass().getClassLoader().getResource("/").getPath();
            uploadPath = uploadPath.substring(0, uploadPath.indexOf("webapps")) + "webapps/clusterData/" + exampleName;
            File file = new File(uploadPath);
            return ClusterService.deleteFile(file);
        } catch (Exception e) {
            return FAIL;
        }
    }


    @RequestMapping(value = "/getExampleNameArr", method = RequestMethod.POST)
    @ResponseBody
    public JSONArray getExampleNameArr() {
        return ClusterService.getExampleNameArr();
    }


    @RequestMapping(value = "/getPathData", method = RequestMethod.POST)
    @ResponseBody
    public JSONArray getPathData() {
        return ClusterService.getPathData();
    }

    @RequestMapping(value = "/getPointData", method = RequestMethod.POST)
    @ResponseBody
    public JSONArray getPointData(@RequestBody Cluster cluster) {
        try {
            return ClusterService.getPointData(cluster);
        } catch (Exception e) {
            e.printStackTrace();
            return new JSONArray();
        }
    }

}
