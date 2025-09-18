package org.example.api.roadeval.pci;

import org.example.api.roadeval.RoadInput;

/**
 * PCI 计算策略接口
 */
public interface PCICalculator {
    double compute(RoadInput input);
}