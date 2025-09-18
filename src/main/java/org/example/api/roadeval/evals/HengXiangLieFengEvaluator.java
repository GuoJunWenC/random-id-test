package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;

/**
 * 横向裂缝
 */
public class HengXiangLieFengEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.hengxiangliefeng;
        String g, d;
        if (v <= 17.53125) {
            g = "优";
            d = "横向裂缝几乎没有；";
        } else if (v <= 94.21875) {
            g = "良";
            d = "横向裂缝程度较轻，宽度较小；";
        } else if (v <= 252.09375) {
            g = "中";
            d = "已出现一定程度的横向裂缝，裂缝宽度明显，长度逐渐扩展；";
        } else if (v <= 506.8125) {
            g = "次";
            d = "横向裂缝已经比较严重，裂缝宽大，长度基本贯穿整幅路面；";
        } else {
            g = "差";
            d = "横向裂缝非常严重，裂缝宽、深且贯穿沥青面层；";
        }
        return new DiseaseResult("横向裂缝", g, d);
    }
}