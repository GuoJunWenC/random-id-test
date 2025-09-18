package org.example.api.roadeval.pci;

import org.example.api.roadeval.RoadInput;

/**
 * 规范方法 PCI计算
 */
public class PCICalcSpecMethod implements PCICalculator {
    @Override
    public double compute(RoadInput in) {
        double numerator = 100.0 * (in.hengxiangliefeng * 0.2 * 2
                + in.zongxiangliefeng * 0.2 * 2
                + in.junlie
                + in.kuailie
                + in.chenxian
                + in.budingmianji * 0.1
                + in.kengcao
                + in.songsandiaoli
                + in.bolangyongbao
                + in.fanyou * 0.2);
        double ratio = numerator / (1000.0 * in.mEditField_3);
        return 100.0 - 15.0 * Math.pow(ratio, 0.412);
    }
}