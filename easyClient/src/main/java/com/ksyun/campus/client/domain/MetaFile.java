package com.ksyun.campus.client.domain;


import java.util.List;

/**
 * 文件元数据信息
 * @author tuxuan
 */

public class MetaFile {

    private String fileName;
    private Long fileSize;
    /**
     * 直接父目录
     **/
    private String directory;
    private Boolean completed;
    /**
     * 修改时间戳
     */
    private long mtime;
    private FileType fileType;
    private List<FileChunkMeta> chunks;

    public MetaFile() {
    }

    public MetaFile(String fileName, Long fileSize, String directory, Boolean completed, long mtime, FileType fileType, List<FileChunkMeta> chunks) {
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.directory = directory;
        this.completed = completed;
        this.mtime = mtime;
        this.fileType = fileType;
        this.chunks = chunks;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getDirectory() {
        return directory;
    }

    public void setDirectory(String directory) {
        this.directory = directory;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public long getMtime() {
        return mtime;
    }

    public void setMtime(long mtime) {
        this.mtime = mtime;
    }

    public FileType getFileType() {
        return fileType;
    }

    public void setFileType(FileType fileType) {
        this.fileType = fileType;
    }

    public List<FileChunkMeta> getChunks() {
        return chunks;
    }

    public void setChunks(List<FileChunkMeta> chunks) {
        this.chunks = chunks;
    }
}
