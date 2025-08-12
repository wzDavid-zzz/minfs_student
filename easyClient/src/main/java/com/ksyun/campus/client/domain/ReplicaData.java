package com.ksyun.campus.client.domain;

public class ReplicaData {
    public String id;
    public String dsNode;
    public String path;
    public String md5;
    private Integer offset;
    private Integer length;

    @Override
    public String toString() {
        return "ReplicaData{" +
                "id='" + id + '\'' +
                ", dsNode='" + dsNode + '\'' +
                ", path='" + path + '\'' +
                ", md5='" + md5 + '\'' +
                ", offset=" + offset +
                ", length=" + length +
                '}';
    }

    public ReplicaData() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDsNode() {
        return dsNode;
    }

    public void setDsNode(String dsNode) {
        this.dsNode = dsNode;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getMd5() {
        return md5;
    }

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public Integer getOffset() {
        return offset;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }

    public Integer getLength() {
        return length;
    }

    public void setLength(Integer length) {
        this.length = length;
    }
}
