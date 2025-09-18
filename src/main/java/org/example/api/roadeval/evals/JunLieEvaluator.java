package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;

/**
 * 龟裂
 */
public class JunLieEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.junlie;
        String g, d;
        if (v <= 7.0125) {
            g = "优";
            d = "基本没有龟裂；";
        } else if (v <= 37.6875) {
            g = "良";
            d = "有轻微的龟裂，损坏区域中没有或只有少量贯通裂缝；";
        } else if (v <= 100.8375) {
            g = "中";
            d = "出现一定面积的龟裂，区域中布满贯通的裂缝；";
        } else if (v <= 202.725) {
            g = "次";
            d = "龟裂比较严重，结构强度严重下降；";
        } else {
            g = "差";
            d = "龟裂非常严重，路面强度基本完全丧失；";
        }
        return new DiseaseResult("龟裂", g, d);
    }
}