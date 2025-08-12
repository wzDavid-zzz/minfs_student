package com.ksyun.campus.client;

import com.ksyun.campus.client.domain.DataServerMsg;
import com.ksyun.campus.client.domain.FileChunkMeta;
import com.ksyun.campus.client.domain.MetaFile;
import com.ksyun.campus.client.domain.ReplicaData;
import com.ksyun.campus.client.service.DataServerClient;
import com.ksyun.campus.client.service.MetaServerClient;
import com.ksyun.campus.client.service.ZKService;
import com.ksyun.campus.client.util.MinFSThreadPool;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class FSInputStream extends InputStream {
    private String fileSystemName;
    private String realPath;
    private MetaFile metaFile;
    private DataServerClient dataServerClient;
    private MetaServerClient metaServerClient;
    private static final Logger logger = LogManager.getLogger(FSInputStream.class);
    private CountDownLatch countDownLatch;
    private List<byte[]> sortedChunks;
    private int chunkIndex = 0;    // 当前读取的块索引
    private int byteIndex = 0;     // 当前块中读取的字节索引
    /**
     * 用于在查找大文件分块时进行负载均衡
     */
    private static final AtomicInteger counter = new AtomicInteger(0);

    public FSInputStream(String fileSystemName, String realPath, MetaFile metaFile, DataServerClient dataServerClient, MetaServerClient metaServerClient) {
        this.fileSystemName = fileSystemName;
        this.realPath = realPath;
        this.metaFile = metaFile;
        this.dataServerClient = dataServerClient;
        this.metaServerClient = metaServerClient;
    }

    @Override
    public int read() {
        // 如果所有数据已读取完毕
        if (chunkIndex >= sortedChunks.size()) {
            return -1; // 返回 -1 表示流的末尾
        }
        byte[] currentChunk = sortedChunks.get(chunkIndex);
        // 读取当前块的字节
        int byteValue = currentChunk[byteIndex] & 0xFF; // 转为无符号整型
        // 移动到下一个字节
        byteIndex++;
        // 如果当前块读取完毕，移到下一个块
        if (byteIndex >= currentChunk.length) {
            chunkIndex++;
            byteIndex = 0;
        }
        return byteValue;
    }

    @Override
    public int read(byte[] b) throws IOException {
        return read(b, 0, b.length);
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        if (chunkIndex >= sortedChunks.size()) {
            return -1; // 流末尾
        }
        int bytesRead = 0;
        while (len > 0 && chunkIndex < sortedChunks.size()) {
            byte[] currentChunk = sortedChunks.get(chunkIndex);
            int bytesToCopy = Math.min(len, currentChunk.length - byteIndex);
            // 从当前块复制数据到目标数组
            System.arraycopy(currentChunk, byteIndex, b, off, bytesToCopy);
            // 更新索引和计数器
            off += bytesToCopy;
            len -= bytesToCopy;
            bytesRead += bytesToCopy;
            byteIndex += bytesToCopy;
            // 如果当前块读取完毕，移动到下一个块
            if (byteIndex >= currentChunk.length) {
                chunkIndex++;
                byteIndex = 0;
            }
        }
        return bytesRead > 0 ? bytesRead : -1;
    }

    /**
     * 合并文件所有的分块信息,组装成文件整体
     * @return
     * @throws Exception
     */
    public List<byte[]> merge() throws Exception {
        //1.获取所有存活的文件信息
        List<DataServerMsg> dataServers = ZKService.getDataServers();
        //2.获取文件分块总数
        Set<Integer> chunks = metaFile.getChunks().stream()
                .map(FileChunkMeta::getChunkNo)
                .collect(Collectors.toSet());
        int chunkNum = chunks.size();
        //3.根据块No进行分组
        Map<Integer, List<FileChunkMeta>> chunksGroupedByNo = metaFile.getChunks().stream()
                .collect(Collectors.groupingBy(chunk -> chunk.getChunkNo()));
        //4.分配资源数
        countDownLatch = new CountDownLatch(chunkNum);
        //5.创建写时复制List
        CopyOnWriteArrayList<Map<Integer,byte[]>> allChunk = new CopyOnWriteArrayList<>();
        //6.根据块No进行遍历查询
        chunks.forEach(chunknNo -> {
            int index = counter.getAndIncrement() % dataServers.size();
            //6.1根据存货的data-server副本进行匹配
            DataServerMsg dataServerMsg = dataServers.get(index);
            List<ReplicaData> finalChunk = chunksGroupedByNo.get(chunknNo).get(0).getReplicaData().stream().filter(chunk ->
                    dataServerMsg.getAddress().equals(chunk.getDsNode())
            ).collect(Collectors.toList());
            //6.2成功匹配到则提交到线程池进行查询
            if (!finalChunk.isEmpty()) {
                MinFSThreadPool.threadPoolExecutor.submit( () -> {
                            try {
                                logger.info("访问{}",finalChunk.get(0).getDsNode());
                                byte[] bytes = dataServerClient.readFile(fileSystemName, finalChunk.get(0).getDsNode(),
                                        finalChunk.get(0).getPath(), Math.toIntExact(finalChunk.get(0).getOffset()), finalChunk.get(0).getLength());
                                HashMap<Integer, byte[]> chunkMap = new HashMap<>();
                                chunkMap.put(chunknNo, bytes);
                                allChunk.add(chunkMap);
                                countDownLatch.countDown();
                                // 计算百分比
                                double progressPercentage = ((double) (chunks.size() - countDownLatch.getCount()) / chunks.size()) * 100;
                                logger.info("读取进度: 已读取 {} 份，共 {} 份，进度: {}%", (chunks.size() - countDownLatch.getCount()), chunks.size(), String.format("%.2f", progressPercentage));
                            } catch (IOException e) {
                                countDownLatch.countDown();
                                logger.info("ds副本宕机");
                            }
                        }
                );
            } else {
                //未匹配到也释放资源
                countDownLatch.countDown();
                logger.info("ds副本宕机");
            }
        });
        countDownLatch.await();
        sortedChunks = allChunk.stream()
                .flatMap(map -> map.entrySet().stream()) // 将每个 Map 的 Entry 拆开
                .sorted(Map.Entry.comparingByKey()) // 按照键排序
                .map(Map.Entry::getValue) // 提取排序后的值（byte[]）
                .collect(Collectors.toList()); // 收集为 List<byte[]>
        return sortedChunks;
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
        MinFSThreadPool.threadPoolExecutor.shutdown();
    }


}
