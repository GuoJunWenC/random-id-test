package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;

/**
 * 纵向裂缝
 */
public class ZongXiangLieFengEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.zongxiangliefeng;
        String g, d;
        if (v <= 17.53125) {
            g = "优";
            d = "轻微的纵向裂缝，宽度极小；";
        } else if (v <= 94.21875) {
            g = "良";
            d = "出现清晰但宽度较小的纵向裂缝，长度较短；";
        } else if (v <= 252.09375) {
            g = "中";
            d = "出现较明显的纵向裂缝，连续延伸；";
        } else if (v <= 506.8125) {
            g = "次";
            d = "纵向裂缝严重，裂缝宽度大；";
        } else {
            g = "差";
            d = "纵向裂缝非常严重，临近区域有严重的随机裂缝；";
        }
        return new DiseaseResult("纵向裂缝", g, d);
    }
}