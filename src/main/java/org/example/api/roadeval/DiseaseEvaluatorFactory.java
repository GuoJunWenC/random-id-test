package org.example.api.roadeval;

import org.example.api.roadeval.evals.*;

import java.util.HashMap;
import java.util.Map;

public class DiseaseEvaluatorFactory {
    private static final Map<String, DiseaseEvaluator> registry = new HashMap<>();

    static {
        registry.put("横向裂缝", new HengXiangLieFengEvaluator());
        registry.put("纵向裂缝", new ZongXiangLieFengEvaluator());
        registry.put("龟裂", new JunLieEvaluator());
        registry.put("块裂", new KuaiLieEvaluator());
        registry.put("车辙", new ChezheEvaluator());
        registry.put("补丁面积", new BudingMianJiEvaluator());
        registry.put("路表弯沉", new LubiaoWanChenEvaluator());
        registry.put("沉陷", new ChenXianEvaluator());
        registry.put("坑槽", new KengCaoEvaluator());
        registry.put("松散掉粒", new SongSanDiaoLiEvaluator());
        registry.put("泛油", new FanYouEvaluator());
        registry.put("波浪拥包", new BoLangYongBaoEvaluator());
        registry.put("国际平整度指数", new GuoJiPingZhengDuEvaluator());
        registry.put("横向力系数", new HengXiangLiXiShuEvaluator());
        registry.put("构造深度", new GouZaoShenDuEvaluator());
    }

    public static DiseaseEvaluator get(String name) {
        return registry.get(name);
    }
}
