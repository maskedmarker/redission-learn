package org.example.learn.algo;

import org.redisson.Redisson;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.ClusterServersConfig;

import java.util.concurrent.TimeUnit;

public class RedLockDemo {
    public static void main(String[] args) {
        // 创建配置
        Config config = new Config();
        ClusterServersConfig clusterServersConfig = config.useClusterServers()
                .addNodeAddress("redis://127.0.0.1:7000")
                .addNodeAddress("redis://127.0.0.1:7001")
                .addNodeAddress("redis://127.0.0.1:7002");

        // 创建 Redisson 客户端
        RedissonClient redisson = Redisson.create(config);

        // 获取红锁
        RLock lock1 = redisson.getLock("lock1");
        RLock lock2 = redisson.getLock("lock2");
        RLock lock3 = redisson.getLock("lock3");
        // 将多个锁合成一个红锁
        RLock redLock = redisson.getRedLock(lock1, lock2, lock3);

        // 加锁，设置TTL为10秒
        boolean isLocked = false;
        try {
            isLocked = redLock.tryLock(100, 10, TimeUnit.SECONDS);
            if (isLocked) {
                // 执行业务逻辑
                System.out.println("RedLock acquired, executing business logic...");
            } else {
                System.out.println("Failed to acquire RedLock.");
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            if (isLocked) {
                // 释放锁
                redLock.unlock();
            }
        }

        // 关闭 Redisson 客户端
        redisson.shutdown();
    }
}