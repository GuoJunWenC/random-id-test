package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;
/**
 * 车辙评估
 */
public class ChezheEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.chezhe;
        String g, d;
        if (v <= 10) {
            g = "优";
            d = "基本没有车辙；";
        } else if (v <= 20) {
            g = "良";
            d = "车辙程度很轻，轮迹带变形不明显；";
        } else if (v <= 30) {
            g = "中";
            d = "出现较明显的车辙，凹陷处易积水，可能加速结构破坏；";
        } else if (v <= 40) {
            g = "次";
            d = "车辙深度较大，严重影响行车安全性；";
        } else {
            g = "差";
            d = "车辙非常严重，沥青面层及整体结构都造成了严重损坏；";
        }
        return new DiseaseResult("车辙", g, d);
    }
}