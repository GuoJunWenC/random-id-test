package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;

/**
 * 横向力系数
 */
public class HengXiangLiXiShuEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.hengxianglixishu;
        String g, d;
        if (v >= 48.17) {
            g = "优";
            d = "横向力系数高，湿滑条件下仍能保证车辆的制动和转向稳定。";
        } else if (v >= 39.66) {
            g = "良";
            d = "横向力系数满足行车要求。";
        } else if (v >= 33.41) {
            g = "中";
            d = "横向力系数基本处在可接受下限。";
        } else if (v >= 27.46) {
            g = "次";
            d = "横向力系数较低，湿滑路面制动距离明显延长，转向易发生侧滑。";
        } else {
            g = "差";
            d = "横向力系数很低，车辆易发生水漂、侧滑或失控，需加强关注采取措施。";
        }
        return new DiseaseResult("横向力系数", g, d);
    }
}
