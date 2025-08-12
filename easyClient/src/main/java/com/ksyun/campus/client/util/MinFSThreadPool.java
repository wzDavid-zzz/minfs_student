package com.ksyun.campus.client.util;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @FileName MinFSThreadPool
 * @Author WJW
 * @Date 2024/8/20 18:22
 * @Description
 */
public class MinFSThreadPool {
    public static ThreadPoolExecutor threadPoolExecutor;
    static {
        threadPoolExecutor = new ThreadPoolExecutor(8,15,60, TimeUnit.MINUTES, new LinkedBlockingQueue<>(),
                new ThreadPoolExecutor.DiscardOldestPolicy());
    }
}
