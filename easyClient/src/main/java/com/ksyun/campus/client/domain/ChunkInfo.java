package com.ksyun.campus.client.domain;

import java.io.InputStream;

/**
 * @FileName ChunkInfo
 * @Author WJW
 * @Date 2024/8/20 18:28
 * @Description
 */
public class ChunkInfo {
    private InputStream inputStream;
    private int offset;
    private int len;
    private String realPath;

    public ChunkInfo(InputStream inputStream, int offset, int len, String realPath) {
        this.inputStream = inputStream;
        this.offset = offset;
        this.len = len;
        this.realPath = realPath;
    }

    public InputStream getInputStream() {
        return inputStream;
    }

    public void setInputStream(InputStream inputStream) {
        this.inputStream = inputStream;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    public int getLen() {
        return len;
    }

    public void setLen(int len) {
        this.len = len;
    }

    public String getRealPath() {
        return realPath;
    }

    public void setRealPath(String realPath) {
        this.realPath = realPath;
    }
}
