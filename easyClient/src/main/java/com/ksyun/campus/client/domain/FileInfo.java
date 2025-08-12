package com.ksyun.campus.client.domain;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;

public class FileInfo {
    private String fileName;
    private String filePath;
    private long fileSize;
    private Date lastModified;
    private boolean isDirectory;

    public FileInfo(Path path) throws IOException {
        File file = path.toFile();
        this.fileName = file.getName();
        this.filePath = file.getAbsolutePath();
        this.fileSize = file.length();
        this.lastModified = new Date(file.lastModified());
        this.isDirectory = file.isDirectory();
    }

    public String getFileName() {
        return fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public long getFileSize() {
        return fileSize;
    }

    public Date getLastModified() {
        return lastModified;
    }

    public boolean isDirectory() {
        return isDirectory;
    }

    @Override
    public String toString() {
        return "FileInfo{" +
                "fileName='" + fileName + '\'' +
                ", filePath='" + filePath + '\'' +
                ", fileSize=" + fileSize +
                ", lastModified=" + lastModified +
                ", isDirectory=" + isDirectory +
                '}';
    }

    public static void main(String[] args) {
        try {
            Path filePath = Paths.get("D:\\Desktop\\2025graduation_project\\2021级硕士盲审低于80分的盲审意见.xlsx");
            FileInfo fileInfo = new FileInfo(filePath);
            System.out.println(fileInfo);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}