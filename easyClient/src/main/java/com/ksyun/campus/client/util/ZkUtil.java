package com.ksyun.campus.client.util;

// import javax.annotation.PostConstruct;

public class ZkUtil {
    String zkConnectString = "localhost:2181"; // Zookeeper连接地址
    String servicePath = "/service/client";    // 服务注册路径
    String metaServerMasterPath = "/service/metaserver";  // MetaServer Master节点路径
    String dataServerMasterPath = "/service/dataserver";
    String instanceName = "instance1";         // 当前实例名称
    String instanceAddress = "127.0.0.1:8080"; // 当前实例地址

    private static final ZkUtil instance = new ZkUtil();
    static {
        try {
            instance.postCons();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // @PostConstruct
    public void postCons() throws Exception {
        // todo 初始化，与zk建立连接，注册监听路径，当配置有变化随时更新
    }
}
