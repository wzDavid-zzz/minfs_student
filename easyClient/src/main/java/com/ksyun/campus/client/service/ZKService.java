package com.ksyun.campus.client.service;

import com.ksyun.campus.client.common.constant.DataServerConstant;
import com.ksyun.campus.client.common.constant.MetaServerConstant;
import com.ksyun.campus.client.common.constant.ZKConstant;
import com.ksyun.campus.client.domain.ClusterInfo;
import com.ksyun.campus.client.domain.DataServerMsg;
import com.ksyun.campus.client.domain.MetaServerMsg;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.apache.curator.x.discovery.ServiceDiscovery;
import org.apache.curator.x.discovery.ServiceDiscoveryBuilder;
import org.apache.curator.x.discovery.ServiceInstance;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * ZK服务负责拉区ds和ms的信息
 */
public class ZKService {

    private static final AtomicInteger counter = new AtomicInteger(0);
    private static CuratorFramework client;
    private static ServiceDiscovery<Map> serviceDiscovery;
    private static final Logger logger = LogManager.getLogger(ZKService.class);

    static {
        client = CuratorFrameworkFactory.newClient(ZKConstant.ZK_ADDRESS, new ExponentialBackoffRetry(1000, 3));
        client.start();

        serviceDiscovery = ServiceDiscoveryBuilder.builder(Map.class)
                .client(client)
                .basePath(ZKConstant.ROOT_PATH)
                .build();
        try {
            serviceDiscovery.start();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    /***
     * 服务发现
     * @return
     * @throws Exception
     */
    public static List<ServiceInstance<Map>> getDslist(String applicationName) throws Exception {
        Collection<ServiceInstance<Map>> serviceInstances = serviceDiscovery.queryForInstances(applicationName);
        return serviceInstances.stream().collect(Collectors.toList());
    }

    /***
     * 获取集群信息
     * @return
     */
    public static ClusterInfo getClusterInfo() throws Exception {
        ClusterInfo clusterInfo = new ClusterInfo();
        List<DataServerMsg> dataServers = getDataServers();
        MetaServerMsg masterMeraServer = getMetaServerUrl(true);
        MetaServerMsg slaveMeraServer = getMetaServerUrl(false);
        clusterInfo.setDataServer(dataServers);
        clusterInfo.setMasterMetaServer(masterMeraServer);
        clusterInfo.setSlaveMetaServer(slaveMeraServer);
        return clusterInfo;
    }

    /**
     * 获取MetaServer的节点信息
     * @return
     */
    public static MetaServerMsg getMetaServerUrl(boolean isMaster) throws Exception {
        List<ServiceInstance<Map>> dslist = getDslist(MetaServerConstant.SERVER_NAME);
        List<MetaServerMsg> collect = dslist.stream().filter(map -> {
            boolean b = isMaster ? (Integer) map.getPayload().get("master") == 1 : (Integer) map.getPayload().get("master") == 0;
            return b;
        }).map(
                map -> {
                    MetaServerMsg metaServerMsg = new MetaServerMsg();
                    metaServerMsg.setHost(Optional.ofNullable(map.getAddress()).orElse(""));
                    metaServerMsg.setPort(map.getPort());
                    return metaServerMsg;
                }
        ).collect(Collectors.toList());
        return collect.isEmpty() ?  new MetaServerMsg() : collect.get(0);
    }

    /**
     * 获取所有的DataServers
     * @return
     * @throws Exception
     */
    public static List<DataServerMsg> getDataServers() throws Exception {
        List<ServiceInstance<Map>> dslist = getDslist(DataServerConstant.SERVER_NAME);
        List<DataServerMsg> collect = dslist.stream().map(
                map -> {
                    DataServerMsg dataServerMsg = new DataServerMsg();
                    dataServerMsg.setHost( Optional.ofNullable(map.getAddress()).orElse(""));
                    dataServerMsg.setPort(map.getPort());
                    dataServerMsg.setCapacity((Integer) Optional.ofNullable(map.getPayload().get("capacity")).orElse(0));
                    dataServerMsg.setFileTotal((Integer) Optional.ofNullable(map.getPayload().get("fileTotal")).orElse(0));
                    dataServerMsg.setUseCapacity((Integer) Optional.ofNullable(map.getPayload().get("useCapacity")).orElse(0));
                    return dataServerMsg;
                }
        ).collect(Collectors.toList());
        return collect;
    }

    /**
     * 负载均衡轮询获取一个MetaServer的节点信息
     *
     * @return DataServerMsg
     * @throws Exception
     */
    public static DataServerMsg getDataServer() throws Exception {
        List<DataServerMsg> dataServers = getDataServers();
        if (dataServers.isEmpty()) {
            throw new RuntimeException("No available DataServer found");
        }
        // 使用AtomicInteger来确保线程安全的轮询选择
        int index = counter.getAndIncrement() % dataServers.size();
        return dataServers.get(index);
    }

    public static String getDataServerURL() throws Exception {
        DataServerMsg dataServer = getDataServer();
        return dataServer.getHost() + ":" + dataServer.getPort();
    }

    public static String getMetaServerURL() throws Exception {
        MetaServerMsg metaServerUrl = getMetaServerUrl(true);
        return metaServerUrl.getHost() + ":" + metaServerUrl.getPort();
    }

    public static void main(String [] args) throws Exception {
        System.out.println("11" + 12);
        ZKService.getDslist("data-server");
    }
}
