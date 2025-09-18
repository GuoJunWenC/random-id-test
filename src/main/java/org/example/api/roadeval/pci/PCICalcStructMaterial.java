package org.example.api.roadeval.pci;

import org.example.api.roadeval.RoadInput;

/**
 * 结构/材料评估法 PCI计算
 */
public class PCICalcStructMaterial implements PCICalculator {

    @Override
    public double compute(RoadInput in) {
        return 0.05 * (1000 - in.hengxiangliefeng - in.zongxiangliefeng - in.junlie - in.kuailie - (in.chezhe * 10) - in.chenxian - in.budingmianji - in.kengcao)
                + (0.05 * (1000 - in.songsandiaoli - in.bolangyongbao - in.fanyou));
    }
}