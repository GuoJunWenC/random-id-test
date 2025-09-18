package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;

/**
 * 构造深度
 */
public class GouZaoShenDuEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.gouzaoshendu;
        String g, d;
        if (v >= 0.5) {
            g = "优";
            d = "构造深度大，路面纹理丰富且均匀，抗滑性能优异。";
        } else if (v >= 0.4) {
            g = "良";
            d = "构造深度良好，路面纹理清晰，能提供足够的抗滑性能。";
        } else if (v >= 0.3) {
            g = "中";
            d = "构造深度有所下降，纹理部分被磨平或不均匀。";
        } else if (v >= 0.2) {
            g = "次";
            d = "构造深度不足，表面纹理明显磨平，抗滑性能显著下降，尤其降雨天气显著增加行车风险。";
        } else {
            g = "差";
            d = "构造深度严重不足，集料棱角被磨光，宏观纹理严重丧失，雨天容易发生侧滑事故。";
        }
        return new DiseaseResult("构造深度", g, d);
    }
}
