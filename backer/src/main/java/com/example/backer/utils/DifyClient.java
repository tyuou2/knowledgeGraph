package com.example.backer.utils;

import com.example.backer.config.DifyConfig;
import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.springframework.http.*;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class DifyClient {
    private final DifyConfig config;
    private final RestTemplate restTemplate = new RestTemplate();
    private String responseMode = "streaming";
    private String user = "linxii";

    public String sendChatMessage(String query, String botName) {
        DifyConfig.BotConfig botConfig = config.getBot(botName);
        if (botConfig == null) {
            throw new IllegalArgumentException("未找到对应的Bot配置: " + botName);
        }
        String jsonBody = String.format(
                "{" + "\"inputs\": {}," + "\"query\": \"%s\"," + "\"response_mode\": \"streaming\"," + "\"conversation_id\": \"\"," + "\"user\": \"abc-123\"," + "\"files\": []" + "}", query
        );
        okhttp3.MediaType json = okhttp3.MediaType.parse("application/json");
        RequestBody body = RequestBody.create(jsonBody, json);
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(0, TimeUnit.SECONDS)
                .writeTimeout(0, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
        Request request = new Request.Builder()
                .url(botConfig.getUrl())
                .addHeader("Authorization", "Bearer " + botConfig.getApiKey())
                .post(body)
                .build();
        try (Response resp = client.newCall(request).execute()) {
            if (!resp.isSuccessful() || resp.body() == null) {
                throw new IOException("HTTP " + resp.code());
            }
            return resp.body().string();
        } catch (IOException e) {
            throw new RuntimeException("调用 Dify 失败", e);
        }
    }

    public void sendChatMessageStream(String query, String botName, SseEmitter emitter) {
        DifyConfig.BotConfig botConfig = config.getBot(botName);
        if (botConfig == null) {
            emitter.completeWithError(new IllegalArgumentException("未找到对应的Bot配置: " + botName));
            return;
        }
        OkHttpClient client = new OkHttpClient.Builder().connectTimeout(80, TimeUnit.SECONDS).readTimeout(0, TimeUnit.SECONDS).retryOnConnectionFailure(true).build();
        String jsonBody = String.format("{" + "\"inputs\": {}," + "\"query\": \"%s\"," + "\"response_mode\": \"%s\"," + "\"conversation_id\": \"\"," + "\"user\": \"%s\"," + "\"files\": []" +"}", query, responseMode, user);

        Request request = new Request.Builder()
                .url(botConfig.getUrl())
                .addHeader("Authorization", "Bearer " + botConfig.getApiKey())
                .post(RequestBody.create(jsonBody, okhttp3.MediaType.parse("application/json")))
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                emitter.completeWithError(e);
            }

            @Override
            public void onResponse(Call call, Response response) {
                try (ResponseBody body = response.body()) {
                    if (body == null) {
                        emitter.complete();
                        return;
                    }

                    BufferedReader reader = new BufferedReader(new InputStreamReader(body.byteStream()));
                    String line;
                    String currentEvent = null;
                    StringBuilder dataBuf = new StringBuilder();

                    while ((line = reader.readLine()) != null) {
                        String trimmed = line.trim();

                        // 事件块结束：根据 event 类型决定是否转发
                        if (trimmed.isEmpty()) {
                            if (dataBuf.length() > 0 && (currentEvent == null || !"ping".equalsIgnoreCase(currentEvent))) {
                                String payload = dataBuf.toString();
                                try {
                                    emitter.send(payload); // 只发送负载，SseEmitter 会自动加 data:
                                } catch (IllegalStateException ise) {
                                    break; // 客户端断开
                                }
                            }
                            // 重置状态，准备下一事件块
                            currentEvent = null;
                            dataBuf.setLength(0);
                            continue;
                        }

                        if (trimmed.startsWith("event:")) {
                            currentEvent = trimmed.substring(6).trim();
                            continue;
                        }

                        if (trimmed.startsWith("data:")) {
                            String part = trimmed.substring(5).trim();
                            if (dataBuf.length() > 0){
                                dataBuf.append('\n');
                            }
                            dataBuf.append(part);
                            continue;
                        }

                        // 忽略 id:, retry: 等其他字段
                    }

                    // 文件尾可能没有空行，补一次 flush
                    if (dataBuf.length() > 0 && (currentEvent == null || !"ping".equalsIgnoreCase(currentEvent))) {
                        emitter.send(dataBuf.toString());
                    }

                    emitter.complete();
                } catch (Exception e) {
                    emitter.completeWithError(e);
                }
            }
        });
    }
}
