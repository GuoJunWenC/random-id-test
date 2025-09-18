package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;
/**
 * 沉陷
 */
public class ChenXianEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.chenxian;
        String g, d;
        if (v <= 7.0125) {
            g = "优";
            d = "基本没有沉陷；";
        } else if (v <= 37.6875) {
            g = "良";
            d = "有轻微的局部凹陷；";
        } else if (v <= 100.8375) {
            g = "中";
            d = "存在较明显的沉陷现象，影响行车舒适性和排水功能，可能加剧进一步损坏；";
        } else if (v <= 202.725) {
            g = "次";
            d = "出现范围较广的沉陷，结构稳定性严重破坏，尤其隐蔽层结构出现不可见的严重损坏；";
        } else {
            g = "差";
            d = "出现范围广或深度大的盆装凹陷，需警惕下部结构出现的塌陷，车辆通行非常危险；";
        }
        return new DiseaseResult("沉陷", g, d);
    }
}
