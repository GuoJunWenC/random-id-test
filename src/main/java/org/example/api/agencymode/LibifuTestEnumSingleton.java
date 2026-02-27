package org.example.api.agencymode;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public enum LibifuTestEnumSingleton {
    INSTANCE;
    private final Logger log = LoggerFactory.getLogger(LibifuTestEnumSingleton.class); // 枚举构造器（默认私有，无需显式声明）

    LibifuTestEnumSingleton() {
        log.info("LibifuTestEnumSingleton 实例初始化完成");
    }

    // 业务方法示例
    public void doBusiness() {
        log.info("枚举单例（LibifuTestEnumSingleton）执行业务逻辑");
    }
}
