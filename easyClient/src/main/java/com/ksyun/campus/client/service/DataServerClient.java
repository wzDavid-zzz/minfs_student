package com.ksyun.campus.client.service;

import cn.hutool.json.JSONUtil;
import com.ksyun.campus.client.domain.ReplicaData;
import org.apache.hc.client5.http.HttpResponseException;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

public class DataServerClient {

    private final CloseableHttpClient httpClient;

    private final Logger logger = LogManager.getLogger(DataServerClient.class);

    public DataServerClient(CloseableHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    /**
     * 向data-server写入文件,并返回副本列表信息
     * @param fileSystemName
     * @param path
     * @param offset
     * @param length
     * @param inputStream
     * @return
     * @throws Exception
     */
    public List<ReplicaData> writeFile(String fileSystemName, String path, int offset, int length, InputStream inputStream) throws Exception {
        //1.获取dataServer的url
        String dataServerBaseUrl = ZKService.getDataServerURL();
        dataServerBaseUrl = getUrl(dataServerBaseUrl);
        try {
            //2.构建请求
            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            String encodedPath = URLEncoder.encode(path, StandardCharsets.UTF_8.toString());
            URI uri = new URI(dataServerBaseUrl + "/write" +
                    "?path=" + encodedPath +
                    "&offset=" + offset +
                    "&length=" + length);
            builder.addBinaryBody("file", inputStream, ContentType.APPLICATION_OCTET_STREAM, "filename");
            HttpEntity multipart = builder.build();
            HttpPost request = new HttpPost(uri);
            request.setEntity(multipart);
            request.setHeader("fileSystemName", fileSystemName);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                if (statusCode != HttpStatus.SC_OK) {
                    logger.error("写入文件失败,状态码:{}", statusCode);
                }
                String s = EntityUtils.toString(response.getEntity());
//                logger.info("写入文件: {} 成功", path);
                return JSONUtil.toList(s, ReplicaData.class);
            }
        } catch (URISyntaxException e) {
            logger.error("写入文件失败URL异常");
        }
        return Collections.emptyList();
    }

    // 读文件方法
    public byte[] readFile(String fileSystemName, String dataServerBaseUrl, String path, int offset, int length) throws IOException {
        dataServerBaseUrl = getUrl(dataServerBaseUrl);
        try {
            HttpPost request = new HttpPost(new URI(dataServerBaseUrl + "/read?path=" + path + "&offset=" + offset + "&length=" + length));
            request.setHeader("fileSystemName", fileSystemName);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                if (statusCode == HttpStatus.SC_OK) {
                    return EntityUtils.toByteArray(response.getEntity());
                } else {
                    logger.info("读取文件失败");
                    throw new HttpResponseException(statusCode, "Failed to read file");
                }
            }
        } catch (URISyntaxException e) {
            logger.error("读取文件失败,URL异常");
            throw new IOException("Invalid URL", e);
        }
    }

    // 关闭客户端
    public void close() throws IOException {
        httpClient.close();
    }

    /**
     * 获取data-server的请求url
     * @param path
     * @return
     */
    private String getUrl(String path) {
        return "http://" + path;
    }


}
