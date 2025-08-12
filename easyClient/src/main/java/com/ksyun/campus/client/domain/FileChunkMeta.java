package com.ksyun.campus.client.domain;

import java.util.List;

/**
 * @FileName Chunk
 * @Author WJW
 * @Date 2024/8/20 16:32
 * @Description 分块信息
 */
public class FileChunkMeta {
    private String filename;
    private Integer chunkNo;
    private Long chunkStart;
    private Integer chunkSize;
    private String dsNode;
    private String dsPath;
    /** 确保分片数据完整，即使分片有一小部分发送修改，计算出的md5值也会天差地别 */
    private String chunkMd5;
    private Boolean completed = false;

    /**
     * 三副本位置
     */
    private List<ReplicaData> replicaData;
    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public Integer getChunkNo() {
        return chunkNo;
    }

    public void setChunkNo(Integer chunkNo) {
        this.chunkNo = chunkNo;
    }

    public Long getChunkStart() {
        return chunkStart;
    }

    public void setChunkStart(Long chunkStart) {
        this.chunkStart = chunkStart;
    }

    public Integer getChunkSize() {
        return chunkSize;
    }

    public void setChunkSize(Integer chunkSize) {
        this.chunkSize = chunkSize;
    }

    public String getDsNode() {
        return dsNode;
    }

    public void setDsNode(String dsNode) {
        this.dsNode = dsNode;
    }

    public String getDsPath() {
        return dsPath;
    }

    public void setDsPath(String dsPath) {
        this.dsPath = dsPath;
    }

    public String getChunkMd5() {
        return chunkMd5;
    }

    public void setChunkMd5(String chunkMd5) {
        this.chunkMd5 = chunkMd5;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public List<ReplicaData> getReplicaData() {
        return replicaData;
    }

    public void setReplicaData(List<ReplicaData> replicaData) {
        this.replicaData = replicaData;
    }


    public FileChunkMeta(String filename, Integer chunkNo, Long chunkStart, Integer chunkSize, String dsNode, String dsPath, String chunkMd5, Boolean completed, List<ReplicaData> replicaData) {
        this.filename = filename;
        this.chunkNo = chunkNo;
        this.chunkStart = chunkStart;
        this.chunkSize = chunkSize;
        this.dsNode = dsNode;
        this.dsPath = dsPath;
        this.chunkMd5 = chunkMd5;
        this.completed = completed;
        this.replicaData = replicaData;
    }
}
