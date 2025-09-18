package org.example.api.roadeval;

import java.util.Map;

/**
 * DecisionTreeEvaluator
 * 将 MATLAB Button_4 的复杂嵌套逻辑实现为 Java 方法。
 * 返回 reason 与 solution（包含 xiufu_grade）。
 */
public class DecisionTreeEvaluator {
    /**
     * 执行决策树
     *
     * @param in      RoadInput（含数值）
     * @param results Map<String, DiseaseResult>，包含每项病害的 grade 字段（"优"/"良"/"中"/"次"/"差"）
     * @return Decision 包含原因与建议
     */
    public void decide(RoadInput in, Map<String, DiseaseResult> results, RoadFullResult res) {
        // 提取常用等级（防空指针）
        String hengxiangliefeng_grade = this.getGrade(results.get("横向裂缝"));
        String zongxiangliefeng_grade = this.getGrade(results.get("纵向裂缝"));
        String junlie_grade = this.getGrade(results.get("龟裂"));
        String kuailie_grade = this.getGrade(results.get("块裂"));
        String chezhe_grade = this.getGrade(results.get("车辙"));

        String reason1 = "";
        String solution1 = "";

        Integer xiufu_grade = null;
        // --- 主体决策树：根据横向裂缝等级展开（原 MATLAB 主要以横裂分支） ---
        if ("优".equals(hengxiangliefeng_grade) || "良".equals(hengxiangliefeng_grade)) {
            // 横向良好时，根据纵向等级进一步判断
            if ("优".equals(zongxiangliefeng_grade) || "良".equals(zongxiangliefeng_grade)) {
                // 多组组合判断（尽量忠实于 MATLAB 原文）
                if (("优".equals(junlie_grade) && "优".equals(kuailie_grade)) || ("优".equals(junlie_grade) && "良".equals(kuailie_grade)) || ("良".equals(junlie_grade) && "优".equals(kuailie_grade))) {
                    if ("优".equals(chezhe_grade) || "良".equals(chezhe_grade)) {
                        reason1 = "当前路面使用状况优良，暂时没有大的结构性损坏；";
                        xiufu_grade = 1;
                        solution1 = "维持现状，不需要专门采取修复措施，可按照养护计划进行预防性养护。";
                    } else if ("中".equals(chezhe_grade)) {
                        reason1 = "目前路面开裂情况优良，未发生结构性失效，而车辙严重可能是由于面层抗车辙能力不足，尤其在高温季节收到重载反复碾压，应属材料设计缺陷或压实度不足；";
                        xiufu_grade = 1;
                        solution1 = "以预防性养护为主，趁裂缝尚未发展，可针对性提升抗车辙能力，避免病害升级。";
                    } else { // 次/差
                        reason1 = "面层的抗车辙性能严重不足，材料设计存在缺陷或施工时压实度不足，重（超）载高温耦合作用加速了车辙形成，还可能是层间粘结失效；";
                        xiufu_grade = 2;
                        solution1 = "立即修复车辙区域。";
                    }

                } else if (("优".equals(junlie_grade) && "中".equals(kuailie_grade))
                        || ("良".equals(junlie_grade) && "良".equals(kuailie_grade))
                        || ("良".equals(junlie_grade) && "中".equals(kuailie_grade))
                        || ("中".equals(junlie_grade) && "优".equals(kuailie_grade))
                        || ("中".equals(junlie_grade) && "良".equals(kuailie_grade))) {
                    if ("优".equals(chezhe_grade) || "良".equals(chezhe_grade)) {
                        reason1 = "目前整体性能良好，但局部存在早期疲劳或环境侵蚀损伤导致了块裂和龟裂；";
                        xiufu_grade = 1;
                        solution1 = "以预防性养护为主，及时进行裂缝封闭，防止病害由于水分浸入、冰盐侵蚀与荷载作用加剧病害生成。";
                    } else if ("中".equals(chezhe_grade)) {
                        reason1 = "目前整体性能还算稳定，表面可能出现了老化脆化等早期疲劳，局部存在水损害隐患，面层材料高温稳定性不足；";
                        xiufu_grade = 1;
                        solution1 = "以预防性养护为主，封闭表层裂缝，对车辙区域局部处治。";
                    } else {
                        reason1 = "路面整体性能略显不足，表面抗车辙能力严重不足；";
                        xiufu_grade = 2;
                        solution1 = "立即修复车辙区域，及时封闭表层裂缝。";
                    }
                } else if (("良".equals(junlie_grade) && "次".equals(kuailie_grade)) || ("中".equals(junlie_grade) && "中".equals(kuailie_grade))
                        || ("次".equals(junlie_grade) && "良".equals(kuailie_grade))
                        || ("中".equals(junlie_grade) && "次".equals(kuailie_grade)) || ("次".equals(junlie_grade) && "中".equals(kuailie_grade))) {
                    if ("优".equals(chezhe_grade) || "良".equals(chezhe_grade)) {
                        reason1 = "路面疲劳问题较为突出，该地区可能存在超过设计预期的重载情况；";
                        xiufu_grade = 1;
                        solution1 = "以预防性养护为主，及时封闭裂缝，恢复表层性能。";
                    } else if ("中".equals(chezhe_grade)) {
                        reason1 = "路面疲劳问题较为突出，同时伴随了较严重的车辙，说明面层内部存在较大的剪应力，面层材料抗剪强度不足；";
                        xiufu_grade = 2;
                        solution1 = "立即封闭裂缝并修复车辙区域，可采用高等级预防性养护措施延长道路使用寿命，伺机等待道路整体大中修。";
                    } else {
                        reason1 = "路面疲劳问题较为突出，同时出现了严重的车辙，面层材料的抗车辙性能严重不足，抗剪强度也有所欠缺，也可能基层（柔性基层）强度过低导致面层内部产生了较大的剪应力；";
                        xiufu_grade = 2;
                        solution1 = "立即修复车辙区域，有条件可钻芯取样查看隐蔽结构层情况。";
                    }
                } else if (("中".equals(junlie_grade) && "差".equals(kuailie_grade)) || ("差".equals(junlie_grade) && "中".equals(kuailie_grade)) || ("次".equals(junlie_grade) && "次".equals(kuailie_grade))
                        || ("次".equals(junlie_grade) && "差".equals(kuailie_grade)) || ("差".equals(junlie_grade) && "次".equals(kuailie_grade)) || ("差".equals(junlie_grade) && "差".equals(kuailie_grade))) {
                    if ("优".equals(chezhe_grade) || "良".equals(chezhe_grade)) {
                        reason1 = "结构性损坏程度较大，该地区温度变化幅度大，同时伴随较大的流量的重载交通，昼夜变化的温度应力叠加车辆荷载使路面产生了大量自上而下的疲劳开裂；";
                        xiufu_grade = 2;
                        solution1 = "对路段进行整体性修复。";
                    } else if ("中".equals(chezhe_grade)) {
                        reason1 = "结构性损坏程度较大，温度应力与荷载应力的耦合作用加剧了路表开裂，面层材料抗力基本损失；";
                        xiufu_grade = 3;
                        solution1 = "对路段进行整体性修复。";
                    } else if ("次".equals(chezhe_grade) || "差".equals(chezhe_grade)) {
                        reason1 = "结构性损坏程度较大，路面结构、材料设计不能满足当地荷载与环境的双重作用，材料的抗裂性能与抗车辙性能严重不足；";
                        xiufu_grade = 3;
                        solution1 = "对路段进行整体性修复。";
                    }
                }
            } else if ("中".equals(zongxiangliefeng_grade)) {
                // 纵向为 中 的复杂分支（此处保留主要逻辑）
                if (("优".equals(junlie_grade) && "优".equals(kuailie_grade)) || ("优".equals(junlie_grade) && "良".equals(kuailie_grade)) || ("良".equals(junlie_grade) && "优".equals(kuailie_grade))) {
                    if ("优".equals(chezhe_grade) || "良".equals(chezhe_grade)) {
                        reason1 = "纵向裂缝损坏严重而无其他明显的结构性损坏，可能是纵向施工缝处理不良；若纵缝的两端指向路堤外侧，呈现一个很大的月牙形，需警惕路堤侧滑与不均匀沉降的风险；";
                        xiufu_grade = 1;
                        solution1 = "以预防性养护为主。封闭裂缝。采取交通引导协同措施，可在纵缝严重的区域安装震荡标线或电子发光标线，强制车辆居中行驶，远离施工搭接缝。";
                    } else if ("中".equals(chezhe_grade)) {
                        reason1 = "明显的纵缝与车辙同时出现，面层抗剪强度不足，可能伴随该地区超载严重，胎压不足导致轮胎两侧产生较大剪应力，拉和剪的作用同时导致路面损坏；";
                        xiufu_grade = 2;
                        solution1 = "立即封闭裂缝并修复车辙区域，可采用高等级预防性养护措施延长道路使用寿命，伺机等待道路整体大中修。";
                    } else if ("次".equals(chezhe_grade) || "差".equals(chezhe_grade)) {
                        reason1 = "重载问题突出，面层材料抗力明显不足；也可能基层损坏严重，导致面层剪应力超过容许范围；";
                        xiufu_grade = 2;
                        solution1 = "对路段进行整体性修复。";
                    }
                } else if (("优".equals(junlie_grade) && "中".equals(kuailie_grade)) || ("良".equals(junlie_grade) && "良".equals(kuailie_grade)) || ("良".equals(junlie_grade) && "中".equals(kuailie_grade))
                        || ("中".equals(junlie_grade) && "优".equals(kuailie_grade)) || ("中".equals(junlie_grade) && "良".equals(kuailie_grade))) {
                    if ("优".equals(chezhe_grade) || "良".equals(chezhe_grade)) {
                        reason1 = "荷载和环境的双重作用导致路面出现一定程度的疲劳损伤；明显连续较长的纵缝可能是施工搭接处理不良，若纵缝的两端指向路堤外侧，呈现一个很大的月牙形，需警惕路堤侧滑与不均匀沉降的风险；";
                        xiufu_grade = 1;
                        solution1 = "以预防性养护为主。封闭裂缝。";
                    } else if ("中".equals(chezhe_grade)) {
                        reason1 = "疲劳抗力有一定下降，尚可继续使用，面层高温稳定性不足，同时可能伴随该地区重载问题严重；明显连续较长的纵缝可能是施工搭接处理不良，若纵缝的两端指向路堤外侧，呈现一个很大的月牙形，需警惕路堤侧滑与不均匀沉降的风险；";
                        xiufu_grade = 2;
                        solution1 = "立即封闭裂缝并修复车辙区域，维持道路服务水平，伺机等待整体大中修。";
                    } else {
                        reason1 = "面层抗力基本损失，面层材料高温稳定性不足并伴随区域性重载超载问题；明显连续较长的纵缝可能是施工搭接处理不良，若纵缝的两端指向路堤外侧，呈现一个很大的月牙形，需警惕路堤侧滑与不均匀沉降的风险；";
                        xiufu_grade = 2;
                        solution1 = "对路段进行整体性修复。";
                    }
                } else if (("良".equals(junlie_grade) && "次".equals(kuailie_grade)) || ("中".equals(junlie_grade) && "中".equals(kuailie_grade)) || ("次".equals(junlie_grade) && "良".equals(kuailie_grade))
                        || ("中".equals(junlie_grade) && "次".equals(kuailie_grade)) || ("次".equals(junlie_grade) && "中".equals(kuailie_grade))) {
                    if ("优".equals(chezhe_grade) || "良".equals(chezhe_grade)) {
                        reason1 = "面层抗疲劳性能显著下降，积累了一定程度的结构性损伤，道路使用寿命进入到中期；";
                        xiufu_grade = 1;
                        solution1 = "以预防性养护为主，封闭裂缝，或进行薄层罩面。";
                    } else if ("中".equals(chezhe_grade)) {
                        reason1 = "路面结构疲劳损伤逐渐累积，尤其面层材料高温抗剪能力欠缺；";
                        xiufu_grade = 2;
                        solution1 = "及时封闭裂缝并修复车辙区域，维持道路服务水平，维修材料可考虑使用低标号沥青混合料或高性能改性沥青混合料。";
                    } else {
                        reason1 = "面层抗力基本损失，面层材料设计缺陷，抗疲劳性能和抗车辙性不足，";
                        xiufu_grade = 3;
                        solution1 = "对路段进行整体性修复，对面层进行铣刨重铺，重铺材料建议添加抗车辙剂或使用高性能改性沥青（如橡胶改性沥青），检查基层使用性能。";
                    }
                } else if ((junlie_grade.equals("中") && kuailie_grade.equals("差")) || (junlie_grade.equals("差") && kuailie_grade.equals("中"))
                        || (junlie_grade.equals("次") && kuailie_grade.equals("次")) || (junlie_grade.equals("次")
                        && kuailie_grade.equals("差")) || (junlie_grade.equals("差") && kuailie_grade.equals("次")) || (junlie_grade.equals("差") && kuailie_grade.equals("差"))) {
                    // 纵缝中但其它组合更严重时
                    if ("优".equals(chezhe_grade) || "良".equals(chezhe_grade)) {
                        reason1 = "该路段重载超载问题突出，伴随基层刚度过大导致面层开裂严重，且面层材料抗疲劳性能不足；";
                        solution1 = "及时封闭裂缝或整体罩面，增加面层抗力。";
                        xiufu_grade = 2;
                    } else if ("中".equals(chezhe_grade)) {
                        reason1 = "面层材料高温稳定性及抗车辙性能不足，且该路段重载问题突出；";
                        solution1 = "对路段进行整体性修复，建议进行整体罩面或铣刨重铺，材料应选择高性能改性沥青混合料。";
                        xiufu_grade = 3;
                    } else {
                        reason1 = "面层抗力严重不足，无法满足该区域重载交通的性能需求；";
                        solution1 = "对路段进行整体性修复，采用高性能改性沥青混合料（如胶粉改性沥青等），应增加面层厚度。";
                        xiufu_grade = 3;
                    }
                }

            } else if ("次".equals(zongxiangliefeng_grade) || "差".equals(zongxiangliefeng_grade)) {
                if (("优".equals(junlie_grade) && "优".equals(kuailie_grade))
                        || ("优".equals(junlie_grade) && "良".equals(kuailie_grade))
                        || ("良".equals(junlie_grade) && "优".equals(kuailie_grade))) {

                    switch (chezhe_grade) {
                        case "优":
                        case "良": // 第25种
                            reason1 = "若纵向裂缝大体平行于道路中线，则为施工缝处理不当；若在路堤区域纵向裂缝两端指向路堤外侧，呈现大的月牙形，则可能是路堤局部向外侧滑动；";
                            solution1 = "对于不良的施工缝，及时封闭裂缝即可，维持路面使用状况；可使用震荡标线或发光电子标线辅助车辆减少对施工缝位置的碾压；对于可能存在的路堤滑动，应立刻开展排查防治工作。";
                            xiufu_grade = 1;
                            break;
                        case "中": // 第26种
                            reason1 = "面层材料车辙性能不足，伴随该路段交通量较大，若纵向裂缝大体平行于道路中线，则为施工缝处理不当；若在路堤区域纵向裂缝两端指向路堤外侧，呈现大的月牙形，则可能是路堤局部向外侧滑动；";
                            solution1 = "及时封闭裂缝并修复车辙区域。对于不良的施工缝，及时封闭裂缝即可，维持路面使用状况；可使用震荡标线或发光电子标线辅助车辆减少对施工缝位置的碾压；对于可能存在的路堤滑动，应立刻开展排查防治工作。";
                            xiufu_grade = 1;
                            break;
                        case "次":
                        case "差": // 第27种
                            reason1 = "面层材料高温稳定性严重不足，较重的交通荷载水平加剧了因纵向施工搭接缝处理不当而形成的较长纵缝。";
                            solution1 = "及时封闭裂缝并修复车辙区域，车辙修复材料应选择高温稳定性强的沥青混合料，或添加抗车辙剂。对于不良的施工缝，及时封闭裂缝即可，维持路面使用状况；可使用震荡标线或发光电子标线辅助车辆减少对施工缝位置的碾压；对于可能存在的路堤滑动，应立刻开展排查防治工作。";
                            xiufu_grade = 2;
                            break;
                    }

                } else if (("优".equals(junlie_grade) && "中".equals(kuailie_grade))
                        || ("良".equals(junlie_grade) && "良".equals(kuailie_grade))
                        || ("良".equals(junlie_grade) && "中".equals(kuailie_grade))
                        || ("中".equals(junlie_grade) && "优".equals(kuailie_grade))
                        || ("中".equals(junlie_grade) && "良".equals(kuailie_grade))) {

                    switch (chezhe_grade) {
                        case "优":
                        case "良": // 第28种
                            reason1 = "荷载和环境的双重作用导致路面积累了一定程度的疲劳损伤，主要病害为突出的纵向裂缝；若纵向裂缝大体平行于道路中线，则为施工缝处理不当；若在路堤区域纵向裂缝两端指向路堤外侧，呈现大的月牙形，则可能是路堤局部向外侧滑动；";
                            solution1 = "以预防性养护为主，封闭表面裂缝，对于不良的施工缝，及时封闭裂缝即可，维持路面使用状况；可使用震荡标线或发光电子标线辅助车辆减少对施工缝位置的碾压；对于可能存在的路堤滑动，应立刻开展排查防治工作。";
                            xiufu_grade = 1;
                            break;
                        case "中": // 第29种
                            reason1 = "路面疲劳损伤累积已进入中期发展阶段，面层抗车辙能力差，可能该路段的交通量等级较高，存在一定重载超载问题；";
                            solution1 = "及时封闭裂缝并修复车辙区域，修复材料应选择高温稳定性强的沥青混合料，或添加抗车辙剂；建议可对该路段沥青层进行适当加厚。若路堤段出现大的月牙形纵向裂缝，裂缝两端指向路堤外侧，则立刻开展路堤滑动排查防治。";
                            xiufu_grade = 2;
                            break;
                        case "次":
                        case "差": // 第30种
                            reason1 = "该路段交通量大，可能存在严重的重载或超载问题，面层材料抗力已不足，尤其高温稳定性较差；";
                            solution1 = "及时封闭裂缝并修复车辙区域，修复材料应选用高温稳定性强的沥青混合料。还可采取较高等级的预防性养护措施，如进行就地热再生或薄层罩面，恢复表面性能，伺机等待整体大中修。若路堤段出现大的月牙形纵向裂缝，裂缝两端指向路堤外侧，则立刻开展路堤滑动排查防治。";
                            xiufu_grade = 2;
                            break;
                    }

                } else if (("良".equals(junlie_grade) && "次".equals(kuailie_grade))
                        || ("中".equals(junlie_grade) && "中".equals(kuailie_grade))
                        || ("次".equals(junlie_grade) && "良".equals(kuailie_grade))
                        || ("中".equals(junlie_grade) && "次".equals(kuailie_grade))
                        || ("次".equals(junlie_grade) && "中".equals(kuailie_grade))) {

                    switch (chezhe_grade) {
                        case "优":
                        case "良": // 第31种
                            reason1 = "路面疲劳寿命已进入中后期，面层抗力受损或不足，施工接缝处理不良或存在路堤滑坡隐患；";
                            solution1 = "以预防性养护为主，及时封闭裂缝，或采取罩面等措施维持表面性能，延长道路使用时间，伺机等待大中修。若路堤段出现大的月牙形纵向裂缝，裂缝两端指向路堤外侧，则立刻开展路堤滑动排查防治。";
                            xiufu_grade = 1;
                            break;
                        case "中": // 第32种
                            reason1 = "路面抗车辙性能不足，高温天气会持续加剧车辙程度，路面已积累较高程度的疲劳损伤，该路段交通量水平较高；";
                            solution1 = "及时封闭裂缝并修复车辙区域，修复材料应选择高温稳定性强的沥青混合料，或添加抗车辙剂；若路堤段出现大的月牙形纵向裂缝，裂缝两端指向路堤外侧，则立刻开展路堤滑动排查防治。";
                            xiufu_grade = 2;
                            break;
                        case "次":
                        case "差": // 第33种
                            reason1 = "该路段交通量大，可能存在严重的重载或超载问题，面层材料抗力已不足，尤其高温稳定性较差；";
                            solution1 = "修复车辙区域，封闭裂缝，面层材料应选用高性能改性沥青混合料以提升面层抗力，并适当增厚沥青层厚度；若路堤段出现大的月牙形纵向裂缝，裂缝两端指向路堤外侧，则立刻开展路堤滑动排查防治。";
                            xiufu_grade = 2;
                            break;
                    }

                } else if (("中".equals(junlie_grade) && "差".equals(kuailie_grade))
                        || ("差".equals(junlie_grade) && "中".equals(kuailie_grade))
                        || ("次".equals(junlie_grade) && "次".equals(kuailie_grade))
                        || ("次".equals(junlie_grade) && "差".equals(kuailie_grade))
                        || ("差".equals(junlie_grade) && "次".equals(kuailie_grade))
                        || ("差".equals(junlie_grade) && "差".equals(kuailie_grade))) {

                    switch (chezhe_grade) {
                        case "优":
                        case "良": // 第34种
                            reason1 = "路面疲劳寿命进入后期快速下降阶段，该路段交通荷载较重，荷载与环境共同作用加剧了路表各类裂缝的扩展；";
                            solution1 = "对该路段进行整体性修复。或采取罩面等措施维持表面性能，延长道路使用时间，伺机等待大中修。若路堤段出现大的月牙形纵向裂缝，裂缝两端指向路堤外侧，则立刻开展路堤滑动排查防治。";
                            xiufu_grade = 2;
                            break;
                        case "中": // 第35种
                            reason1 = "该路段存在较高等级的交通量，面层疲劳抗力损失殆尽，伴随高温稳定性较差，材料弹性恢复能力不足；";
                            solution1 = "对路段进行整体性修复，采用高性能改性沥青混合料构建道路表面层，或采取罩面等措施维持表面性能，延长道路使用时间，伺机等待整体大中修。若路堤段出现大的月牙形纵向裂缝，裂缝两端指向路堤外侧，则立刻开展路堤滑动排查防治。";
                            xiufu_grade = 2;
                            break;
                        case "次":
                        case "差": // 第36种
                            reason1 = "该路段交通荷载等级高，存在一定的重载和超载问题，面层整体性能严重不足；";
                            solution1 = "对路段进行整体性修复，对面层进行局部深度或全深度铣刨加铺或就地再生。";
                            xiufu_grade = 3;
                            break;
                    }
                }
            }

        } else if ("中".equals(hengxiangliefeng_grade)) {
            switch (zongxiangliefeng_grade) { // z = 纵向裂缝等级
                case "优":
                case "良":
                    if (("优".equals(junlie_grade) && "优".equals(kuailie_grade)) || ("优".equals(junlie_grade) && "良".equals(kuailie_grade)) || ("良".equals(junlie_grade) && "优".equals(kuailie_grade))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良": // 第37种
                                reason1 = "需判断横向裂缝生长方向，自下而上大多为反射裂缝，自上而下为温缩裂缝或温度-荷载疲劳裂缝，在低温时节快速发展；";
                                solution1 = "以预防性养护为主，及时封闭裂缝，有条件可进行隐蔽结构层服役状态检验（FWD模量反算、钻芯取样），延长路面使用寿命，自下而上型裂缝可对路段进行薄层罩面而后伺机等待大中修对基层进行修复。";
                                xiufu_grade = 1;
                                break;
                            case "中": // 第38种
                                reason1 = "该路段已经历一段服役时间，环境和荷载的双重作用下形成了多种类型的横向裂缝，面层材料的高温稳定性不足，出现被压密和磨损；";
                                solution1 = "及时封闭裂缝并修复车辙区域，重塑面层抗力，有条件可进行隐蔽结构层服役状态检验（FWD模量反算、钻芯取样），延长路面使用寿命，自下而上型裂缝可对路段进行薄层罩面而后伺机等待大中修对基层进行修复。";
                                xiufu_grade = 2;
                                break;
                            case "次":
                            case "差": // 第39种
                                reason1 = "面层压实度不足或已在使用中发生结构性松散和破坏，该地区可能存在重载超载问题；";
                                solution1 = "对面层进行整体性修复，采取就地热再生部分铣刨加铺；或采取先分项维修病害，再进行整体表面封层或1-2cm薄层罩面，针对重交通情况应适当增加面层厚度或换用高性能沥青混合料。";
                                xiufu_grade = 2;
                                break;
                        }
                    } else if ((junlie_grade.equals("优") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("优")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("良"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":  // 第40种
                                reason1 = "在拉应力和剪应力的共同作用下结构已出现一定程度的疲劳损坏，半刚性基层可能已产生一定程度的开裂，面层表面在荷载应力和温度应力的作用下也会产生疲劳开裂，基层刚度不易过大；";
                                solution1 = "及时封闭裂缝，避免裂缝继续扩展，维持面层服役性能。";
                                xiufu_grade = 1;
                                break;
                            case "中":  // 第41种
                                reason1 = "荷载与环境的双重作用导致面层出现自下而上和自上而下的各类裂缝，面层材料已产生结构性松散软弱或磨损，稳定性不足；";
                                solution1 = "修复车辙区域并封闭裂缝，可采取部分深度的就地热再生或铣刨重铺；有条件可进行隐蔽结构层服役状态检验（FWD模量反算、钻芯取样），根据基层状态决定维修方式（仅修复面层病害 or 对基层进行修复补强）。";
                                xiufu_grade = 2;
                                break;
                            case "次":
                            case "差":  // 第42种
                                reason1 = "该路段重载问题严重，面层材料抗力不足，或基层可能已经产生破损导致面层剪应力过大而加速车辙形成；";
                                solution1 = "对面层进行整体性修复，采取就地热再生或部分铣刨加铺，加铺材料应选用高性能沥青混合料或添加抗车辙剂，应进行隐蔽结构层服役状态检验（FWD模量反算、钻芯取样），根据基层状态决定维修方式。";
                                xiufu_grade = 2;
                                break;
                        }
// 第43-45种情况
                    } else if ((junlie_grade.equals("良") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("中"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":  // 第43种
                                reason1 = "基层干缩、拱胀开裂导致面层受力不佳而产生自下而上开裂，面层受表面温度应力持续影响并与荷载应力叠加而产生自上而下疲劳开裂；";
                                solution1 = "进行整体性修复，封闭裂缝，有条件可进行隐蔽结构层服役状态检验（FWD模量反算、钻芯取样），根据基层状态决定维修方式（是否对面层进行整体替换或翻新、基层是否处治），从全寿命周期经济技术效益方面决策。";
                                xiufu_grade = 2;
                                break;
                            case "中":  // 第44种
                                reason1 = "面层材料稳定性不足，在重交通环境下出现结构性损坏；";
                                solution1 = "进行整体性修复，根据车辙深度进行一定深度的就地热再生或铣刨加罩，有条件可进行隐蔽结构层服役状态检验（FWD模量反算、钻芯取样），根据基层状态决定维修方式（是否对面层进行整体替换或翻新、基层是否处治），从全寿命周期经济技术效益方面决策。";
                                xiufu_grade = 2;
                                break;
                            case "次":
                            case "差":  // 第45种
                                reason1 = "该路段交通量大，重载问题严重，面层材料抗力不足，基层可能也出现了较高密度的开裂或碎裂，导致面层剪应力增大；";
                                solution1 = "进行整体性修复，根据车辙深度进行一定深度的就地热再生或铣刨加罩，加罩材料应选择高性能沥青混合料（胶粉改性或SBS改性沥青混合料），有条件可进行隐蔽结构层服役状态检验（FWD模量反算、钻芯取样），根据基层状态决定维修方式（是否对面层进行整体替换或翻新、基层是否处治），从全寿命周期经济技术效益方面决策。";
                                xiufu_grade = 3;
                                break;
                        }
// 第46-48种情况
                    } else if ((junlie_grade.equals("中") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("差"))) {

                        switch (chezhe_grade) {
                            case "优":
                            case "良":  // 第46种
                                reason1 = "面层已承受高次数疲劳作用，产生了不可逆的疲劳损坏，该地区应面临繁重的交通荷载，面层厚度不足，基层刚度过大，导致路面早期便产生裂缝损坏并在荷载和环境的双重作用下快速扩展；";
                                solution1 = "对路段进行整体性修复，应对隐蔽结构层进行服役状态检验（FWD模量反算或钻芯取样），若基层状况良好，则对面层进行铣刨重铺、部分铣刨加罩或修复裂缝后加罩均可。";
                                xiufu_grade = 2;
                                break;
                            case "中":  // 第47种
                                reason1 = "面层已承受高次数疲劳作用，产生了不可逆的疲劳损坏，该地区应面临繁重的交通荷载，面层厚度不足，基层刚度过大，导致路面早期便产生裂缝损坏并在荷载和环境的双重作用下快速扩展，此时基层可能已经产生了破碎型损坏，导致面层剪应力过大，车辙深度迅速增加；";
                                solution1 = "对路段进行整体性修复，应对隐蔽结构层进行服役状态检验（FWD模量反算或钻芯取样），若基层状况良好，则根据车辙深度对面层进行铣刨重铺、部分铣刨加罩或就地热再生。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":  // 第48种
                                reason1 = "面层在荷载与环境的多重疲劳作用下已产生结构性损坏，该地区交通荷载繁重，面层厚度和性能不足，结构设计有待优化；";
                                solution1 = "对路段进行整体性修复，评估基层服役状态是否需要维修，应对面层进行铣刨重铺，重铺材料选用高性能沥青混合料，并建议适当增加沥青层厚度。";
                                xiufu_grade = 3;
                                break;
                        }
                    }
                    break;
                case "中":
                    if (("优".equals(junlie_grade) && "优".equals(kuailie_grade)) || ("优".equals(junlie_grade) && "良".equals(kuailie_grade)) || ("良".equals(junlie_grade) && "优".equals(kuailie_grade))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良": // 第49种
                                reason1 = "明显的横缝和纵缝是长期荷载与环境双重作用的结果，轮胎会引起路表横向和纵向拉应力造成开裂，若出现路堤区域大的月牙形纵缝，需警惕滑坡风险；";
                                solution1 = "及时对裂缝进行封闭和处治，建议对隐蔽结构层进行服役状态评估；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加；";
                                xiufu_grade = 1;
                                break;
                            case "中": // 第50种
                                reason1 = "该路段交通繁忙，可能伴随存在一定的重载超载问题，疲劳抗力和高温稳定性不足；若出现路堤区域大的月牙形纵缝，需警惕滑坡风险；";
                                solution1 = "封闭裂缝并修复车辙区域，修复材料应选择高性能沥青混合料，可修复局部病害后增加整体罩面或封层，增强结构整体抵抗荷载的能力，对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加；";
                                xiufu_grade = 2;
                                break;
                            case "次":
                            case "差": // 第51种
                                reason1 = "面层高温稳定性严重不足，已经产生结构性松散和集料骨架失效，基层刚度设计过大导致面层内应力激增，裂缝在通车后迅速扩展；若出现路堤区域大的月牙形纵缝，需警惕滑坡风险；";
                                solution1 = "对路段进行整体性修复，根据车辙深度进行部分铣刨重铺或完全铣刨，可通过FWD模量反演或钻芯取样评估基层服役状态，精细化制定养护方案，对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加；";
                                xiufu_grade = 2;
                                break;
                        }
                    } else if ((junlie_grade.equals("优") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("优")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("良"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "面层和基层在荷载和环境的双重作用下逐渐积累疲劳损伤和开裂，路面寿命已进入中期；若出现路堤区域大的月牙形纵缝，需警惕滑坡风险；";
                                solution1 = "及时对裂缝进行处治，采用封层或薄层罩面重塑面层，可通过FWD模量反演或钻芯取样评估基层服役状态，若自下而上裂缝较多或基层出现软弱破碎，则需对面层进行铣刨重铺；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 1;
                                break;
                            case "中":
                                reason1 = "路面服役已进入中期，在多重因素的作用下裂缝逐渐发展，尤其在夏季由于面层抗力和集料骨架丧失，高温稳定性不足导致车辙逐渐增长；若出现路堤区域大的月牙形纵缝，可能是土基存在滑坡隐患；";
                                solution1 = "修复车辙区域并封闭裂缝，可采取部分深度的就地热再生或铣刨重铺；有条件可进行隐蔽结构层服役状态检验（FWD模量反算、钻芯取样），根据基层状态决定维修方式（仅修复面层病害 or 对基层进行修复补强），对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 2;
                                break;
                            case "次":
                            case "差":
                                reason1 = "面层材料高温稳定性严重不足，在高温天气和重载作用是集料骨架抗力快速减退，面层厚度不足和基层刚度较大导致面层内应力激增，裂缝迅速发展；需观察路堤区域是否存在大的月牙形裂缝，土基可能存在滑坡隐患；";
                                solution1 = "对路段进行整体性修复，根据车辙深度进行部分铣刨重铺或完全铣刨，重铺材料应选择抗车辙能力强的高性能沥青混合料，在施工时适当增加压实功；有条件可进行隐蔽结构层服役状态检验（FWD模量反算、钻芯取样），根据基层状态决定维修方式（仅修复面层病害 or 对基层进行修复补强），对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 2;
                                break;
                        }
                    } else if ((junlie_grade.equals("良") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("中"))) {

                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "荷载和温度的共同作用导致路面在车辆荷载的反复作用下形成了疲劳，面层进入服役中后期；若出现路堤区域大的月牙形纵缝，需警惕滑坡风险；";
                                solution1 = "及时对裂缝进行封闭和处治，恢复路面抗力，可采用灌缝后加铺封层或微表处，若掌握基层等隐蔽结构层服役状态，可进一步细化维修方案（基层良好：对面层进行较高等级的结构性补强，更大限度延长道路使用寿命；基层软弱或破碎：及时对面层铣刨，处治基层后再重铺）；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 2;
                                break;
                            case "中":
                                reason1 = "荷载和温度的共同作用导致路面在车辆荷载的反复作用下形成了疲劳，面层进入服役中后期，并且面层材料存在高温稳定性不足、集料骨架嵌挤不足的问题；若出现路堤区域大的月牙形纵缝，需警惕滑坡风险；";
                                solution1 = "修复车辙区域并封闭裂缝，可采取部分深度的就地热再生或铣刨重铺，重铺材料应选择高性能改性沥青、低标号沥青或添加抗车辙剂的沥青混合料；有条件可进行隐蔽结构层服役状态检验（FWD模量反算、钻芯取样），根据基层状态决定维修方式（仅修复面层病害 or 对基层进行修复补强）；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 2;
                                break;
                            case "次":
                            case "差":
                                reason1 = "面层材料高温稳定性严重不足，骨架结构不稳定，同时沥青面层厚度不足和基层过厚过刚导致面层内应力较大，开裂风险较高；若出现路堤区域大的月牙形纵缝，两端指向路堤侧，需警惕滑坡风险；";
                                solution1 = "对路段进行整体性修复，根据车辙深度进行部分铣刨重铺或完全铣刨，重铺材料应选择抗车辙能力强的高性能沥青或低标号沥青混合料，在施工时适当增加压实功；有条件可进行隐蔽结构层服役状态检验（FWD模量反算、钻芯取样），根据基层状态决定维修方式（仅修复面层病害 or 对基层进行修复补强）；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 3;
                                break;
                        }
                    } else if ((junlie_grade.equals("中") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("差"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "面层在疲劳作用下破损严重，若通车时间或距上一次大中修时间较短，则该路段结构存在设计缺陷或未进行及时的预防性养护维修，面层厚度不足或基层开裂损伤较重；若出现路堤区域大的月牙形纵缝，两端指向路堤侧，需警惕滑坡风险；";
                                solution1 = "及时对裂缝进行封闭和处治，恢复路面抗力，可采用灌缝后加铺封层或微表处，若掌握基层等隐蔽结构层服役状态，可进一步细化维修方案（基层良好：对面层进行较高等级的结构性补强，更大限度延长道路使用寿命；基层软弱或破碎：及时对面层铣刨，处治基层后再重铺）；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 2;
                                break;
                            case "中":
                                reason1 = "面层材料抗力不足，低温时抗裂性能不足，高温时稳定性不足，在荷载与环境的多重因素下裂缝和变形逐渐发展；若出现路堤区域大的月牙形纵缝，两端指向路堤侧，需警惕滑坡风险；";
                                solution1 = "修复车辙区域并封闭裂缝，可采取部分深度的就地热再生或铣刨重铺，重铺材料应选择高性能改性沥青、低标号沥青或添加抗车辙剂的沥青混合料，保证施工质量；有条件可通过钻芯取样、FWD模量反算、探地雷达检测等方法评估隐蔽结构层服役状态，根据基层状态决定维修方式（仅修复面层病害 or 对基层进行修复补强）；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":
                                reason1 = "面层材料高温稳定性严重不足，骨架结构不稳定，同时沥青面层厚度不足和基层过厚过刚导致面层内应力较大，开裂风险较高；若出现路堤区域大的月牙形纵缝，两端指向路堤侧，需警惕滑坡风险；";
                                solution1 = "对路段进行整体性修复，根据车辙深度进行部分铣刨重铺或完全铣刨，重铺材料应选择抗车辙能力强的高性能沥青或低标号沥青混合料，在施工时适当增加压实功，施工结束后避免过早开放交通；有条件可通过钻芯取样、FWD模量反算、探地雷达检测等方法评估隐蔽结构层服役状态，根据基层状态决定维修方式（仅修复面层病害 or 对基层进行修复补强）；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 3;
                                break;
                        }
                    }
                    break;
                case "次":
                case "差":
                    if (("优".equals(junlie_grade) && "优".equals(kuailie_grade)) || ("优".equals(junlie_grade) && "良".equals(kuailie_grade)) || ("良".equals(junlie_grade) && "优".equals(kuailie_grade))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良": // 第61种
                                reason1 = "横向裂缝属沥青路面常见病害，多源于路面受力状态不佳，可能存在温度应力过大或各结构层刚度不协调导致内力较大，需结合路面服役状态和维修历史进一步判别；纵向裂缝通常为非荷载产生但荷载加剧型裂缝...";
                                solution1 = "需及时对裂缝进行封闭，防止水分侵入结构内部加剧损害，对于不良的施工搭接缝可通过开槽换填的方式根本性解决...";
                                xiufu_grade = 2;
                                break;
                            case "中": // 第62种
                                reason1 = "面层材料的集料骨架抗力不足，或存在施工结束后过早开放交通，横向裂缝则属于沥青路面最常见的结构性病害...";
                                solution1 = "及时对裂缝进行封闭和处治，修复车辙区域，可采用整体性修复措施（如部分深度的铣刨罩面或就地热再生）...";
                                xiufu_grade = 2;
                                break;
                            case "次":
                            case "差": // 第63种
                                reason1 = "面层材料的集料骨架抗力严重不足，高温稳定性差，横向裂缝则属于沥青路面最常见的结构性病害...";
                                solution1 = "对路段进行整体性修复，根据车辙深度对面层进行铣刨重铺，重铺材料应选择高温稳定性强的沥青混合料...";
                                xiufu_grade = 3;
                                break;
                        }
                    } else if ((junlie_grade.equals("优") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("优")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("良"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "路面在荷载与环境的共同作用下积累了疲劳损伤，抗裂性能下降，裂缝逐渐扩展，面层抗疲劳能力不足；纵向裂缝通常为非荷载产生但荷载加剧型裂缝，较长的平行于行车道中线的纵缝大多为不良的施工搭接缝，路堤区域大的月牙形裂缝则提示可能存在滑坡隐患，轮迹带两侧也可能出现单条的纵裂，与重载轮胎在表面造成的拉应力有关；";
                                solution1 = "及时封闭裂缝，可叠加一层防水封层或超粘层，恢复表面性能并延缓结构性能衰退，伺机等待大中修；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 2;
                                break;
                            case "中":
                                reason1 = "面层混合料高温稳定性不足，集料骨架无法抵抗重载压力，此外沥青与集料的粘附性差将导致集料松散，加剧车辙形成；横向裂缝分为自上而下裂缝和自下而上的裂缝，成因归结为结构受力不良，沥青层厚度薄、层间粘结不良、层间刚度差距过大都会造成裂缝和车辙形成；纵向裂缝大多为施工搭接不良或轮胎造成的表面拉裂或剪裂，而路堤区域大的月牙形裂缝则提示可能存在滑坡隐患；";
                                solution1 = "根据车辙深度进行部分铣刨加铺，注意加铺层与下卧层界面的粘结问题，可采用即时加热工艺，在摊铺时同步对下卧层加热，增强沥青层整体性，保证施工质量，提高沥青层高温稳定性。";
                                xiufu_grade = 2;
                                break;
                            case "次":
                            case "差":
                                reason1 = "面层与基层刚度相差较大、面层厚度较薄导致的剪应力增大，或由于沥青的迁移和损失导致结构内部的松散都会导致严重的车辙；纵向裂缝通常为非荷载产生但荷载加剧型裂缝，较长的平行于行车道中线的纵缝大多为不良的施工搭接缝，路堤区域大的月牙形裂缝则提示可能存在滑坡隐患，轮迹带两侧也可能出现单条的纵裂，与重载轮胎在表面造成的拉应力有关；";
                                solution1 = "对路段进行整体性修复，根据车辙深度进行部分或全深度铣刨重铺，适当增加压实功，保证压实度；若条件不足，可采取薄层罩面暂时维持路面服务水平，伺机等待大中修。";
                                xiufu_grade = 3;
                                break;
                        }
                    } else if ((junlie_grade.equals("良") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("中"))) {

                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "材料不断老化并随着荷载作用次数的增加不断积累疲劳损伤，存在温度应力与荷载应力的共同疲劳作用；特别需要注意路堤路段大的月牙形纵裂（两端指向路堤），可能存在滑坡隐患；";
                                solution1 = "及时封闭裂缝，采取部分深度的就地热再生，或在封闭裂缝的基础上叠加一层防水封层或超粘层，恢复表面性能并延缓结构性能衰退，伺机等待大中修；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 2;
                                break;
                            case "中":
                                reason1 = "面层剪应力大可导致车辙与裂缝的扩展，可能存在沥青层内部松散脱粘导致实际承重沥青层厚度薄、各结构层刚度相差过大等问题；特别需要注意路堤路段大的月牙形纵裂（两端指向路堤），可能存在滑坡隐患；";
                                solution1 = "对路段进行整体性修复，进行部分铣刨重铺（新拌料或厂拌再生料），增加重铺层与原下卧层的粘结；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":
                                reason1 = "面层与基层刚度相差较大、面层厚度较薄导致的剪应力增大，或由于沥青的迁移和损失导致结构内部的松散都会导致严重的车辙；纵向裂缝通常为非荷载产生但荷载加剧型裂缝，较长的平行于行车道中线的纵缝大多为不良的施工搭接缝，路堤区域大的月牙形裂缝则提示可能存在滑坡隐患，轮迹带两侧也可能出现单条的纵裂，与重载轮胎在表面造成的拉应力有关；";
                                solution1 = "对路段进行整体性修复，根据车辙深度进行部分或全深度铣刨重铺，重铺前需评估基层剩余寿命与服役状态，及时进行裂缝封闭与结构补强（或将半刚性基层击碎改为级配碎石柔性基层路面）；对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 3;
                                break;
                        }
                    } else if ((junlie_grade.equals("中") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("差"))) {

                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "材料老化、各项性能衰退、环境、荷载等多种因素的综合作用导致路面进入服役后期，该路段此前未能及时进行预防性养护，特别需要注意路堤路段大的月牙形纵裂（两端指向路堤），可能存在滑坡隐患；";
                                solution1 = "对路段进行整体性修复，部分或全深度铣刨重铺，或采取就地热再生；若采取全深度沥青层铣刨，应评估基层剩余寿命及服役状态。对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 3;
                                break;
                            case "中":
                                reason1 = "材料老化、各项性能衰退、环境、荷载等多种因素的综合作用导致路面进入服役后期，若车辙形成时间较短，则存在结构设计不合理（面层厚度不足、层间粘结差、刚度不协调）和重载交通（交通量大、大型载重货车、胎压与载重不匹配）等问题，该路段此前未能及时进行预防性养护，特别需要注意路堤路段大的月牙形纵裂（两端指向路堤），可能存在滑坡隐患；";
                                solution1 = "对路段进行整体性修复，根据车辙深度进行部分或全深度铣刨重铺，或采取就地热再生；若采取全深度沥青层铣刨，应评估基层剩余寿命及服役状态。对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":
                                reason1 = "材料老化、各项性能衰退、环境、荷载等多种因素的综合作用导致路面进入服役后期，该路段此前未能及时进行预防性养护，特别需要注意路堤路段大的月牙形纵裂（两端指向路堤），可能存在滑坡隐患；";
                                solution1 = "对路段进行整体性修复，进行全深度铣刨重铺或就地热再生，注意保证施工压实度。对可能存在的滑坡风险段，提前布置提醒标志（指示牌、电子发光地面显示屏）以减少对滑坡风险位置的荷载施加。";
                                xiufu_grade = 3;
                                break;
                        }
                    }
                    break;
            }
        } else if ("次".equals(hengxiangliefeng_grade) || "差".equals(hengxiangliefeng_grade)) {
            switch (zongxiangliefeng_grade) {
                case "优":
                case "良":
                    if ((junlie_grade.equals("优") && kuailie_grade.equals("优")) ||
                            (junlie_grade.equals("优") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("优"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "开裂主要来源于温度收缩裂缝和基层反射裂缝，荷载的作用加速了开裂过程，该地区气温较低且温度变化大，这种横向裂缝通常在开放交通的早期便迅速扩展；";
                                solution1 = "沥青层已基本失效，严重影响行车舒适度，应对裂缝进行钻芯取样，确认裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，应提高面层抗裂性能，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝。";
                                xiufu_grade = 2;
                                break;
                            case "中":
                                reason1 = "温度应力是造成大量横缝的主要原因，面层沥青混合料抗裂性能严重不足，表面显著变化的温度应力叠加荷载应力造成了自上而下的开裂，温度和湿度环境造成基层开裂从而引起反射裂缝是自下而上开裂的主要原因，另外面层和基层的层间脱粘也会造成沥青层底部拉应变增大引起开裂，在面层抗力下降的基础上，车辙在重载作用下快速形成，此类现象多见于北方重载道路；";
                                solution1 = "沥青层已基本失效，严重影响行车舒适度，应对裂缝进行钻芯取样，确认裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，应提高面层抗裂性能，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝。";
                                xiufu_grade = 2;
                                break;
                            case "次":
                            case "差":
                                reason1 = "严重的横向开裂基本源于沥青混合料抗裂性能不足，在温度和荷载的作用下产生了自上而下和自下而上的裂缝，同时该地区交通荷载繁重，存在一定比例的重载超载车辆，面层设计厚度可能较薄导致沥青层内剪应力过大；";
                                solution1 = "对面层进行全厚度铣刨重铺，在面层和基层之间设置应力吸收层，增加沥青层厚度或采用高性能材料，或从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，或将部分半刚性基层铣刨改为沥青稳定碎石，增加沥青层厚度。";
                                xiufu_grade = 3;
                                break;
                        }

                    } else if ((junlie_grade.equals("优") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("优")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("良"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "路面积累了一定的疲劳损伤，明显的横向开裂主要来源于温度收缩裂缝和基层反射裂缝，荷载的作用加速了开裂过程，该地区气温较低且温度变化大，这种横向裂缝通常在开放交通的早期便迅速扩展；";
                                solution1 = "沥青层已基本失效，严重影响行车舒适度，应对裂缝进行钻芯取样，确认裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，应提高面层抗裂性能，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝。";
                                xiufu_grade = 2;
                                break;
                            case "中":
                                reason1 = "路面积累了一定的疲劳损伤，温度应力是造成大量横缝的主要原因，面层沥青混合料抗裂性能严重不足，表面显著变化的温度应力叠加荷载应力造成了自上而下的开裂，温度和湿度环境造成基层开裂从而引起反射裂缝是自下而上开裂的主要原因，另外面层和基层的层间脱粘也会造成沥青层底部拉应变增大引起开裂，在面层抗力下降的基础上，车辙在重载作用下快速形成，此类现象多见于北方重载道路；";
                                solution1 = "沥青层已基本失效，严重影响行车舒适度，应对裂缝进行钻芯取样，确认裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，应提高面层抗裂性能，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":
                                reason1 = "路面积累了一定的疲劳损伤，严重的横向开裂基本源于沥青混合料抗裂性能不足，在温度和荷载的作用下产生了自上而下和自下而上的裂缝，同时该地区交通荷载繁重，存在一定比例的重载超载车辆，面层设计厚度可能较薄导致沥青层内剪应力过大；";
                                solution1 = "对面层进行全厚度铣刨重铺，在面层和基层之间设置应力吸收层，增加沥青层厚度或采用高性能材料，或从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，或将部分半刚性基层铣刨改为沥青稳定碎石，增加沥青层厚度。";
                                xiufu_grade = 3;
                                break;
                        }
                    } else if ((junlie_grade.equals("良") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("中"))) {

                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "在环境和荷载的综合作用下路面进入疲劳中期，该路段车辆荷载繁重，基层可能也出现较多开裂；";
                                solution1 = "对面层进行钻芯取样，确定确认裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，应提高面层抗裂性能，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝。";
                                xiufu_grade = 2;
                                break;
                            case "中":
                                reason1 = "在环境和荷载的综合作用下路面进入疲劳中期，且该路段车辆荷载繁重，面层沥青混合料抗裂性能严重不足，表面显著变化的温度应力叠加荷载应力造成了自上而下的开裂，温度和湿度环境造成基层开裂从而引起反射裂缝是自下而上开裂的主要原因，另外面层和基层的层间脱粘也会造成沥青层底部拉应变增大引起开裂，在面层抗力下降的基础上，车辙在重载作用下快速形成，此类现象多见于北方重载道路；";
                                solution1 = "沥青层已基本失效，严重影响行车舒适度，应对裂缝进行钻芯取样，确认裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，应提高面层抗裂性能，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":
                                reason1 = "在环境和荷载的综合作用下路面进入疲劳中期，且该路段车辆荷载繁重并伴随一定的重载和超载问题，面层剪应力较大导致疲劳开裂和车辙问题严重，可能是基层刚度过高、面层厚度不足等原因；";
                                solution1 = "对面层进行全厚度铣刨重铺，在面层和基层之间设置应力吸收层，增加沥青层厚度或采用高性能材料，或从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，或将部分半刚性基层铣刨改为沥青稳定碎石，增加沥青层厚度。";
                                xiufu_grade = 3;
                                break;
                        }
                    }
                    // 第82~84种情况
                    else if ((junlie_grade.equals("中") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("差"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "该路段交通荷载繁重，结构在多种因素作用下已产生不可逆损伤；";
                                solution1 = "对面层进行全厚度铣刨重铺，面层材料应选择抗裂性能强的沥青混合料，增强材料韧性，对基层服役状态进行评估（FWD模量检测），裂缝较少可选择进行维修并加铺应力吸收层，裂缝较多则建议铣刨重铺或直接击碎改造为级配碎石基层路面。";
                                xiufu_grade = 3;
                                break;
                            case "中":
                            case "次":
                            case "差":
                                reason1 = "该路段交通荷载繁重，结构在多种因素作用下已产生不可逆损伤";
                                solution1 = "对面层进行全厚度铣刨重铺，面层材料应选择抗裂性能强的沥青混合料，增强材料韧性，对基层服役状态进行评估（FWD模量检测），裂缝较少可选择进行维修并加铺应力吸收层，裂缝较多则建议铣刨重铺或直接击碎改造为级配碎石基层路面。";
                                xiufu_grade = 3;
                                break;
                        }
                    }
                    break;
                case "中":
                    if ((junlie_grade.equals("优") && kuailie_grade.equals("优")) ||
                            (junlie_grade.equals("优") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("优"))) {

                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "结构服役进入中后期，车辆荷载会引起路表拉应力，造成自上而下的横向与纵向开裂，特别在寒冷地区，路面应力水平叠加了温度应力，裂缝扩展速度更快；此外，沥青层厚度不足、层间粘结不良以及各层模量相差过大时，将增大面层内部剪应力，加速开裂；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "沥青层已基本失效，应对裂缝进行钻芯取样，确定裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，重铺材料选择抗裂性能强的材料，保证施工压实度，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 2;
                                break;
                            case "中":
                                reason1 = "结构服役进入中后期，车辆荷载会引起路表拉应力，造成自上而下的横向与纵向开裂，特别在寒冷地区，路面应力水平叠加了温度应力，裂缝扩展速度更快；此外，沥青层厚度不足、层间粘结不良以及各层模量相差过大时，将增大面层内部剪应力，加速开裂和车辙；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "沥青层已基本失效，应对裂缝进行钻芯取样，确定裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，重铺材料选择抗裂性能强的材料，保证施工压实度，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 2;
                                break;
                            case "次":
                            case "差":
                                reason1 = "严重的横向开裂基本源于沥青混合料抗裂性能不足，在温度和荷载的作用下产生了自上而下和自下而上的裂缝，同时该地区交通荷载繁重，存在一定比例的重载超载车辆，面层设计厚度可能较薄导致沥青层内剪应力过大，造成剪切型疲劳开裂和车辙快速形成；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对面层进行全厚度铣刨重铺，在面层和基层之间设置应力吸收层，增加沥青层厚度或采用高性能材料，或从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，或将部分半刚性基层铣刨改为沥青稳定碎石，增加沥青层厚度；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                        }
                    }
                    // 第88~90种情况
                    else if ((junlie_grade.equals("优") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("优")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("良"))) {

                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "路面积累了一定的疲劳损伤，明显的横向开裂主要来源于温度收缩裂缝和基层反射裂缝，荷载的作用加速了开裂过程，该地区气温较低且温度变化大，这种横向裂缝通常在开放交通的早期便迅速扩展；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "沥青层已基本失效，严重影响行车舒适度，应对裂缝进行钻芯取样，确定裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，应提高面层抗裂性能，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 2;
                                break;
                            case "中":
                                reason1 = "路面积累了一定的疲劳损伤，温度应力是造成大量横缝的主要原因，面层沥青混合料抗裂性能严重不足，表面显著变化的温度应力叠加荷载应力造成了自上而下的开裂，温度和湿度环境造成基层开裂从而引起反射裂缝是自下而上开裂的主要原因，另外面层和基层的层间脱粘也会造成沥青层底部拉应变增大引起开裂，在面层抗力下降的基础上，车辙在重载作用下快速形成，此类现象多见于北方重载道路；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "沥青层已基本失效，严重影响行车舒适度，应对裂缝进行钻芯取样，确定裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，应提高面层抗裂性能，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":
                                reason1 = "路面积累了一定的疲劳损伤，严重的横向开裂基本源于沥青混合料抗裂性能不足，在温度和荷载的作用下产生了自上而下和自下而上的裂缝，同时该地区交通荷载繁重，存在一定比例的重载超载车辆，面层设计厚度可能较薄导致沥青层内剪应力过大；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对面层进行全厚度铣刨重铺，在面层和基层之间设置应力吸收层，增加沥青层厚度或采用高性能材料，或从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，或将部分半刚性基层铣刨改为沥青稳定碎石，增加沥青层厚度；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                        }
                    } else if ((junlie_grade.equals("良") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("中"))) {

                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "在环境和荷载的综合作用下路面进入疲劳中期，该路段车辆荷载繁重，基层可能也出现较多开裂；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对面层进行钻芯取样，确定裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，应提高面层抗裂性能，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 2;
                                break;
                            case "中":
                                reason1 = "；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "沥青层已基本失效，严重影响行车舒适度，应对裂缝进行钻芯取样，确定裂缝扩展深度和生长方向，对沥青层进行部分深度或全深度铣刨重铺，或就地再生，应提高面层抗裂性能，若对沥青层完全铣刨，重铺时应检查基层状态并加铺一层应力吸收层（橡胶沥青或碎石封层），减少反射裂缝；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":
                                reason1 = "；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对面层进行全厚度铣刨重铺，在面层和基层之间设置应力吸收层，增加沥青层厚度或采用高性能材料，或从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，或将部分半刚性基层铣刨改为沥青稳定碎石，增加沥青层厚度；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                        }

                    } else if ((junlie_grade.equals("中") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("差"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":
                                reason1 = "该路段交通荷载繁重，结构在多种因素作用下已产生不可逆损伤；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对面层进行全厚度铣刨重铺，面层材料应选择抗裂性能强的沥青混合料，增强材料韧性，对基层服役状态进行评估（FWD模量检测），裂缝较少可选择进行维修并加铺应力吸收层，裂缝较多则建议铣刨重铺或直接击碎改造为级配碎石基层路面；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                            case "中":
                                reason1 = "该路段交通荷载繁重，结构在多种因素作用下已产生不可逆损伤；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对面层进行全厚度铣刨重铺，面层材料应选择抗裂性能强的沥青混合料，增强材料韧性，对基层服役状态进行评估（FWD模量检测），裂缝较少可选择进行维修并加铺应力吸收层，裂缝较多则建议铣刨重铺或直接击碎改造为级配碎石基层路面；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":
                                reason1 = "该路段交通荷载繁重，结构在多种因素作用下已产生不可逆损伤；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对面层进行全厚度铣刨重铺，面层材料应选择抗裂性能强的沥青混合料，增强材料韧性，对基层服役状态进行评估（FWD模量检测），裂缝较少可选择进行维修并加铺应力吸收层，裂缝较多则建议铣刨重铺或直接击碎改造为级配碎石基层路面；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                        }
                    }
                    break;
                case "次":
                case "差":
                    if ((junlie_grade.equals("优") && kuailie_grade.equals("优")) ||
                            (junlie_grade.equals("优") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("优"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":   // 第97种
                                reason1 = "路面破损已非常严重，前期缺少及时的预防性与修复性养护，基层等隐蔽层可能也出现了损伤；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对路面进行整体性修复，可参照新建路面标准重新设计结构和材料，对面层进行全厚度铣刨重铺，面层材料应选择抗裂性能强的沥青混合料，增强材料韧性，对基层服役状态进行评估（FWD模量检测），裂缝较少可选择进行维修并加铺应力吸收层，裂缝较多则建议铣刨重铺或直接击碎改造为级配碎石基层路面，设计时可从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，减小半刚性基层刚度（降低水泥用量等）；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                            case "中":   // 第98种
                                reason1 = "路面破损已非常严重，前期缺少及时的预防性与修复性养护，基层等隐蔽层可能也出现了损伤；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对路面进行整体性修复，可参照新建路面标准重新设计结构和材料，对面层进行全厚度铣刨重铺，面层材料应选择抗裂性能强的沥青混合料，增强材料韧性，对基层服役状态进行评估（FWD模量检测），裂缝较少可选择进行维修并加铺应力吸收层，裂缝较多则建议铣刨重铺或直接击碎改造为级配碎石基层路面，设计时可从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，减小半刚性基层刚度（降低水泥用量等）；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":   // 第99种
                                reason1 = "路面破损已非常严重，前期缺少及时的预防性与修复性养护，基层等隐蔽层可能也出现了损伤；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对路面进行整体性修复，可参照新建路面标准重新设计结构和材料，对面层进行全厚度铣刨重铺，面层材料应选择抗裂性能强的沥青混合料，增强材料韧性，对基层服役状态进行评估（FWD模量检测），裂缝较少可选择进行维修并加铺应力吸收层，裂缝较多则建议铣刨重铺或直接击碎改造为级配碎石基层路面，设计时可从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，减小半刚性基层刚度（降低水泥用量等）；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                        }

                    } else if ((junlie_grade.equals("优") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("良") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("优")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("良"))) {

                        switch (chezhe_grade) {
                            case "优":
                            case "良":   // 第100种
                                reason1 = "路面破损已非常严重，前期缺少及时的预防性与修复性养护，基层等隐蔽层可能也出现了损伤；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对路面进行整体性修复，可参照新建路面标准重新设计结构和材料，对面层进行全厚度铣刨重铺，面层材料应选择抗裂性能强的沥青混合料，增强材料韧性，对基层服役状态进行评估（FWD模量检测），裂缝较少可选择进行维修并加铺应力吸收层，裂缝较多则建议铣刨重铺或直接击碎改造为级配碎石基层路面，设计时可从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，减小半刚性基层刚度（降低水泥用量等）；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 2;
                                break;
                            case "中":   // 第101种
                                reason1 = "路面破损已非常严重，前期缺少及时的预防性与修复性养护，基层等隐蔽层可能也出现了损伤；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对路面进行整体性修复，可参照新建路面标准重新设计结构和材料，对面层进行全厚度铣刨重铺，面层材料应选择抗裂性能强的沥青混合料，增强材料韧性，对基层服役状态进行评估（FWD模量检测），裂缝较少可选择进行维修并加铺应力吸收层，裂缝较多则建议铣刨重铺或直接击碎改造为级配碎石基层路面，设计时可从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，减小半刚性基层刚度（降低水泥用量等）；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":   // 第102种
                                reason1 = "路面破损已非常严重，前期缺少及时的预防性与修复性养护，基层等隐蔽层可能也出现了损伤；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "对路面进行整体性修复，可参照新建路面标准重新设计结构和材料，对面层进行全厚度铣刨重铺，面层材料应选择抗裂性能强的沥青混合料，增强材料韧性，对基层服役状态进行评估（FWD模量检测），裂缝较少可选择进行维修并加铺应力吸收层，裂缝较多则建议铣刨重铺或直接击碎改造为级配碎石基层路面，设计时可从结构和材料两方面同时改进，中下面层采用低标号沥青混合料提升抗车辙性能，面层采用高性能改性沥青抵抗环境作用，减小半刚性基层刚度（降低水泥用量等）；在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                        }
                    } else if ((junlie_grade.equals("良") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("良")) ||
                            (junlie_grade.equals("中") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("中"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":  // 第103种
                                reason1 = "路面进行服役中后期，并且前期缺少适宜的预防性养护，路面在多种因素的作用下已产生不可逆的结构损伤，基层等隐蔽层可能也出现了损伤，均反射到表面；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "更换面层，铣刨重铺，检查基层服役状态，可选择进行结构补强或击碎改为级配碎石沥青路面，再次施工时要保证施工压实度，可从结构和材料两方面同时优化设计并降低成本，减薄半刚性基层厚度并减小其刚度，及时采取预防性养护措施维持和延长道路使用寿命。在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                            case "中":  // 第104种
                                reason1 = "路面进行服役中后期，并且前期缺少适宜的预防性养护，路面在多种因素的作用下已产生不可逆的结构损伤，基层等隐蔽层可能也出现了损伤，均反射到表面；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "更换面层，铣刨重铺，检查基层服役状态，可选择进行结构补强或击碎改为级配碎石沥青路面，再次施工时要保证施工压实度，可从结构和材料两方面同时优化设计并降低成本，减薄半刚性基层厚度并减小其刚度，及时采取预防性养护措施维持和延长道路使用寿命。在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":  // 第105种
                                reason1 = "路面进行服役中后期，并且前期缺少适宜的预防性养护，路面在多种因素的作用下已产生不可逆的结构损伤，基层等隐蔽层可能也出现了损伤，均反射到表面；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "更换面层，铣刨重铺，检查基层服役状态，可选择进行结构补强或击碎改为级配碎石沥青路面，再次施工时要保证施工压实度，可从结构和材料两方面同时优化设计并降低成本，减薄半刚性基层厚度并减小其刚度，及时采取预防性养护措施维持和延长道路使用寿命。在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                        }

                    } else if ((junlie_grade.equals("中") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("中")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("次") && kuailie_grade.equals("差")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("次")) ||
                            (junlie_grade.equals("差") && kuailie_grade.equals("差"))) {
                        switch (chezhe_grade) {
                            case "优":
                            case "良":  // 第106种
                                reason1 = "路面进行服役中后期，并且前期缺少适宜的预防性养护，路面在多种因素的作用下已产生不可逆的结构损伤，基层等隐蔽层可能也出现了损伤，均反射到表面；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "更换面层，铣刨重铺，检查基层服役状态，可选择进行结构补强或击碎改为级配碎石沥青路面，再次施工时要保证施工压实度，可从结构和材料两方面同时优化设计并降低成本，减薄半刚性基层厚度并减小其刚度，及时采取预防性养护措施维持和延长道路使用寿命。在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                            case "中":  // 第107种
                                reason1 = "路面进行服役中后期，并且前期缺少适宜的预防性养护，路面在多种因素的作用下已产生不可逆的结构损伤，基层等隐蔽层可能也出现了损伤，均反射到表面；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "更换面层，铣刨重铺，检查基层服役状态，可选择进行结构补强或击碎改为级配碎石沥青路面，再次施工时要保证施工压实度，可从结构和材料两方面同时优化设计并降低成本，减薄半刚性基层厚度并减小其刚度，及时采取预防性养护措施维持和延长道路使用寿命。在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                            case "次":
                            case "差":  // 第108种
                                reason1 = "路面进行服役中后期，并且前期缺少适宜的预防性养护，路面在多种因素的作用下已产生不可逆的结构损伤，基层等隐蔽层可能也出现了损伤，均反射到表面；特别需要注意路堤区域是否存在大的月牙形纵缝（方向指向路堤侧），可能存在土基滑坡风险；";
                                solution1 = "更换面层，铣刨重铺，检查基层服役状态，可选择进行结构补强或击碎改为级配碎石沥青路面，再次施工时要保证施工压实度，可从结构和材料两方面同时优化设计并降低成本，减薄半刚性基层厚度并减小其刚度，及时采取预防性养护措施维持和延长道路使用寿命。在滑坡风险高的路堤区域，提前设置发光标线或地面显示屏提醒来车，减少该区域车辆通行。";
                                xiufu_grade = 3;
                                break;
                        }

                    }
                    break;
            }
        }
        String budingmianji_grade = getGrade(results.get("补丁面积"));
        String reason2 = "";
        String lubiaowanchen_grade = getGrade(results.get("路表弯沉"));
        String reason3 = "";
        switch (xiufu_grade) {
            case 1:
                if (budingmianji_grade.equals("优") || budingmianji_grade.equals("良")) {
                    reason2 = "路表形貌良好，该路段此前破损不严重或经历过整体性维修养护，";
                    switch (lubiaowanchen_grade) {
                        case "次":
                        case "差":
                            reason3 = "路表弯沉很大代表结构可能出现非正常的软弱或破碎，应进行进一步深入调查。";
                            break;
                        case "优":
                        case "良":
                            reason3 = "";
                            break;
                        case "中":
                            reason3 = "路表弯沉水平表明路段结构强度尚可，但需要加强路段监控，结构抗力可能会迅速下降而出现损坏。";
                            break;
                    }
                } else if (budingmianji_grade.equals("中") || budingmianji_grade.equals("次") || budingmianji_grade.equals("差")) {
                    reason2 = "该路段此前已经过表面维修，结构内部可能存在隐藏损坏，";
                    switch (lubiaowanchen_grade) {
                        case "次":
                        case "差":
                            reason3 = "为增强道路整体抗力并恢复路表形貌，建议提升道路养护水平，进行整体性维修，或进行中修或预防性养护伺机等待大修。";
                            xiufu_grade = xiufu_grade + 1;
                            break;
                        case "优":
                        case "良":
                            reason3 = "路表弯沉水平表明路段结构抗力良好，无需立即进行结构补强。";
                            break;
                        case "中":
                            reason3 = "路表弯沉水平表明路段结构强度尚可，但需适当提高修补质量。";
                            break;
                    }
                }
                break;
            case 2:
                switch (budingmianji_grade) {
                    case "优":
                    case "良":
                        reason2 = "路表形貌良好，该路段此前破损不严重或经历过整体性维修养护，";
                        switch (lubiaowanchen_grade) {
                            case "次":
                            case "差":
                                reason3 = "但路表弯沉过大，结构内部存在隐蔽性破损，影响整体抗力，需进行检测复核（钻芯取样验证、FWD结构层模量反算等）。";
                                break;
                            case "优":
                            case "良":
                                reason3 = "结构总体强度尚可。";
                                break;
                            case "中":
                                reason3 = "整体结构强度有所下降，应对结构进行恢复或适当补强。";
                                break;
                        }
                        break;
                    case "中":
                        reason2 = "路段前期开展过表面修复，";
                        switch (lubiaowanchen_grade) {
                            case "次":
                            case "差":
                                reason3 = "但结构总体强度较弱，内部破损未能被及时修复，可能会出现路面性能快速下降，为延长道路全周期寿命，应开展较高质量的养护措施。";
                                xiufu_grade = xiufu_grade + 1;
                                break;
                            case "优":
                            case "良":
                                reason3 = "无需对结构进行补强，可考虑采取整体修复措施恢复路表形貌，延长服役期。";
                                break;
                            case "中":
                                reason3 = "形貌和强度均受损，后期可能出现结构整体性能下降，应及时对结构进行补强，提高养护质量。";
                                break;
                        }
                        break;
                    case "次":
                    case "差":
                        reason2 = "路段前期表面受损严重，过多的修补影响了面层的整体性，";
                        switch (lubiaowanchen_grade) {
                            case "次":
                            case "差":
                                reason3 = "且结构强度不足，应进行整体性修复，确认隐蔽层质量。";
                                xiufu_grade = xiufu_grade + 1;
                                break;
                            case "优":
                            case "良":
                                reason3 = "但结构整体强度尚可，可能是半刚性基层强度过高或面层材料强度与厚度不足，导致面层剪应力和拉应力过大而经常损坏。";
                                break;
                            case "中":
                                reason3 = "形貌受损影响行驶质量，结构强度不足，应加强修复质量，及时延缓或预防性能快速衰减。";
                                break;
                        }
                        break;
                }
                break;
            case 3:
                reason2 = "";
                reason3 = "";
                break;

            default:
                // 可选：处理其他情况
                reason2 = "";
                reason3 = "";
                break;
        }
        String chenxian_grade = getGrade(results.get("沉陷"));
        String reason4 = "";
        String solution2 = "";
        if (chenxian_grade.equals("优") || chenxian_grade.equals("良")) {
            reason4 = "";
            solution2 = "";
        } else if (chenxian_grade.equals("中") || chenxian_grade.equals("次") || chenxian_grade.equals("差")) {
            reason4 = "沉陷的起因主要在于路基，由于土基的后继沉降或压实不足造成的不均匀沉降往往引起路面的沉陷，在高填方路段、桥头、穿越暗浜或喀斯特地形时多有发生，集中性大面积的表面沉陷可能出现突然塌陷。";
            solution2 = "对集中沉陷区域进行安全排查，公路上的沉陷一般面积相对较大、起伏相对平缓，而形状较为规则、深度较大的沉陷可能是地下水或地下管道坍塌所致。";
        } else {
            // 可选：处理其他未知情况
            reason4 = "";
            solution2 = "";
        }
        String kengcao_grade = getGrade(results.get("坑槽"));
        String reason5 = "";
        String solution3 = "";
        String songsandiaoli_grade = getGrade(results.get("松散掉粒"));
        if (kengcao_grade.equals("优") || kengcao_grade.equals("良")) {
            switch (songsandiaoli_grade) {
                case "优":
                case "良":
                    reason5 = "";
                    solution3 = "";
                    break;
                case "中":
                    reason5 = "沥青与集料的黏附性下降，集料逐渐松垮，若放任不管将导致整条路支离破碎。";
                    solution3 = "对路段施行封层养护，防止松散进一步扩展。";
                    break;
                case "次":
                case "差":
                    reason5 = "随着环境的老化作用以及车辆轮胎的不断磨损，沥青与集料的黏附性不足，在局部松散处可能会迅速出现大小不一的坑洞。";
                    solution3 = "对于当前的松散坑洞状况，应对面层进行部分或全厚度铣刨重铺。";
                    break;
                default:
                    reason5 = "";
                    solution3 = "";
                    break;
            }
        } else if (kengcao_grade.equals("中") || kengcao_grade.equals("次") || kengcao_grade.equals("差")) {
            if (songsandiaoli_grade.equals("优") || songsandiaoli_grade.equals("良")) {
                reason5 = "沥青层间粘结不足，在重车的碾压和快车轮胎真空区作用下形成了坑洞。";
                solution3 = "坑槽严重影响行驶安全和舒适度，维修时应采用抗剥落抗水损的材料进行修补，增强新旧沥青的融合粘结。";
            } else if (songsandiaoli_grade.equals("中") || songsandiaoli_grade.equals("次") || songsandiaoli_grade.equals("差")) {
                reason5 = "沥青与集料的黏附性不足，松散的集料颗粒逐渐流失则形成坑洞";
                solution3 = "坑槽严重影响行驶安全和舒适度，维修时应采用抗剥落抗水损的材料进行修补，若坑槽面积和数量较大，该路段可能已出现整体的松散病害，应重新铺筑面层。";
            } else {
                reason5 = "";
                solution3 = "";
            }
        } else {
            reason5 = "";
            solution3 = "";
        }
        // TODO: 2025/9/17
        res.setStructuralRepair(solution1 + solution2 + solution3);
        String fanyou_grade = getGrade(results.get("泛油"));
        String reason6 = "";
        String solution4 = "";
        //非结构性损坏分析
        switch (fanyou_grade) {
            case "优":
                reason6 = "";
                solution4 = "";
                break;
            case "良":
                reason6 = "若在轮迹带出现小的油斑，可能发生了下部沥青向上迁移的现象。";
                solution4 = "持续观察泛油情况。";
                break;
            case "中":
                reason6 = "若泛油仅出现在夏季高温天气，则基本是混合料设计空隙率过小或表层沥青用量过多；若轮迹带出现点状油斑或连续的带状泛油，可能存在下部沥青向上迁移的现象，可能引发下部沥青量不足导致松散的情况。";
                solution4 = "根据道路等级和实际泛油情况，对路段进行封层等表层处理，有条件可进一步检查内部沥青层实际剩余油量和松散情况。";
                break;
            case "次":
            case "差":
                reason6 = "泛油程度较严重，轮迹带区域的点状油斑和带状泛油可能来源于下层沥青的向上迁移，由此将会导致下层沥青混合料出现内部松散引发更多病害和结构抗力下降；沥青混合料设计标准较低、压实不足、拌合摊铺过程中离析等都会造成泛油；";
                solution4 = "针对泛油情况，可能引起表面抗滑性能不足以及内部松散，应通过钻芯查看内部沥青混合料是否满足要求，若已发生松散病害，应对沥青层进行铣刨重铺；若内部结构完好，则直接进行封层或表面处理。";
                break;
            default:
                // 可选：处理未知等级
                reason6 = "";
                solution4 = "";
                break;
        }
        //波浪拥包严重区域可能存在不良的道路空间封闭（公路）设置警示牌（电子标线或电子显示屏）
        String bolangyongbao_grade = getGrade(results.get("波浪拥包"));
        String reason7 = "";
        String solution5 = "";
        switch (bolangyongbao_grade) {
            case "优":
            case "良":
                reason7 = "";
                solution5 = "";
                break;
            case "中":
                reason7 = "局部的波浪拥包一般来源于车速频繁变化导致路面承受较大的水平剪力，在沥青混合料高温稳定性和抗变形能力不足时即产生推挤变形；若出现大量等距、范围较大的波浪，可能是路面内部基层（以及面层）在温度的作用下出现了翘曲拱胀，导致面层被迫变形；";
                solution5 = "针对局部的波浪拥包可进行铣刨重铺或就地热再生，对于公路上导致车速频繁变化的区域，可能存在道路空间封闭不良，需根据情况设置电子标线或电子显示屏对往来车辆进行提醒警示。";
                break;
            case "次":
            case "差":
                reason7 = "局部的波浪拥包一般来源于车速频繁变化导致路面承受较大的水平剪力，在沥青混合料高温稳定性和抗变形能力不足时即产生推挤变形；若出现大量等距、范围较大的波浪，可能是路面内部基层（以及面层）在温度的作用下出现了翘曲拱胀，导致面层被迫变形；";
                solution5 = "大面积的波浪拥包须对面层进行整体铣刨重铺，检查基层是否产生拱胀等变形破坏，若产生，可考虑将半刚性基层部分破碎改为柔性碎石基层，适当增加沥青面层厚度，或采用高温稳定性较好的沥青混合料。此外，对于应水平剪应力导致的波浪拥抱区域，可能存在道路空间封闭不良，需根据情况设置电子标线或电子显示屏对往来车辆进行提醒警示。";
                break;
            default:
                // 可选：处理未知等级
                reason7 = "";
                solution5 = "";
                break;
        }
        String hengxianglixishu_grade = getGrade(results.get("横向力系数"));
        String reason8 = "";
        String solution6 = "";
        String gouzaoshendu_grade = getGrade(results.get("构造深度"));
        switch (hengxianglixishu_grade) {
            case "优":
                switch (gouzaoshendu_grade) {
                    case "优":
                        reason8 = "";
                        solution6 = "";
                        break;
                    case "良":
                        reason8 = "路表抗滑略有下降；";
                        solution6 = "可酌情进行含砂雾封层对路表抗滑能力保持和提高。";
                        break;
                    case "中":
                        reason8 = "路表抗滑性能显著影响高速行车安全，当前抗滑性能已不足，需及时改善；";
                        solution6 = "可采取微表处或封层（碎石封层、纤维封层或复合封层）改善路表抗滑。";
                        break;
                    case "次":
                    case "差":
                        reason8 = "抗滑性能已严重不足，危及高速行车安全，同时带来较大噪声，亟需恢复表面磨耗层功能特性。";
                        solution6 = "针对抗滑不足，应采取功能性薄层罩面，注意提升新铺层与下卧层的粘结质量，可撒布粘层油并搭配采用即热式摊铺工艺。";
                        break;
                }
                break;
            case "良":
                switch (gouzaoshendu_grade) {
                    case "优":
                    case "良":
                        reason8 = "路表抗滑略有下降；";
                        solution6 = "可酌情进行含砂雾封层对路表抗滑能力保持和提高。";
                        break;
                    case "中":
                        reason8 = "路表抗滑性能显著影响高速行车安全，当前抗滑性能已不足，需及时改善；";
                        solution6 = "可采取微表处或封层（碎石封层、纤维封层或复合封层）改善路表抗滑。";
                        break;
                    case "次":
                    case "差":
                        reason8 = "抗滑性能已严重不足，危及高速行车安全，同时带来较大噪声，亟需恢复表面磨耗层功能特性。";
                        solution6 = "针对抗滑不足，应采取功能性薄层罩面，注意提升新铺层与下卧层的粘结质量，可撒布粘层油并搭配采用即热式摊铺工艺。";
                        break;
                }
                break;
            case "中":
                if (gouzaoshendu_grade.equals("优") || gouzaoshendu_grade.equals("良") || gouzaoshendu_grade.equals("中")) {
                    reason8 = "路表抗滑性能显著影响高速行车安全，当前抗滑性能已不足，需及时改善；";
                    solution6 = "可采取微表处或封层（碎石封层、纤维封层或复合封层）改善路表抗滑。";
                } else if (gouzaoshendu_grade.equals("次") || gouzaoshendu_grade.equals("差")) {
                    reason8 = "抗滑性能已严重不足，危及高速行车安全，同时带来较大噪声，亟需恢复表面磨耗层功能特性。";
                    solution6 = "针对抗滑不足，应采取功能性薄层罩面，注意提升新铺层与下卧层的粘结质量，可撒布粘层油并搭配采用即热式摊铺工艺。";
                }
                break;
            case "次":
            case "差":
                reason8 = "抗滑性能已严重不足，危及高速行车安全，同时带来较大噪声，亟需恢复表面磨耗层功能特性。";
                solution6 = "针对抗滑不足，应采取功能性薄层罩面，注意提升新铺层与下卧层的粘结质量，可撒布粘层油并搭配采用即热式摊铺工艺。";
                break;
            default:
                // 可选处理未知等级
                reason8 = "";
                solution6 = "";
                break;
        }
        String structure_reason = "材料及表面性损坏上：" + reason6 + reason7 + reason8;
        res.setDamageCause("结构性损坏上：" + reason1 + reason2 + reason3 + reason4 + reason5 + structure_reason);
        res.setSurfaceRepair(solution4 + solution5 + solution6);

        //具体修复建议
// 1. 裂缝处理方案
        String liefeng_solution = "（1）裂缝：深度较浅的裂缝可直接用密封胶进行灌缝，并在其基础上采用热粘式贴缝胶或自粘式贴缝胶进行加固；" +
                "较深较宽的裂缝应进行开槽带状挖补；重度局部的块裂、龟裂则应按照坑槽进行修补，施工时注意新旧沥青混合料的粘结和路表的平整。";

// 2. 车辙处理方案
        String chezhe_solution1 = "（2）车辙：局部的车辙可采用微表处填充，或按照坑槽处治；较大范围的车辙可采用热拌沥青混合料、温拌沥青混合料、高模量沥青混合料或其他功能性罩面材料直接填充；";
        double chezhe = in.chezhe;
        String chezhe_solution2;
        if (chezhe < 15) {
            chezhe_solution2 = "本路段车辙深度较小，对于单项修复，推荐直接填充。";
        } else if (chezhe < 30) {
            chezhe_solution2 = "对于本路段车辙的单项修复，推荐采用就地热再生或部分厚度铣刨重铺，也可以选择直接填充。";
        } else {
            chezhe_solution2 = "对于本路段车辙的单项修复，推荐进行部分或全厚铣刨重铺，也可选择就地热再生，不推荐直接填充。";
        }
        String chezhe_solution = chezhe_solution1 + chezhe_solution2;

// 3. 沉陷处理方案
        String chenxian_solution = "（3）沉陷：因基层局部强度不足或松散造成的路面沉陷，应铣刨或挖除沥青层，处理好基层后再重铺面层；" +
                "因路基不均匀沉降引起的路面沉陷，若略有下沉、无破损或仅有少量轻微裂缝时，可在沉陷部位喷洒黏层沥青，用沥青混合料将沉陷部分填补、压实、整平，若出现较大范围的不均匀下沉时，可对沉陷路段两端衔接部位各十米范围内分层、分台阶铣刨沥青面层，喷洒黏层沥青，侧壁涂覆乳化沥青，分层铺筑。";

// 4. 坑槽处理方案
        String kengcao_solution = "（4）坑槽：路段中较小面积的坑槽可用冷补料进行随时修补，较大面积的坑槽则推荐热料热补的方式，" +
                "适当拓宽切割坑槽范围，使新旧接触面平整便于操作；当坑槽范围较密时，可采用就地热再生。";

// 5. 松散掉粒处理方案
        String songsan_solution = "（5）松散掉粒：由施工不良造成的，先清扫浮料，喷洒封层油，撒布碎石或粗砂，用轻型压路机压实，严重程度较大的则采取部分厚度铣刨重铺或就地热再生处治；" +
                "由沥青老化造成的，程度轻的建议采取封层处治，程度重则铣刨重铺或就地再生；" +
                "由沥青与酸性石料黏附性不良造成的，需要在重铺时更换石料，或对石料进行抗剥离措施处理。";

// 6. 泛油处理方案
        String fanyou_solution = "（6）泛油：对于传统泛油可撒布碎石或粗砂，用压路机或行车碾压，泛油程度较严重时可采取碎石封层、就地再生、薄层罩面等重建表面磨耗层；" +
                "对于新型沥青迁移型泛油，则需钻芯检验下层沥青是否出现松散，进而决定铣刨重铺厚度。";
        String fengceng_solution = "";
        //与 pci rqi rdi 有关
        double minIndex = Math.min(res.getPCI(), Math.min(res.getRQI(), res.getRDI()));
        switch (in.getRoadType()) {
            case "高速公路":
                if (minIndex >= 90) {
                    fengceng_solution = "本路段应用封层时，推荐选择含砂雾封层，也可采用微表处或复合封层恢复路表性能。";
                } else if (minIndex >= 85) {
                    fengceng_solution = "本路段应用封层时，推荐采用微表处，也可采用复合封层，提升路表性能。";
                } else if (minIndex >= 80) {
                    fengceng_solution = "本路段应用封层时，推荐采用复合封层提升路表性能。";
                } else {
                    fengceng_solution = "不推荐采用封层处理该路段病害。";
                }
                break;
            case "一级公路":
                if (minIndex >= 88) {
                    fengceng_solution = "本路段应用封层时，推荐选择含砂雾封层，也可采用微表处或复合封层恢复路表性能，条件有限时也可选择碎石封层和纤维封层。";
                } else if (minIndex >= 80) {
                    fengceng_solution = "本路段应用封层时，推荐采用微表处，也可采用复合封层，提升路表性能，条件有限时也可选择碎石封层和纤维封层。";
                } else if (minIndex >= 75) {
                    fengceng_solution = "本路段应用封层时，推荐采用复合封层提升路表性能，条件有限时也可选择碎石封层和纤维封层。";
                } else {
                    fengceng_solution = "不推荐采用封层处理该路段病害。";
                }
                break;

            case "二级公路":
                if (minIndex >= 88) {
                    fengceng_solution = "本路段应用封层时，推荐选择含砂雾封层保持路表性能，也可采用稀浆封层、微表处、碎石封层、纤维封层和复合封层等方式。";
                } else if (minIndex >= 85) {
                    fengceng_solution = "本路段应用封层时，推荐采用稀浆封层恢复路表性能，也可采用微表处、碎石封层、纤维封层和复合封层等方式。";
                } else if (minIndex >= 80) {
                    fengceng_solution = "本路段应用封层时，推荐采用微表处、碎石封层或纤维封层恢复路表性能，也可采用复合封层等方式。";
                } else if (minIndex >= 75) {
                    fengceng_solution = "本路段应用封层时，推荐采用复合封层恢复路表性能。";
                } else {
                    fengceng_solution = "不推荐采用封层处理该路段病害。";
                }
                break;

            case "三级公路":
            case "四级公路":
                if (minIndex >= 85) {
                    fengceng_solution = "本路段应用封层时，推荐采用含砂雾封层保持并提高路表性能，也可采用稀浆封层、碎石封层、纤维封层和复合封层，微表处从经济技术角度也可作为备选方案。";
                } else if (minIndex >= 80) {
                    fengceng_solution = "本路段应用封层时，推荐采用稀浆封层提升表面质量，也可采用碎石封层、纤维封层和复合封层，微表处从经济技术角度也可作为备选方案。";
                } else if (minIndex >= 75) {
                    fengceng_solution = "本路段应用封层时，推荐采用碎石封层或纤维封层提升路表性能，也可采用纤维封层。";
                } else if (minIndex >= 70) {
                    fengceng_solution = "本路段应用封层时，推荐采用纤维封层恢复路表性能。";
                } else {
                    fengceng_solution = "不推荐采用封层处理该路段病害。";
                }
                break;
        }
        String zhaomian_solution = "";
        double minPCI_RQI = Math.min(res.getPCI(), res.getRQI());
        switch (in.getRoadType()) {
            case "高速公路":
                if (minPCI_RQI >= 85 && res.getRDI() > 80) {
                    zhaomian_solution = "当前路段应用罩面时，推荐采用超薄罩面，厚度不大于1.5cm，最宜使用热拌沥青混凝土，也可采用温拌或冷拌料进行铺筑，铺筑前在原路面表面喷洒一层改性乳化沥青黏层，可采用同步即时加热工艺节省黏层沥青用量，提升新旧沥青层整体性。";
                } else if (minPCI_RQI >= 80 && res.getRDI() > 75) {
                    zhaomian_solution = "当前路段应用罩面时，推荐采用薄层罩面，最宜采用热拌沥青混凝土，也可采用温拌和冷拌料铺筑，在实际应用时可与碎石封层或纤维封层进行组合使用，常见的厚度组合有：1.2~1.5cm封层+2.5~3.5cm薄层罩面（适用于交通量大、重型车较多）、0.7~1.2cm封层+2.5~3.0cm薄层罩面（适用于中等交通量）、0.5~0.8cm封层+2.5~3.0cm薄层罩面（适用于交通量少、重型车少），铺筑前在原路面表面喷洒一层改性乳化沥青黏层，可采用同步即时加热工艺节省黏层沥青用量，提升新旧沥青层整体性。";
                } else {
                    zhaomian_solution = "当前路段需进行罩面或铣刨重铺时，宜采用热拌或温拌沥青混凝土进行铺筑，可根据实际情况设计碎石封层或纤维封层+罩面结构组合，常见组合有：1.2~1.5cm封层+4.0~5.5cm罩面（适用于交通量大、重型车较多）、0.7~1.2cm封层+4.0~5.0cm罩面（适用于中等交通量）、0.5~0.8cm封层+4.0~5.0cm罩面（适用于交通量小、重型车少），铺筑前在原路面表面喷洒一层改性乳化沥青黏层，可采用同步即时加热工艺节省黏层沥青用量，提升新旧沥青层整体性。";
                }
                break;
            case "一级公路":
            case "二级公路":
                if (minPCI_RQI >= 80 && res.getRDI() > 75) {
                    zhaomian_solution = "当前路段应用罩面时，推荐采用超薄罩面，厚度不大于1.5cm，最宜使用热拌沥青混凝土，也可采用温拌或冷拌料进行铺筑，铺筑前在原路面表面喷洒一层改性乳化沥青黏层，可采用同步即时加热工艺节省黏层沥青用量，提升新旧沥青层整体性。";
                } else if (minPCI_RQI >= 75 && res.getRDI() > 70) {
                    zhaomian_solution = "当前路段应用罩面时，推荐采用薄层罩面，最宜采用热拌沥青混凝土，也可采用温拌和冷拌料铺筑，在实际应用时可与碎石封层或纤维封层进行组合使用，常见厚度组合同上。";
                } else {
                    zhaomian_solution = "当前路段需进行罩面或铣刨重铺时，宜采用热拌或温拌沥青混凝土进行铺筑，可根据实际情况设计碎石封层或纤维封层+罩面结构组合，常见组合同上。";
                }
                break;

            case "三级公路":
            case "四级公路":
                if (minPCI_RQI >= 75 && res.getRDI() > 70) {
                    zhaomian_solution = "当前路段应用罩面时，推荐采用超薄罩面，厚度不大于1.5cm，最宜使用热拌沥青混凝土，也可采用温拌或冷拌料进行铺筑，铺筑前喷洒改性乳化沥青黏层，可采用同步即时加热工艺提升新旧沥青层整体性。";
                } else if (minPCI_RQI >= 70 && res.getRDI() > 65) {
                    zhaomian_solution = "当前路段应用罩面时，推荐采用薄层罩面，最宜采用热拌沥青混凝土，也可采用温拌和冷拌料铺筑，实际应用可与碎石封层或纤维封层组合使用。";
                } else {
                    zhaomian_solution = "当前路段需进行罩面或铣刨重铺时，宜采用热拌或温拌沥青混凝土进行铺筑，可根据实际情况设计碎石封层或纤维封层+罩面结构组合。";
                }
                break;
        }
        StringBuilder solution_sum = new StringBuilder();
        String recommendation = "";

        switch (xiufu_grade) {
            case 1:
                switch (in.getRoadType()) {
                    case "高速公路":
                        if (res.getPCI() >= 90) {
                            recommendation = "路况优秀，不需要采取养护维修措施，持续观察路况，表面形貌或抗滑略有下降时可采取简单的封层作为预防性养护，即可长期保持高质量路况。";
                            solution_sum.append(recommendation);
                            solution_sum.append("");
                            solution_sum.append(fengceng_solution);
                        } else if (res.getPCI() >= 80) {
                            recommendation = "本路段总体情况良好，建议采取预防性养护措施提升路表综合性能。";
                            solution_sum.append(recommendation);
                            solution_sum.append("");
                            solution_sum.append(fengceng_solution);
                            solution_sum.append(liefeng_solution);
                            solution_sum.append(chezhe_solution);
                            solution_sum.append(chenxian_solution);
                            solution_sum.append(kengcao_solution);
                            solution_sum.append(songsan_solution);
                            solution_sum.append(fanyou_solution);
                        } else {
                            recommendation = "本路段综合评分较低，应立即进行养护或维修工程，对特定病害进行专项修复提升，维修后表面宜采取封层或罩面。";
                            solution_sum.append(recommendation);
                            solution_sum.append("");
                            solution_sum.append(fengceng_solution);
                            solution_sum.append("");
                            solution_sum.append(zhaomian_solution);
                            solution_sum.append("");
                            solution_sum.append(liefeng_solution);
                            solution_sum.append(chezhe_solution);
                            solution_sum.append(chenxian_solution);
                            solution_sum.append(kengcao_solution);
                            solution_sum.append(songsan_solution);
                            solution_sum.append(fanyou_solution);
                        }
                        break;

                    case "一级公路":
                    case "二级公路":
                        if (res.getPCI() >= 85) {
                            recommendation = "路况优秀，不需要采取养护维修措施，持续观察路况，表面形貌或抗滑略有下降时可采取简单的封层作为预防性养护，即可长期保持高质量路况。";
                            solution_sum.append(recommendation);
                            solution_sum.append("");
                            solution_sum.append(fengceng_solution);
                        } else if (res.getPCI() >= 75) {
                            recommendation = "本路段总体情况良好，建议采取预防性养护措施提升路表综合性能。";
                            solution_sum.append(recommendation);
                            solution_sum.append("");
                            solution_sum.append(fengceng_solution);
                            solution_sum.append(liefeng_solution);
                            solution_sum.append(chezhe_solution);
                            solution_sum.append(chenxian_solution);
                            solution_sum.append(kengcao_solution);
                            solution_sum.append(songsan_solution);
                            solution_sum.append(fanyou_solution);
                        } else {
                            recommendation = "本路段综合评分较低，应立即进行养护或维修工程，对特定病害进行专项修复提升，维修后表面宜采取封层或罩面。";
                            solution_sum.append(recommendation);
                            solution_sum.append("");
                            solution_sum.append(fengceng_solution);
                            solution_sum.append("");
                            solution_sum.append(zhaomian_solution);
                            solution_sum.append("");
                            solution_sum.append(liefeng_solution);
                            solution_sum.append(chezhe_solution);
                            solution_sum.append(chenxian_solution);
                            solution_sum.append(kengcao_solution);
                            solution_sum.append(songsan_solution);
                            solution_sum.append(fanyou_solution);
                        }
                        break;

                    case "三级公路":
                    case "四级公路":
                        if (res.getPCI() >= 80) {
                            recommendation = "路况优秀，不需要采取养护维修措施，持续观察路况，表面形貌或抗滑略有下降时可采取简单的封层作为预防性养护，即可长期保持高质量路况。";
                            solution_sum.append(recommendation);
                            solution_sum.append("");
                            solution_sum.append(fengceng_solution);
                        } else if (res.getPCI() >= 70) {
                            recommendation = "本路段总体情况良好，建议采取预防性养护措施提升路表综合性能。";
                            solution_sum.append(recommendation);
                            solution_sum.append("");
                            solution_sum.append(fengceng_solution);
                            solution_sum.append(liefeng_solution);
                            solution_sum.append(chezhe_solution);
                            solution_sum.append(chenxian_solution);
                            solution_sum.append(kengcao_solution);
                            solution_sum.append(songsan_solution);
                            solution_sum.append(fanyou_solution);
                        } else {
                            recommendation = "本路段综合评分较低，应立即进行养护工程，对特定病害进行专项修复提升，维修后表面宜采取封层或罩面。";
                            solution_sum.append(recommendation);
                            solution_sum.append("");
                            solution_sum.append(fengceng_solution);
                            solution_sum.append("");
                            solution_sum.append(zhaomian_solution);
                            solution_sum.append("");
                            solution_sum.append(liefeng_solution);
                            solution_sum.append(chezhe_solution);
                            solution_sum.append(chenxian_solution);
                            solution_sum.append(kengcao_solution);
                            solution_sum.append(songsan_solution);
                            solution_sum.append(fanyou_solution);
                        }
                        break;
                }
                break;

            case 2:
                recommendation = "本路段应及时开展修复养护，防止路面性能进一步衰减，及时采取措施可降低全寿命周期养护成本，建议对道路各项病害进行较高质量修复，铣刨重铺罩面等大中型维修方式可同时修复多类病害，最终维修决策需综合考虑各分项修复措施、效果及成本。";
                solution_sum.append(recommendation);
                solution_sum.append("");
                solution_sum.append(fengceng_solution);
                solution_sum.append("");
                solution_sum.append(zhaomian_solution);
                solution_sum.append("");
                solution_sum.append(liefeng_solution);
                solution_sum.append(chezhe_solution);
                solution_sum.append(chenxian_solution);
                solution_sum.append(kengcao_solution);
                solution_sum.append(songsan_solution);
                solution_sum.append(fanyou_solution);
                break;

            case 3:
                recommendation = "本路段状况不佳，应及时开展大中型维修，铣刨重铺罩面等大中型维修方式可同时修复多类病害，在结构补强时需合理利用原有结构（完好或部分完好的基层可作为底基层，损坏的半刚性基层可破碎作为碎石基层），综合刚度协调原理，使整体结构受力均匀延长使用寿命。最终维修决策需综合考虑各分项修复措施、效果及成本。当前路况下还可采取简单的预防性养护措施（如薄层罩面），短暂维持使用水平，保持沥青路面基本通行要求，等待路网级整体大修。";
                solution_sum.append(recommendation);
                solution_sum.append("");
                solution_sum.append(fengceng_solution);
                solution_sum.append("");
                solution_sum.append(zhaomian_solution);
                solution_sum.append("");
                solution_sum.append(liefeng_solution);
                solution_sum.append(chezhe_solution);
                solution_sum.append(chenxian_solution);
                solution_sum.append(kengcao_solution);
                solution_sum.append(songsan_solution);
                solution_sum.append(fanyou_solution);
                break;
        }
        res.setSpecificRepair(solution_sum.toString());
    }

    private String getGrade(DiseaseResult r) {
        return r == null ? "" : r.grade;
    }
}