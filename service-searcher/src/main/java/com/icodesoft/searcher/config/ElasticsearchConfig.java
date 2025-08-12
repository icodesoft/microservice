package com.icodesoft.searcher.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import org.apache.http.HttpHost;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import org.elasticsearch.client.RestClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ElasticsearchConfig {

    private static final int MAX_CONN_TOTAL = 100;       // 最大连接数
    private static final int MAX_CONN_PER_ROUTE = 20;    // 每路由最大连接数
    private static final int CONN_TIMEOUT = 5000;        // 连接超时(ms)
    private static final int SOCKET_TIMEOUT = 60000;     // 数据传输超时(ms)
    private static final int KEEP_ALIVE = 30000;         // 连接保持时间(ms)

    @Bean
    public ElasticsearchClient elasticsearchClient() {
        // 1. 创建底层RestClient
        RestClient restClient = RestClient.builder(
                        new HttpHost("localhost", 9200)
                )
                .setHttpClientConfigCallback(this::configureHttpClient)
                .setRequestConfigCallback(builder ->
                        builder.setConnectTimeout(CONN_TIMEOUT)
                                .setSocketTimeout(SOCKET_TIMEOUT))
                .build();

        // 2. 创建Transport层
        ElasticsearchTransport transport = new RestClientTransport(
                restClient,
                new JacksonJsonpMapper()
        );

        return new ElasticsearchClient(transport);
    }

    // 配置连接池核心参数
    private HttpAsyncClientBuilder configureHttpClient(HttpAsyncClientBuilder builder) {
        return builder
                .setMaxConnTotal(MAX_CONN_TOTAL)             // 最大总连接数
                .setMaxConnPerRoute(MAX_CONN_PER_ROUTE)      // 每个目标主机最大连接数
                .setKeepAliveStrategy((response, context) -> KEEP_ALIVE); // 空闲连接保活时间
    }
}

