package org.example.api.roadeval;

import org.example.api.roadeval.pci.PCICalcSpecMethod;
import org.example.api.roadeval.pci.PCICalcStructMaterial;
import org.example.api.roadeval.pci.PCICalculator;

import java.util.Arrays;
import java.util.List;

/**
 * RoadEvaluator: 上下文类，负责调用所有 evaluator、PCI/RQI/RDI、生成 summary 与决策
 */
public class RoadEvaluator {
    private final List<String> diseaseNames = Arrays.asList(
            "横向裂缝", "纵向裂缝", "龟裂", "块裂", "车辙", "补丁面积", "路表弯沉", "沉陷", "坑槽",
            "松散掉粒", "泛油", "波浪拥包", "国际平整度指数", "横向力系数", "构造深度"
    );

    public RoadFullResult evaluateAll(RoadInput in) {
        RoadFullResult res = new RoadFullResult();
        // 调用每个 evaluator（通过 factory）
        for (String name : diseaseNames) {
            DiseaseEvaluator ev = DiseaseEvaluatorFactory.get(name);
            if (ev != null) {
                DiseaseResult dr = ev.evaluate(in);
                res.itemResults.put(name, dr);
            }
        }

        // RDI（由车辙决定）；如果用户提供了 RDI_input 则使用
        if (in.RDI_input != 0) {
            res.RDI = in.RDI_input;
        } else {
            DiseaseResult chezhe = res.itemResults.get("车辙");
            if (chezhe != null) {
                double v = in.chezhe;
                if (v <= 10) {
                    res.RDI = 100 - v;
                } else if (v <= 40) {
                    res.RDI = 90 - 3 * (v - 10);
                } else {
                    res.RDI = 0;
                }
            } else {
                res.RDI = 0;
            }
        }

        // RQI （由平整度计算或用户覆盖）
        if (in.RQI_input != 0) {
            res.RQI = in.RQI_input;
        } else {
            // 平整度使用两种公式（按路段类型）
            if ("高速公路".equals(in.roadType) || "一级公路".equals(in.roadType)) {
                res.RQI = 100.0 / (1 + 0.026 * Math.exp(0.65 * in.guojipingzhengduzhishu));
            } else if ("二级公路".equals(in.roadType) || "三级公路".equals(in.roadType) || "四级公路".equals(in.roadType)) {
                res.RQI = 100.0 / (1 + 0.0185 * Math.exp(0.58 * in.guojipingzhengduzhishu));
            }
        }

        // PCI
        if ("规范方法".equals(in.pciMethod)) {
            PCICalculator pciCalc = new PCICalcSpecMethod();
            res.PCI = pciCalc.compute(in);
        } else if ("结构/材料评估法".equals(in.pciMethod)) {
            PCICalculator pciCalc = new PCICalcStructMaterial();
            res.PCI = pciCalc.compute(in);
        } else {
            // 手动或未选择
            res.PCI = in.PCI_input;
        }
        // 决策树
        DecisionTreeEvaluator dte = new DecisionTreeEvaluator();
        dte.decide( in,res.itemResults, res);
        return res;
    }
}