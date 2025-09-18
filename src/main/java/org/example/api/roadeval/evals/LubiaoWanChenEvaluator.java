package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;

/**
 * 路表弯沉
 */
public class LubiaoWanChenEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.lubiaowanchen;
        String g, d;
        String rt = input.roadType == null ? "" : input.roadType;
        switch (rt) {
            case "高速公路":
            case "一级公路":
                if (v <= 30) {
                    g = "优";
                    d = "路表弯沉很小，在设计允许范围内，结构整体性强；";
                } else if (v <= 35) {
                    g = "良";
                    d = "弯沉值较小，结构整体性良好；";
                } else if (v <= 40) {
                    g = "中";
                    d = "弯沉值较通车时明显增加，结构整体刚度下降，存在一定损伤，需加强关注或及时进行局部调查；";
                } else if (v <= 45) {
                    g = "次";
                    d = "弯沉值偏大，路面结构或路基存在严重损伤，承载能力大幅下降；";
                } else {
                    g = "差";
                    d = "弯沉值极大，结构强度完全丧失，存在安全风险，需立即采取措施；";
                }
                break;
            case "二级公路":
                if (v <= 50) {
                    g = "优";
                    d = "路表弯沉很小，在设计允许范围内，结构整体性强；";
                } else if (v <= 60) {
                    g = "良";
                    d = "弯沉值较小，结构整体性良好；";
                } else if (v <= 70) {
                    g = "中";
                    d = "弯沉值较通车时明显增加，结构整体刚度下降，存在一定损伤，需加强关注或及时进行局部调查；";
                } else if (v <= 80) {
                    g = "次";
                    d = "弯沉值偏大，路面结构或路基存在严重损伤，承载能力大幅下降；";
                } else {
                    g = "差";
                    d = "弯沉值极大，结构强度完全丧失，存在安全风险，需立即采取措施；";
                }
                break;
            case "三级公路":
            case "四级公路":
                if (v <= 100) {
                    g = "优";
                    d = "路表弯沉很小，在设计允许范围内，结构整体性强；";
                } else if (v <= 150) {
                    g = "良";
                    d = "弯沉值较小，结构整体性良好；";
                } else if (v <= 200) {
                    g = "中";
                    d = "弯沉值较通车时明显增加，结构整体刚度下降，存在一定损伤，需加强关注或及时进行局部调查；";
                } else {
                    g = "差";
                    d = "弯沉值极大，结构强度严重损伤或完全丧失，存在安全风险，需立即采取措施；";
                }
                break;
            default:
                g = "";
                d = "";
                break;
        }
        return new DiseaseResult("路表弯沉", g, d);
    }
}
