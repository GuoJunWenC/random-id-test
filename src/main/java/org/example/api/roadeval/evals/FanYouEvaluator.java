package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;

/**
 * 泛油
 */
public class FanYouEvaluator implements DiseaseEvaluator {
    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.fanyou;
        String g, d;
        if (v <= 35.0625) {
            g = "优";
            d = "路面纹理清晰可见，基本没有泛油现象；";
        } else if (v <= 188.4375) {
            g = "良";
            d = "路面局部区域出现轻微油膜光泽，对行车的影响基本可以忽略，需警惕夏季高温天气有可能加重泛油现象；";
        } else if (v <= 504.1875) {
            g = "中";
            d = "路面部分区域呈现明显油亮光泽，集料纹理模糊，抗滑性能有所下降；";
        } else if (v <= 1013.625) {
            g = "次";
            d = "路面轮迹带区域出现明显的油膜，呈现浓厚黑亮光泽，气温较高时还会出现车轮印；";
        } else {
            g = "差";
            d = "表面油光严重，集料被淹没甚至出现流淌现象，抗滑性能几乎丧失；";
        }
        return new DiseaseResult("泛油", g, d);
    }
}
