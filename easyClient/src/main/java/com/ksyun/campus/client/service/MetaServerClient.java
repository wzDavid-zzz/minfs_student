package com.ksyun.campus.client.service;

import cn.hutool.json.JSONUtil;
import com.ksyun.campus.client.domain.MetaFile;
import com.ksyun.campus.client.domain.ReplicaData;
import com.ksyun.campus.client.domain.StatInfo;
import org.apache.hc.client5.http.HttpResponseException;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpStatus;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.List;

public class MetaServerClient {

    private static String metaServerBaseUrl;
    private final CloseableHttpClient httpClient;

    private static final Logger logger = LogManager.getLogger(MetaServerClient.class);

    public MetaServerClient(CloseableHttpClient httpClient) {
        this.httpClient = httpClient;
    }

    // 获取文件统计信息
    public StatInfo getStats(String fileSystemName, String path) throws Exception {
        try {
            metaServerBaseUrl = ZKService.getMetaServerURL();
            metaServerBaseUrl = getUrl(metaServerBaseUrl);
            HttpGet request = new HttpGet(new URI(metaServerBaseUrl + "/stats?path=" + path));
            request.setHeader("fileSystemName",fileSystemName);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                if (statusCode == HttpStatus.SC_OK) {
                    String jsonString = EntityUtils.toString(response.getEntity());
                    return JSONUtil.toBean(jsonString, StatInfo.class);
                } else {
                    throw new HttpResponseException(statusCode, "Failed to get stats");
                }
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        } catch (URISyntaxException e) {
            throw new IOException("Invalid URL", e);
        }
    }

    // 创建文件
    public String createFile(int chunkNo, String fileSystemName, String path) throws IOException {
        try {
            metaServerBaseUrl = ZKService.getMetaServerURL();
            metaServerBaseUrl = getUrl(metaServerBaseUrl);
            HttpGet request = new HttpGet(new URI(metaServerBaseUrl + "/create?path=" + path + "&chunkNo=" + chunkNo));
            request.setHeader("fileSystemName", fileSystemName);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                if (statusCode != HttpStatus.SC_OK) {
                    logger.error("{}文件已存在,创建文件失败",path);
                } else {
                    // 获取响应的实体内容，并将其转换为字符串
                    String responseBody = EntityUtils.toString(response.getEntity());
//                    logger.info("创建文件成功，返回路径：{}", responseBody);
                    return responseBody;
                }
            }
        } catch (URISyntaxException e) {
            throw new IOException("Invalid URL", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return "";
    }

    // 创建目录
    public boolean mkdir(String fileSystemName, String path) throws IOException {
        try {
            metaServerBaseUrl = ZKService.getMetaServerURL();
            metaServerBaseUrl = getUrl(metaServerBaseUrl);
            HttpGet request = new HttpGet(new URI(metaServerBaseUrl + "/mkdir?path=" + path));
            request.setHeader("fileSystemName", fileSystemName);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                if (statusCode != HttpStatus.SC_OK) {
                    throw new HttpResponseException(statusCode, "Failed to create directory");
                } else {
                    if (response.getEntity() != null) {
                        String result = EntityUtils.toString(response.getEntity());
                        // 转换为 boolean 值，假设 "true" 表示 true，其它任何值都表示 false
                        return true;
                    } else {
                        return false;
                    }
                }
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        } catch (URISyntaxException e) {
            throw new IOException("Invalid URL", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 列出目录
    public List<StatInfo> listDir(String fileSystemName, String path) throws IOException {
        try {
            metaServerBaseUrl = ZKService.getMetaServerURL();
            metaServerBaseUrl = getUrl(metaServerBaseUrl);
            HttpGet request = new HttpGet(new URI(metaServerBaseUrl + "/listdir?path=" + path));
            request.setHeader("fileSystemName", fileSystemName);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                if (statusCode == HttpStatus.SC_OK) {
                    String s = EntityUtils.toString(response.getEntity());
                    return JSONUtil.toList(s,StatInfo.class);
                } else {
                    logger.info("删除文件夹失败");
                }
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        } catch (URISyntaxException e) {
            throw new IOException("Invalid URL", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return Collections.emptyList();
    }

    // 删除文件或目录
    public Boolean delete(String fileSystemName, String path) throws IOException {
        try {
            metaServerBaseUrl = ZKService.getMetaServerURL();
            metaServerBaseUrl = getUrl(metaServerBaseUrl);
            HttpGet request = new HttpGet(new URI(metaServerBaseUrl + "/delete?path=" + path));
            request.setHeader("fileSystemName", fileSystemName);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                if (statusCode != HttpStatus.SC_OK) {
//                    logger.info("删除失败系统内无{}",path);
                    return true;
                }
                return true;
            } catch (Exception e) {
//                logger.info("删除失败系统内无{}",path);
                return true;
            }
        } catch (URISyntaxException e) {
//            logger.info("meta-server无可用副本");
            return true;
        } catch (Exception e) {
//            logger.info("meta-server无可用副本");
            return true;
        }
    }

    // 提交文件写入的元数据
    public void commitWrite(String fileSystemName, String path, List<ReplicaData> replicaDataList) throws IOException {
        try {
            metaServerBaseUrl = ZKService.getMetaServerURL();
            metaServerBaseUrl = getUrl(metaServerBaseUrl);
            HttpPost request = new HttpPost(new URI(metaServerBaseUrl + "/write?path=" + path));
            request.setHeader("fileSystemName", fileSystemName);
            // 将 replicaDataList 转换为 JSON 字符串
            String json = JSONUtil.toJsonStr(replicaDataList);
            // 创建一个 StringEntity，将 JSON 字符串设置为请求体
            StringEntity entity = new StringEntity(json, ContentType.APPLICATION_JSON);
            request.setEntity(entity);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                if (statusCode != HttpStatus.SC_OK) {
                    throw new HttpResponseException(statusCode, "Failed to commit write");
                }
                logger.info(replicaDataList);
            }
        } catch (URISyntaxException e) {
            throw new IOException("Invalid URL", e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 查询文件的三副本信息
    public MetaFile open(String fileSystemName, String path) throws IOException {
        try {
            metaServerBaseUrl = ZKService.getMetaServerURL();
            metaServerBaseUrl = getUrl(metaServerBaseUrl);
            HttpGet request = new HttpGet(new URI(metaServerBaseUrl + "/open?path=" + path));
            request.setHeader("fileSystemName", fileSystemName);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                if (statusCode == HttpStatus.SC_OK) {
                    String json = EntityUtils.toString(response.getEntity());
                    return JSONUtil.toBean(json, MetaFile.class);
                } else {
                    logger.error("文件不存在");
                }
            } catch (ParseException e) {
                logger.error("解析错误");
            }
        } catch (URISyntaxException e) {
            logger.error("Url错误");
        } catch (Exception e) {
            logger.info("文件打开失败");
        }
        return new MetaFile();
    }

    // 关闭客户端
    public void close() throws IOException {
        httpClient.close();
    }

    private String getUrl(String path) {
        return "http://" + path;
    }

    // 静态方法设置MetaServer基本URL
    public static void setBaseUrl(String baseUrl) {
        metaServerBaseUrl = baseUrl;
    }
}
