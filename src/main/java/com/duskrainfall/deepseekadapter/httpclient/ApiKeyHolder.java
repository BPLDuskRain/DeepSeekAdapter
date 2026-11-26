package com.duskrainfall.deepseekadapter.httpclient;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 从文件读取、写入、持有APIKEY，明文不加密
 */
public final class ApiKeyHolder {
    /**
     * 默认密钥文件：~/.deepseekadapter/api-keys.properties
     * 取不到时退回当前工作目录，此时路径会随启动方式变化
     */
    private static final Path DEFAULT_PATH = Path.of(
            System.getProperty("user.home", "."), ".deepseekadapter", "api-keys.properties")
            .toAbsolutePath().normalize();

    private static final String FILE_COMMENT = "DeepSeek API keys";

    private static final ConcurrentHashMap<String, String> API_KEY_MAP = new ConcurrentHashMap<>();

    private static volatile Path path = DEFAULT_PATH;

    private ApiKeyHolder() {}

    /**
     *  只返回拷贝，防止修改
     */
    synchronized public static Set<String> getApiKeyNameSet() {
        load();
        return Set.copyOf(API_KEY_MAP.keySet());
    }

    /**
     *  按名称读取，原始密钥仅包内可见
     */
    synchronized static String getApiKey(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("密钥名称不能为空值或空白");
        load();
        String apiKey = API_KEY_MAP.get(name.trim());
        if (apiKey == null) throw new IllegalArgumentException("不存在的密钥名称：" + name);
        return apiKey;
    }

    public static Path getFile() {
        return path;
    }
    /**
     * 指定密钥文件并立刻重新加载；传 null 报错
     * 需在任何 HttpSender 构造之前调用
     */
    synchronized public static void setFileAndReload(Path file) {
        if (file == null) throw new IllegalArgumentException("密钥文件路径不能为空");
        path = file.toAbsolutePath().normalize();
        load();
    }

    /**
     * 新增/更新密钥并立刻刷新到文件
     */
    synchronized public static void putApiKey(String name, String apiKey) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("密钥名称不能为空值或空白");
        if (apiKey == null || apiKey.isBlank()) throw new IllegalArgumentException("密钥不能为空值或空白");

        load();
        API_KEY_MAP.put(name.trim(), apiKey.trim());
        save();
    }

    /**
     * 删除密钥并立刻刷新到文件
     */
    synchronized public static void removeApiKey(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("密钥名称不能为空值或空白");
        load();
        String removed = API_KEY_MAP.remove(name.trim());
        if (removed != null) save();
    }

    /**
     * MAP写回文件，覆盖原文件
     */
    synchronized public static void save() {
        Properties props = new Properties();
        for (Map.Entry<String, String> e : API_KEY_MAP.entrySet()) {
            props.setProperty(e.getKey(), e.getValue());
        }

        // 先写临时文件再原子替换
        Path tmp = null;
        try {
            Path parent = path.getParent();
            if (parent == null) throw new IllegalArgumentException("路径异常：" + path);

            Files.createDirectories(parent);
            tmp = Files.createTempFile(parent, "api-key-", ".tmp");

            try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                props.store(writer, FILE_COMMENT);
            }

            try {
                Files.move(tmp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException e) {
            if (tmp != null) {
                try {
                    Files.deleteIfExists(tmp);
                } catch (IOException ignored) {}
            }
            throw new UncheckedIOException("保存API密钥文件失败：" + path, e);
        }
    }

    /**
     * 文件不存在时视为空
     */
    synchronized public static void load() {
        Properties props = new Properties();

        // 文件存在：解析为props
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                props.load(reader);
            } catch (IOException e) {
                throw new UncheckedIOException("读取API密钥文件失败：" + path, e);
            }
        }

        // 文件存在载入内存，不存在则清空MAP
        API_KEY_MAP.clear();
        for (String name : props.stringPropertyNames()) {
            if (name == null || name.isBlank()) continue;
            String value = props.getProperty(name);
            if (value == null || value.isBlank()) continue;

            API_KEY_MAP.put(name.trim(), value.trim());
        }
    }

}
