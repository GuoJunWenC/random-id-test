package org.example.api.roadeval;

import java.util.Map;

public class RequestTest {

    public static void main(String[] args) {
        RoadInput in = new RoadInput();
        in.hengxiangliefeng = 150;
        in.zongxiangliefeng = 80;
        in.junlie = 10;
        in.kuailie = 20;
        in.chezhe = 15;
        in.budingmianji = 30;
        in.lubiaowanchen = 100;
        in.chenxian = 5;
        in.kengcao = 10;
        in.songsandiaoli = 12;
        in.fanyou = 100;
        in.bolangyongbao = 8;
        in.guojipingzhengduzhishu = 3;
        in.hengxianglixishu = 45;
        in.gouzaoshendu = 10;
        in.roadType = "高速公路";
        in.pciMethod = "结构/材料评估法";

        RoadEvaluator evaluator = new RoadEvaluator();
        RoadFullResult r = evaluator.evaluateAll(in);

        System.out.println("---- 损坏状态描述 ----");
        StringBuilder sunhuaizhuangtai = new StringBuilder();
        for (Map.Entry<String, DiseaseResult> e : r.itemResults.entrySet()) {
            sunhuaizhuangtai.append(e.getValue().description);
        }
        System.out.println("损坏状态描述:" + sunhuaizhuangtai.toString());
        System.out.println();
        System.out.println(String.format("PCI=%.2f, RQI=%.2f, RDI=%.2f", r.PCI, r.RQI, r.RDI));
        System.out.println();
        System.out.println("损坏形成原因:");
        System.out.println(r.damageCause);
        System.out.println();
        System.out.println("结构修复建议:");
        System.out.println(r.structuralRepair);
        System.out.println();
        System.out.println("表面修复建议:");
        System.out.println(r.surfaceRepair);
        System.out.println("具体修复建议:");
        System.out.println(r.specificRepair);
    }
}
