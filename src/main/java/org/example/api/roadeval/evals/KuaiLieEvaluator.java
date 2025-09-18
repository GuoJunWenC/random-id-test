package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;
/**
 * 块裂评价
 */
public class KuaiLieEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.kuailie;
        String g, d;
        if (v <= 7.0125) {
            g = "优";
            d = "块裂面积很小，可基本忽略；";
        } else if (v <= 37.6875) {
            g = "良";
            d = "出现轻微的块裂，裂口处尚无剥落；";
        } else if (v <= 100.8375) {
            g = "中";
            d = "中度的块裂，裂口处有轻微剥落，无泛浆现象；";
        } else if (v <= 202.725) {
            g = "次";
            d = "块裂程度比较严重，路面服务水平严重降低；";
        } else {
            g = "差";
            d = "块裂非常严重，区域中裂缝相互贯通，裂口处有中度或重度的剥落现象，剥落的碎块被过往车辆带离；";
        }
        return new DiseaseResult("块裂", g, d);
    }
}
