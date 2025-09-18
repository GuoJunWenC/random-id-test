package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;
/**
 * 波浪拥包评估
 */
public class BoLangYongBaoEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.bolangyongbao;
        String g, d;
        if (v <= 7.0125) {
            g = "优";
            d = "路面基本没有波浪拥包现象；";
        } else if (v <= 37.6875) {
            g = "良";
            d = "路面在轮迹带位置出现零星个别的轻微、局部的微波状起伏，高度差较小。";
        } else if (v <= 100.8375) {
            g = "中";
            d = "在车速变化明显且频繁的区域出现可见连续的波浪起伏，车辆通过时有明显颠簸感。";
        } else if (v <= 202.725) {
            g = "次";
            d = "路面有大范围显著的波浪起伏或大型拥包，伴随开裂或松散，严重影响行车舒适。";
        } else {
            g = "差";
            d = "路面有剧烈、大范围的波浪拥包或密集鼓包群，路面已经剧烈变形。";
        }
        return new DiseaseResult("波浪拥包", g, d);
    }
}
