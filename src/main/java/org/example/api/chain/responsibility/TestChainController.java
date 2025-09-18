package org.example.api.chain.responsibility;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.connector.Request;
import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;


@RestController
@RequestMapping(value = "/chain")
public class TestChainController {
    @Autowired
    private ChainPatternDemo chainPatternDemo;
    @RequestMapping(value = "/test")
    public void testChain() {
        System.out.println(chainPatternDemo.getAbstractHandler());
        chainPatternDemo.exec(new Request(new Connector()), new Response());
        // 计算项目截止日期（排除周末）
        LocalDate start = LocalDate.of(2023, 8, 1);
      /* LocalDate deadline = start.plusDays(10)
                .with(temporal -> {
                    int dayOfWeek = temporal.get(ChronoField.DAY_OF_WEEK);
                    if (dayOfWeek == 6) return temporal.plus(2, ChronoUnit.DAYS); // 周六+2天
                    if (dayOfWeek == 7) return temporal.plus(1, ChronoUnit.DAYS); // 周日+1天
                    return temporal;
                });*/
    }
    public static void main(String[] args) {
        String jsonStr = "{\"traceId\":\"c9b71128b2d22ad3\",\"code\":200,\"serialNumber\":\"14535105188858047187\",\"data\":{\"msg\":\"ok\",\"code\":1,\"data\":\"{\\\"data\\\":[{\\\"fileName\\\":\\\"temp6464239650738077163.tmp\\\",\\\"fileKey\\\":\\\"/webDiskService/5129a374-cfee-4c21-9fde-b11ba7f71eca.tmp\\\"}],\\\"msg\\\":\\\"上传成功\\\",\\\"code\\\":200,\\\"traceId\\\":null}\",\"status\":200},\"signature\":\"9073446c5742004dd4d49884d5eb7afd\",\"sm4flag\":\"0\"}";

        // 分步解析嵌套JSON
        JSONObject rootObj = JSON.parseObject(jsonStr);
        JSONObject dataObj = rootObj.getJSONObject("data");

        // 处理data字段中的嵌套JSON字符串
        String innerDataStr = dataObj.getString("data");
        JSONObject innerDataObj = JSON.parseObject(innerDataStr);
        String firstFileKey = innerDataObj.getJSONArray("data")
                .getJSONObject(0)
                .getString("fileKey");
        System.out.println("提取到的fileKey: " + firstFileKey);
        // 提取文件信息数组
        JSONArray fileArray = innerDataObj.getJSONArray("data");

        if (fileArray != null && !fileArray.isEmpty()) {
            for (int i = 0; i < fileArray.size(); i++) {
                JSONObject fileObj = fileArray.getJSONObject(i);
                String fileKey = fileObj.getString("fileKey");
                System.out.println("提取到的fileKey: " + fileKey);
            }
        }
    }
}
