package org.example.api.roadeval;

import lombok.Data;

@Data
public class RoadInput {
    public double hengxiangliefeng; // 横向裂缝长度
    public double zongxiangliefeng; // 纵向裂缝长度
    public double junlie;           // 龟裂面积
    public double kuailie;          // 块裂面积
    public double chezhe;           // 车辙深度
    public double budingmianji;     // 补丁面积
    public double lubiaowanchen;    // 路表弯沉
    public double chenxian;         // 沉陷面积
    public double kengcao;          // 坑槽面积
    public double songsandiaoli;    // 松散掉粒面积
    public double fanyou;           // 泛油面积
    public double bolangyongbao;    // 波浪拥包面积
    public double guojipingzhengduzhishu; // 国际平整度指数
    public double hengxianglixishu; // 横向力系数
    public double gouzaoshendu;     // 构造深度
    public String roadType;         // "高速公路","一级公路","二级公路","三级公路","四级公路"
    public String pciMethod;        // "规范方法","结构/材料评估法","手动"
    public double PCI_input;        // 若 pciMethod = "手动" 则使用
    public double RQI_input;        // 手动输入
    public double RDI_input;        // 手动输入
    public double mEditField_3 = 3.75; // 调研宽度，默认 3.75
}
