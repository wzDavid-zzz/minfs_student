package com.ksyun.campus.client.common.constant;


public class ZKConstant {
    public static String ZKIP = "127.0.0.1";
    public static int PORT = 2181;
    public static String ROOT_PATH = "services";
    public static String ZK_ADDRESS = ZKIP + ":" +PORT;
    public static void main(String [] args) {
        System.out.println(ZK_ADDRESS);
    }
}
