package com.ksyun.campus.client.util;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.DefaultHttpRequestRetryStrategy;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.http.io.SocketConfig;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

public class HttpClientUtil {

    private static volatile CloseableHttpClient httpClient;
    private static final AtomicBoolean isClosed = new AtomicBoolean(false);

    static {
        httpClient = createHttpClient(new HttpClientConfig());
    }

    // Initialize the CloseableHttpClient
    public static CloseableHttpClient createHttpClient(HttpClientConfig config) {
        int socketSendBufferSizeHint = config.getSocketSendBufferSizeHint();
        int socketReceiveBufferSizeHint = config.getSocketReceiveBufferSizeHint();
        int bufferSize = Math.max(socketSendBufferSizeHint, socketReceiveBufferSizeHint);

        SocketConfig socketConfig = SocketConfig.custom()
                .setTcpNoDelay(true)
                .setSndBufSize(bufferSize)
                .setSoTimeout(Timeout.ofMilliseconds(config.getSocketTimeOut()))
                .build();

        ConnectionConfig connectionConfig = ConnectionConfig.custom()
                .setConnectTimeout(Timeout.ofMilliseconds(config.getConnectionTimeOut()))
                .build();

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(Timeout.ofMilliseconds(config.getConnectionTimeOut()))
                .setResponseTimeout(Timeout.ofMilliseconds(config.getSocketTimeOut()))
                .build();

        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(config.getMaxConnections());
        connectionManager.setDefaultMaxPerRoute(config.getMaxConnections());
        connectionManager.setDefaultConnectionConfig(connectionConfig);
        connectionManager.setDefaultSocketConfig(socketConfig);

        httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setRetryStrategy(new DefaultHttpRequestRetryStrategy(config.getMaxRetry(), TimeValue.ZERO_MILLISECONDS))
                .setDefaultRequestConfig(requestConfig)
                .build();

        return httpClient;
    }

    public static CloseableHttpClient getHttpClient() {
        if (isClosed.get()) {
            throw new IllegalStateException("HttpClient has been closed.");
        }
        return httpClient;
    }

    public static void close() throws IOException {
        if (!isClosed.get()) {
            httpClient.close();
            isClosed.set(true);
        }
    }

    public static boolean isClosed() {
        return isClosed.get();
    }
}
