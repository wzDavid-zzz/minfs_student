package com.ksyun.campus.client;

import cn.hutool.core.util.StrUtil;
import com.ksyun.campus.client.domain.ClusterInfo;
import com.ksyun.campus.client.domain.MetaFile;
import com.ksyun.campus.client.domain.StatInfo;
import com.ksyun.campus.client.service.DataServerClient;
import com.ksyun.campus.client.service.MetaServerClient;
import com.ksyun.campus.client.service.ZKService;
import com.ksyun.campus.client.util.HttpClientUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class EFileSystem extends FileSystem {
    private MetaServerClient metaServerClient = new MetaServerClient(HttpClientUtil.getHttpClient());
    private DataServerClient dataServerClient = new DataServerClient(HttpClientUtil.getHttpClient());
    private static final Logger logger = LogManager.getLogger(EFileSystem.class);
    public EFileSystem() {
        this("default");
    }

    public EFileSystem(String fileSystemName) {
        this.defaultFileSystemName = fileSystemName;
    }

    /**
     * 根据文件路径返回FSInputStream流
     * @param path
     * @return
     * @throws Exception
     */
    public FSInputStream open(String path) throws Exception {
        MetaFile metaFile = metaServerClient.open(defaultFileSystemName, path);
        if (metaFile == null) {
            logger.error("没有可写入的副本地址");
        }
        FSInputStream fsInputStream = new FSInputStream(defaultFileSystemName, path, metaFile, dataServerClient, metaServerClient);
        fsInputStream.merge();
        return fsInputStream;
    }

    /**
     * 根据文件路径创建FSOutputStream流
     * @param path
     * @return
     * @throws Exception
     */
    public FSOutputStream create(String path) throws Exception {
        //判断是不是路径是直接返回
        File file = new File(path);
        if (file.isDirectory()) {
            logger.info("create操作不能创建文件夹");
        }
        String realPath = metaServerClient.createFile(0,defaultFileSystemName, path);
        //判断传回的路径不能为空
        if (StrUtil.isBlank(realPath)) {
            return new FSOutputStream();
        }
        FSOutputStream fsOutputStream = new FSOutputStream(defaultFileSystemName, realPath, path,dataServerClient,metaServerClient);
        //获取文件信息
        return fsOutputStream;
    }

    /**
     * 生成文件夹
     * @param path
     * @return
     * @throws IOException
     */
    public boolean mkdir(String path) throws IOException {
        File file = new File(path);
        if (file.isFile()) {
            logger.info("文件夹中不能含有.,创建文件夹{}失败",path);
        }
        boolean mkdir = metaServerClient.mkdir(defaultFileSystemName, path);
        logger.info("创建目录:{}{}", path, mkdir ? "成功" : "失败");
        return mkdir;
    }

    /**
     * 根据文件路径删除文件
     * @param path
     * @return
     * @throws IOException
     */
    public boolean delete(String path) throws IOException {
        File file = new File(path);
        Boolean delete = metaServerClient.delete(defaultFileSystemName, path);
        logger.info("删除{}:{}{}",file.isDirectory() ? "文件夹" : "文件", path, delete ? "成功" : "失败");
        return delete;
    }

    /**
     * 根据文件路径获取文件信息
     * @param path
     * @return
     * @throws Exception
     */
    public StatInfo getFileStats(String path) throws Exception {
        StatInfo stats = metaServerClient.getStats(defaultFileSystemName, path);
        Instant instant = Instant.ofEpochMilli(stats.getMtime());
        ZonedDateTime beijingTime = instant.atZone(ZoneId.of("Asia/Shanghai"));
        String formattedTime = beijingTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        logger.info("成功获取 {} 文件信息，为:\n" +
                        "路径: {}\n" +
                        "大小: {} byte\n" +
                        "修改时间: {}\n" +
                        "类型: {}\n" +
                        "副本信息: \n{}",
                path,
                stats.getPath(),
                stats.getSize(),
                formattedTime,
                stats.getType(),
                stats.getReplicaData().stream()
                        .map(replica -> String.format("\t副本: %s, 服务器: %s, 路径: %s, MD5: %s, 偏移量: %d, 长度: %d",
                                replica.getId(), replica.getDsNode(), replica.getPath(), replica.getMd5(), replica.getOffset(), replica.getLength()))
                        .collect(Collectors.joining("\n"))
        );
        return stats;
    }

    /**
     * 通过文件夹获取文件夹信息
     * @param path
     * @return
     * @throws Exception
     */
    public List<StatInfo> listFileStats(String path) throws Exception {
        List<StatInfo> statInfos = metaServerClient.listDir(defaultFileSystemName, path);
        if (statInfos.isEmpty()) {
            logger.info("获取{}目录信息失败", path);
            return statInfos;
        }
        logger.info("成功获取{}目录信息，为{}", path, statInfos.toString());
        return statInfos;
    }

    /**
     * 获取集群信息
     * @return
     * @throws Exception
     */
    public ClusterInfo getClusterInfo() throws Exception {
        ClusterInfo clusterInfo = ZKService.getClusterInfo();
        logger.info("成功获取集群信息，为:\n" +
                        "DataServerMsg:\n{}\n" +
                        "MasterMetaServer:\n{}"+
                "SlaveMetaServer:\n{}",
                clusterInfo.getDataServer().toString(),
                clusterInfo.getMasterMetaServer().toString(),
                clusterInfo.getSlaveMetaServer());
        return clusterInfo;
    }
    public static void main(String [] args) throws Exception {
        EFileSystem eFileSystem = new EFileSystem();
        FSOutputStream fsOutputStream = eFileSystem.create("a.txt");
    }
}
