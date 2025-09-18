package org.example.api.roadeval;

public interface  DiseaseEvaluator {
    /**
     * 评估单一病害项
     * @param input 全局输入（某些评估需要其他字段）
     * @return DiseaseResult (name/grade/description)
     */
    DiseaseResult evaluate(RoadInput input);

}
