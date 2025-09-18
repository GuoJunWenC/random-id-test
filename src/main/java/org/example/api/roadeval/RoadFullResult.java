package org.example.api.roadeval;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
public class RoadFullResult {
    public final Map<String, DiseaseResult> itemResults = new LinkedHashMap<>();
    public double PCI;
    public double RQI;
    public double RDI;
    /**
     * 损坏形成原因
     */
    public String damageCause;
    /**
     * 结构修复建议
     */
    public String structuralRepair;
    /**
     * 表面修复建议
     */
    public String surfaceRepair;
    /**
     * 具体修复建议
     */
    public String specificRepair;
}
