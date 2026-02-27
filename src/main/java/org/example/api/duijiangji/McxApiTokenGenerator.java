package org.example.api.duijiangji;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

/**
 * McxApiToken 生成器
 */
public class McxApiTokenGenerator {
    private final String apiKey;
    private final String apiSecret;
    private final String model;
    private final String packageName;
    private final String imei;

    /**
     * 构造函数
     * 
     * @param apiKey      厂商 API Key
     * @param apiSecret   厂商 API Secret
     * @param model       设备型号（服务端填"platform"）
     * @param packageName 包名（服务端填"api"）
     * @param imei        设备唯一标识（服务端填账号）
     */
    public McxApiTokenGenerator(String apiKey, String apiSecret, String model, 
                               String packageName, String imei) {
        validateParameters(apiKey, apiSecret, model, packageName, imei);
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.model = model;
        this.packageName = packageName;
        this.imei = imei;
    }

    private void validateParameters(String... params) {
        for (String param : params) {
            if (param == null || param.isEmpty()) {
                throw new IllegalArgumentException("All parameters must be non-empty");
            }
        }
    }

    /**
     * 生成完整的 Mcx-Api-Token
     */
    public String generateToken() {
        long timestamp = System.currentTimeMillis() / 1000;
        return generateToken(timestamp);
    }

    /**
     * 生成指定时间戳的 Mcx-Api-Token（用于测试）
     */
    public String generateToken(long timestamp) {
        String payloadJson = buildPayloadJson(timestamp);
        String encodedPayload = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));
        String signature = calculateSignature(encodedPayload);
        return encodedPayload + "." + signature;
    }

    /**
     * 构建 Payload JSON
     */
    private String buildPayloadJson(long timestamp) {
        //! 此处为了保持demo简洁未引入json处理库,实际项目中请按需引入合适的json处理库以保证json格式正确且防止json注入
        return String.format(
            "{\"api_key\":\"%s\",\"model\":\"%s\",\"package\":\"%s\",\"imei\":\"%s\",\"time\":%d}",
            apiKey, model, packageName, imei, timestamp
        );
    }

    /**
     * Base64 URL 安全编码（去除填充）
     */
    private String base64UrlEncode(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding()
            .encodeToString(data);
    }

    /**
     * 计算 HMAC-SHA512 签名
     */
    private String calculateSignature(String data) {
        try {
            Mac hmac = Mac.getInstance("HmacSHA512");
            SecretKeySpec keySpec = new SecretKeySpec(
                apiSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac.init(keySpec);
            
            byte[] signatureBytes = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return base64UrlEncode(signatureBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to calculate signature", e);
        }
    }
}
