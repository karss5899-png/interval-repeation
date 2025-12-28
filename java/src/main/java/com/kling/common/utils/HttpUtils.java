package com.kling.common.utils;

import com.alibaba.fastjson2.JSON;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * HttpClient 4.x 通用 JSON POST 工具类（带连接池+自定义请求头+泛型请求体+字符串响应）
 */
public class HttpUtils {

    // ===================== 核心：全局连接池配置（单例，生产环境推荐） =====================
    private static final PoolingHttpClientConnectionManager CONNECTION_MANAGER;
    private static final CloseableHttpClient HTTP_CLIENT;

    // 静态代码块初始化连接池（全局仅初始化一次）
    static {
        // 1. 初始化连接池管理器
        CONNECTION_MANAGER = new PoolingHttpClientConnectionManager();
        CONNECTION_MANAGER.setMaxTotal(100); // 全局最大连接数
        CONNECTION_MANAGER.setDefaultMaxPerRoute(100); // 每个域名最大连接数

        // 2. 配置请求超时（连接超时/读取超时）
        RequestConfig requestConfigForAI = RequestConfig.custom()
                .setConnectTimeout(5000000) // 连接超时：5000秒
                .setSocketTimeout(10000000) // 读取超时：10000秒
                .setConnectionRequestTimeout(3000000) // 从连接池获取连接超时：300秒
                .build();

        // 3. 构建带连接池的 HttpClient 实例（全局单例）
        HTTP_CLIENT = HttpClients.custom()
                .setConnectionManager(CONNECTION_MANAGER)
                .setDefaultRequestConfig(requestConfigForAI)
                .build();
    }


    /**
     * 通用 JSON POST 请求工具方法
     *
     * @param <T>        请求体泛型
     * @param url        目标接口地址
     * @param headers    自定义请求头（可传 null，默认带 Content-Type: application/json）
     * @param requestObj 请求体对象（任意类型，会序列化为 JSON 字符串）
     * @return 响应结果的 JSON 字符串
     * @throws IOException 网络/IO 异常（含非 200 状态码）
     */
    public static String doJsonPost(String url, Map<String, String> headers, String requestObj) {
        HttpPost httpPost = new HttpPost(url);

        try {
            if (headers != null && !headers.isEmpty()) {
                headers.forEach(httpPost::addHeader);
            }
            String requestJson = requestObj;
            StringEntity requestEntity = new StringEntity(
                    requestJson,
                    StandardCharsets.UTF_8 // 强制 UTF-8 编码，避免乱码
            );
            httpPost.setEntity(requestEntity);
            // 3. 执行请求，获取响应
            try (CloseableHttpResponse response = HTTP_CLIENT.execute(httpPost)) {
                // 4. 校验响应状态码
                int statusCode = response.getStatusLine().getStatusCode();
                HttpEntity responseEntity = response.getEntity();
                String responseJson = EntityUtils.toString(responseEntity, StandardCharsets.UTF_8);

                // 释放响应实体资源
                EntityUtils.consume(responseEntity);

                // 非 200 状态码抛出异常（携带响应内容，便于排查）
                if (statusCode != 200) {
                    throw new IOException(
                            String.format("POST 请求失败 | 地址：%s | 状态码：%d | 响应：%s",
                                    url, statusCode, responseJson)
                    );
                }
                // 5. 返回原始 JSON 字符串
                return responseJson;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } finally {
            // 释放请求资源（关闭连接）
            httpPost.releaseConnection();
        }
    }

    public static <T> String doJsonPost(String url, Map<String, String> headers, T requestObj) {
        return doJsonPost(url, headers, JSON.toJSONString(requestObj));
    }

    public static <T,R> R doJsonPost(String url, Map<String, String> headers, T requestObj, Class<R> responseClass) {
        String s = doJsonPost(url, headers, JSON.toJSONString(requestObj));
        return JSON.parseObject(s, responseClass);
    }

}