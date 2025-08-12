package com.ksyun.campus.client;

import com.ksyun.campus.client.util.Md5Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * @FileName Test
 * @Author WJW
 * @Date 2024/8/21 14:43
 * @Description
 */
public class Test {
    static EFileSystem fileSystem = new EFileSystem();
    private static final Logger logger = LogManager.getLogger(FSOutputStream.class);
    public static void main(String[] args) throws Exception {
        //创建文件夹
//         mkdir("/aaa");
//         mkdir("/bbb/ddd");
//         mkdir("/bbb/ddd/ccc");
//        创建文件
//         create("test1210.txt");
//        下载文件
//         open("test1210.txt");
//        System.out.println();
        //获取文件状态
        // getFileStats("test121.txt");
//        getFileStats("/bbb/test39.txt");
//        getFileStats("/bbb/test39.txt");
        //获取集群信息
        getClusterInfo();
//        getClusterInfo();
//        getClusterInfo();
        //获取目录信息
        // listFileStats("/bbb");
//        listFileStats("/bbb");
//        listFileStats("/bbb");
        //创建文件夹
        // mkdir("/aaa");
        // mkdir("/bbb/ddd");
        // mkdir("/bbb/ddd/ccc");

        // listFileStats("/bbb");
//        mkdir("/bbb");
        //删除文件
        // delete("/bbb/test120.txt");
    }

    public static void delete(String path) throws IOException {
        fileSystem.delete(path);
    }

    public static void mkdir(String path) throws IOException {
        fileSystem.mkdir(path);
    }

    private static void listFileStats(String path) throws Exception {
        fileSystem.listFileStats(path);
    }

    public static void getClusterInfo() throws Exception {
        fileSystem.getClusterInfo();
    }

    public static void getFileStats(String path) throws Exception {
        fileSystem.getFileStats(path);
    }

    public static void open(String path) throws Exception {
        FSInputStream open = fileSystem.open(path);
        int size = 120 * 1024 * 1024; // 49MB8
        byte[] byteArray = new byte[size];
        open.read(byteArray);
        logger.info("输出的文件流的Md5值"+Md5Util.getMd5(byteArray));
//        open.close();
    }

    public static void create(String path) throws Exception {

//        FSOutputStream fsOutputStream = new FSOutputStream(path, "default", realPath, dataServerClient,metaServerClient);
        FSOutputStream fsOutputStream = fileSystem.create(path);
        int size = 120 * 1024 * 1024; // 120MB
        byte[] byteArray = new byte[size];
        for (int i = 0; i < byteArray.length; i++) {
            byteArray[i] = (byte) (Math.random() * 256);
        }
        logger.info("写入的文件流的Md5值"+Md5Util.getMd5(byteArray));
        fsOutputStream.write(byteArray);
//        fsOutputStream.close();
    }

}
