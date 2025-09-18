package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;

/**
 * 松散掉粒
 */
public class SongSanDiaoLiEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.songsandiaoli;
        String g, d;
        if (v <= 7.0125) {
            g = "优";
            d = "路表形貌良好，基本没有松散掉粒的现象；";
        } else if (v <= 37.6875) {
            g = "良";
            d = "集料或结合料开始被磨耗，但发展不明显；";
        } else if (v <= 100.8375) {
            g = "中";
            d = "路表纹理粗糙，出现多处明显细集料散失，甚至有一些粗集料也流失了；";
        } else if (v <= 202.725) {
            g = "次";
            d = "路表出现大范围松散掉粒，细集料和粗集料均有不同程度明显散失，形成小片麻面或轻微露白；";
        } else {
            g = "差";
            d = "路表及其坑洼不平，粗集料流失严重，部分已演变成坑槽并继续扩大；";
        }
        return new DiseaseResult("松散掉粒", g, d);
    }
}