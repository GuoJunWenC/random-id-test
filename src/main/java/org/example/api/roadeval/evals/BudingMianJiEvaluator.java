package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;

/**
 * 补丁面积
 */
public class BudingMianJiEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.budingmianji;
        String g, d;
        if (v <= 52.59375) {
            g = "优";
            d = "路面基本没有补丁；";
        } else if (v <= 282.65625) {
            g = "良";
            d = "路面局部有少量小面积修补或灌缝，对平整度和外观影响较小；";
        } else if (v <= 756.28125) {
            g = "中";
            d = "路段内存在多处补丁，表面该路段原先存在一定程度的损坏，结构强度可能会迅速下降；";
        } else if (v <= 1520.4375) {
            g = "次";
            d = "路段内有大面积补丁，显著破坏路面整体性、平整度和结构强度；";
        } else {
            g = "差";
            d = "补丁面积在整个路段内占比很高，表明该路段已累积出现过严重的损坏，路面结构已破碎；";
        }
        return new DiseaseResult("补丁面积", g, d);
    }
}
