package com.ksyun.campus.client;

import com.ksyun.campus.client.domain.ChunkInfo;
import com.ksyun.campus.client.domain.ReplicaData;
import com.ksyun.campus.client.service.DataServerClient;
import com.ksyun.campus.client.service.MetaServerClient;
import com.ksyun.campus.client.util.MinFSThreadPool;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static com.ksyun.campus.client.common.constant.DataServerConstant.CHUNK;

public class FSOutputStream extends OutputStream {
    private String fileSystemName;
    /**
     * 真实路径,例:fafavever999fwfwefwf
     */
    private String realPath;
    /**
     * 文件系统逻辑路径default/a.txt
     */
    private String virtualPath;
    private DataServerClient dataServerClient;
    private MetaServerClient metaServerClient;
    private static final Logger logger = LogManager.getLogger(FSOutputStream.class);
    private CountDownLatch countDownLatch;

    public FSOutputStream(String fileSystemName, String realPath, String virtualPath, DataServerClient dataServerClient, MetaServerClient metaServerClient) {
        this.fileSystemName = fileSystemName;
        this.realPath = realPath;
        this.virtualPath = virtualPath;
        this.dataServerClient = dataServerClient;
        this.metaServerClient = metaServerClient;
    }

    public FSOutputStream() {
    }

    @Override
    public void write(int b) throws IOException {
        // 将单个字节b转换为一个长度为1的字节数组
        byte[] singleByte = new byte[1];
        singleByte[0] = (byte) b;
        // 调用write(byte[] b, int off, int len)方法，传递字节数组
        write(singleByte, 0, 1);
    }

    @Override
    public void write(byte[] b) throws IOException {
        write(b, 0, b.length);
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        int size = len;
        int chunkNo = 0;
        List<ChunkInfo> list = new ArrayList<>();
        //切片逻辑,将所有的块信息收集到list
        do {
            InputStream inputStream = new ByteArrayInputStream(b,off, Math.min(size, CHUNK));
            list.add(new ChunkInfo(inputStream, off, Math.min(size, CHUNK), realPath));
            off = off + CHUNK;
            size = size - CHUNK;
            ++chunkNo;
            if (size > 0) {
                realPath = metaServerClient.createFile(chunkNo, fileSystemName, virtualPath);
            }
        } while (size > 0);
        //分配资源数
        countDownLatch = new CountDownLatch(list.size());
        //多线程进行文件分块写,写入data-server
        list.forEach(
                chunkInfo -> {
                    MinFSThreadPool.threadPoolExecutor.submit(() -> {
                        try {
                            List<ReplicaData> replicaDataList = dataServerClient.writeFile(fileSystemName, chunkInfo.getRealPath(), 0, chunkInfo.getLen(), chunkInfo.getInputStream());
                            if (replicaDataList.isEmpty()) {
                                logger.error("副本信息未请求到");
                                throw new RuntimeException();
                            }

                            metaServerClient.commitWrite(fileSystemName, virtualPath, replicaDataList);
                            countDownLatch.countDown();
                            // 计算百分比
                            double progressPercentage = ((double) (list.size() - countDownLatch.getCount()) / list.size()) * 100;
                            logger.info("写入进度: 已写入 {} 份，共 {} 份，进度: {}%", (list.size() - countDownLatch.getCount()), list.size(), String.format("%.2f", progressPercentage));
                        } catch (Exception e) {
                            countDownLatch.countDown();
                            logger.error("");
                        }
                    });
                }
        );
        try {
            //等待所有线程返回
            countDownLatch.await();
//            logger.info("文件写入成功");
        } catch (InterruptedException e) {
            logger.error(e.getMessage());
        }
    }

    @Override
    public void close() throws IOException {
        // 关闭 MetaServerClient
        if (metaServerClient != null) {
            try {
                metaServerClient.close();
                logger.info("MetaServerClient 连接已关闭");
            } catch (IOException e) {
                logger.error("关闭 MetaServerClient 失败: {}", e.getMessage());
                throw e; // 如果需要，可以选择重新抛出异常
            }
        }

        // 关闭 DataServerClient
        if (dataServerClient != null) {
            try {
                dataServerClient.close();
                logger.info("DataServerClient 连接已关闭");
            } catch (IOException e) {
                logger.error("关闭 DataServerClient 失败: {}", e.getMessage());
                throw e; // 如果需要，可以选择重新抛出异常
            }
        }
//        MinFSThreadPool.threadPoolExecutor.shutdown();
    }

    public FSOutputStream(DataServerClient dataServerClient) {
        this.dataServerClient = dataServerClient;
    }

    public DataServerClient getDataServerClient() {
        return dataServerClient;
    }

    public void setDataServerClient(DataServerClient dataServerClient) {
        this.dataServerClient = dataServerClient;
    }
}
