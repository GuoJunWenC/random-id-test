package org.example.api.roadeval.evals;

import org.example.api.roadeval.DiseaseEvaluator;
import org.example.api.roadeval.DiseaseResult;
import org.example.api.roadeval.RoadInput;

/**
 * 国际平整度指数
 */
public class GuoJiPingZhengDuEvaluator implements DiseaseEvaluator {

    @Override
    public DiseaseResult evaluate(RoadInput input) {
        double v = input.guojipingzhengduzhishu;
        String rt = input.roadType == null ? "" : input.roadType;
        String g, d;
        if ("高速公路".equals(rt) || "一级公路".equals(rt)) {
            if (v <= 2.23) {
                g = "优";
                d = "平整度指数是多种损坏类型严重程度的综合体现，当前路段平整顺滑，车辆行驶平稳无颠簸，舒适性佳；";
            } else if (v <= 3.48) {
                g = "良";
                d = "平整度指数是多种损坏类型严重程度的综合体现，当前路段整体平整，存在轻微波动，行驶舒适性良好；";
            } else if (v <= 4.31) {
                g = "中";
                d = "平整度指数是多种损坏类型严重程度的综合体现，当前路段平整度一般，存在明显波动或局部不平，舒适性下降；";
            } else if (v <= 4.99) {
                g = "次";
                d = "平整度指数是多种损坏类型严重程度的综合体现，当前路段明显不平整，存在较多起伏、车辙、裂缝或修补不平，舒适性差且影响操控稳定性；";
            } else {
                g = "差";
                d = "平整度指数是多种损坏类型严重程度的综合体现，当前路段存在大范围剧烈起伏，路面整体状态很差，行车存在安全隐患；";
            }
        } else if ("二级公路".equals(rt)|| "三级公路".equals(rt)|| "四级公路".equals(rt)) {
            if (v <= 3.09) {
                g = "优";
                d = "平整度指数是多种损坏类型严重程度的综合体现，当前路段平整顺滑，车辆行驶平稳无颠簸，舒适性佳；";
            } else if (v <= 4.49) {
                g = "良";
                d = "平整度指数是多种损坏类型严重程度的综合体现，当前路段整体平整，存在轻微波动，行驶舒适性良好；";
            } else if (v <= 5.42) {
                g = "中";
                d = "平整度指数是多种损坏类型严重程度的综合体现，当前路段平整度一般，存在明显波动或局部不平，舒适性下降；";
            } else if (v <= 6.18) {
                g = "次";
                d = "平整度指数是多种损坏类型严重程度的综合体现，当前路段明显不平整，存在较多起伏、车辙、裂缝或修补不平，舒适性差且影响操控稳定性；";
            } else {
                g = "差";
                d = "平整度指数是多种损坏类型严重程度的综合体现，当前路段存在大范围剧烈起伏，路面整体状态很差，行车存在安全隐患；";
            }
        } else {
            g = "";
            d = "";
        }
        return new DiseaseResult("国际平整度指数", g, d);
    }
}
