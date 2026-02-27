package org.example.api.duijiangji;

import java.time.Instant;

public class Main {
    public static void main(String[] args) {
        // 配置参数
        String apiKey = "kkd9uh5vs9pcfhff";
        String apiSecret = "725gg5c4fxm5axhzwcbx8kez8ie0d5c6";
        String model = "platform";
        String packageName = "api";
        String imei = "1002360001";
        long currentSecond = Instant.now().getEpochSecond();
        // 创建生成器实例
        McxApiTokenGenerator generator = new McxApiTokenGenerator(
            apiKey, apiSecret, model, packageName, imei);
        
        // 生成 Token（自动使用当前时间戳）
        String token = generator.generateToken();
        System.out.println("Auto-generated token: \n" + token);

        // 使用指定时间戳生成（用于测试）
        long testTimestamp = 1568366992L;
        String testToken = generator.generateToken(testTimestamp);
        System.out.println("\nTest token: \n" + testToken);
    }
}