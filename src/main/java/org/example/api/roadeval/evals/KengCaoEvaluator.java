package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;

/**
 * 坑槽
 */
public class KengCaoEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.kengcao;
        String g, d;
        if (v <= 7.0125) {
            g = "优";
            d = "路表完整，基本没有坑槽；";
        } else if (v <= 37.6875) {
            g = "良";
            d = "路表散落分布有一些微小浅坑，可能引起轻微颠簸和噪音；";
        } else if (v <= 100.8375) {
            g = "中";
            d = "路面出现明显的、数量较多或密集分布的小型坑槽，损坏边缘伴随松散剥落，影响行车舒适和安全；";
        } else if (v <= 202.725) {
            g = "次";
            d = "路面出现较多的中型坑槽或少量大型深坑，路表形貌已被严重破坏；";
        } else {
            g = "差";
            d = "路面出现大型深坑或连续坑槽带，路表形貌、结构都遭到严重破坏，严重威胁行车安全；";
        }
        return new DiseaseResult("坑槽", g, d);
    }
}