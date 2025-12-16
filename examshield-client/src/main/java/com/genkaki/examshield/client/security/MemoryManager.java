package com.genkaki.examshield.client.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.ref.Cleaner;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存管理器
 * 负责敏感数据的安全擦除
 */
public class MemoryManager {
    
    private static final Logger log = LoggerFactory.getLogger(MemoryManager.class);
    private static final Cleaner cleaner = Cleaner.create();
    
    // 跟踪需要清理的敏感数据
    private static final ConcurrentHashMap<Integer, byte[]> sensitiveData = new ConcurrentHashMap<>();
    private static int dataIdCounter = 0;
    
    /**
     * 注册敏感数据，返回数据ID用于后续清理
     */
    public static synchronized int registerSensitiveData(byte[] data) {
        int id = ++dataIdCounter;
        sensitiveData.put(id, data);
        log.debug("注册敏感数据: id={}, size={} bytes", id, data.length);
        return id;
    }
    
    /**
     * 安全擦除指定ID的敏感数据
     */
    public static void clearSensitiveData(int id) {
        byte[] data = sensitiveData.remove(id);
        if (data != null) {
            secureErase(data);
            log.debug("已安全擦除敏感数据: id={}", id);
        }
    }
    
    /**
     * 安全擦除所有注册的敏感数据
     */
    public static void clearAllSensitiveData() {
        for (byte[] data : sensitiveData.values()) {
            secureErase(data);
        }
        sensitiveData.clear();
        log.info("已清除所有敏感数据，共 {} 项", sensitiveData.size());
    }
    
    /**
     * 安全擦除字节数组
     * 用零覆盖内存内容
     */
    public static void secureErase(byte[] data) {
        if (data != null) {
            // 多次覆盖以确保数据彻底清除
            Arrays.fill(data, (byte) 0xFF);
            Arrays.fill(data, (byte) 0x00);
            Arrays.fill(data, (byte) 0xAA);
            Arrays.fill(data, (byte) 0x00);
        }
    }
    
    /**
     * 安全擦除字符数组 (用于密码)
     */
    public static void secureErase(char[] data) {
        if (data != null) {
            Arrays.fill(data, '\u0000');
        }
    }
    
    /**
     * 创建自动清理的敏感数据包装器
     * 当 wrapper 被垃圾回收时自动擦除数据
     */
    public static SensitiveDataWrapper wrapSensitiveData(byte[] data) {
        return new SensitiveDataWrapper(data);
    }
    
    /**
     * 敏感数据包装器
     * 实现 AutoCloseable 以支持 try-with-resources
     */
    public static class SensitiveDataWrapper implements AutoCloseable {
        private byte[] data;
        private final Cleaner.Cleanable cleanable;
        
        private SensitiveDataWrapper(byte[] data) {
            this.data = data;
            // 注册清理器，当对象被回收时自动擦除
            this.cleanable = cleaner.register(this, () -> {
                if (data != null) {
                    secureErase(data);
                    log.debug("自动擦除敏感数据: {} bytes", data.length);
                }
            });
        }
        
        public byte[] getData() {
            return data;
        }
        
        public int getLength() {
            return data != null ? data.length : 0;
        }
        
        @Override
        public void close() {
            if (data != null) {
                secureErase(data);
                data = null;
                cleanable.clean();
            }
        }
    }
    
    /**
     * 建议进行垃圾回收 (尽快回收敏感数据)
     */
    public static void suggestGC() {
        System.gc();
    }
}
