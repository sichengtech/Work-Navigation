package com.nav.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.nav.config.AdminConfig;
import com.nav.model.Category;
import com.nav.model.EnvUrl;
import com.nav.model.NavData;
import com.nav.model.NavItem;
import com.nav.model.NavTheme;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 导航数据核心业务服务
 *
 * 职责：
 * 1. 启动时检查并加载外部 JSON 数据文件，不存在则从 JAR 内复制默认数据
 * 2. 提供导航数据的增删改查 API
 * 3. 所有修改操作自动排序并同步到外部 JSON 文件
 *
 * 数据流：外部 JSON 文件 ↔ 内存对象 ↔ 前台/后台展示
 */
@Service
public class NavService {

    private static final Logger log = LoggerFactory.getLogger(NavService.class);

    private final AdminConfig adminConfig;

    /** Jackson 的 ObjectMapper，用于 JSON 序列化/反序列化 */
    private final ObjectMapper objectMapper;

    /** 内存中的导航数据对象 */
    private NavData navData;

    public NavService(AdminConfig adminConfig, ObjectMapper objectMapper) {
        this.adminConfig = adminConfig;
        this.objectMapper = objectMapper;
    }

    /**
     * 初始化加载导航数据
     *
     * @PostConstruct 在 Spring 依赖注入完成后自动调用。
     * 逻辑：
     * 1. 检查外部 data/nav-data.json 是否存在
     * 2. 不存在 → 从 JAR 内部的 classpath:/data/nav-data.json 复制到外部路径
     * 3. 存在   → 直接加载
     * 4. 加载完成后按 sort 字段对三级数据排序
     */
    @PostConstruct
    public void init() {
        File externalFile = new File(adminConfig.getDataFile());
        if (!externalFile.exists()) {
            log.info("外部数据文件不存在，从 JAR 内复制默认数据: {}", externalFile.getAbsolutePath());
            // 确保父目录存在
            File parentDir = externalFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            // 从 JAR 内部读取默认数据文件，写入外部路径
            try (InputStream in = getClass().getResourceAsStream("/data/nav-data.json");
                 OutputStream out = new FileOutputStream(externalFile)) {
                if (in == null) {
                    // JAR 内也没有默认数据时，创建一个空数据结构
                    log.error("JAR 内默认数据文件不存在，创建空数据");
                    objectMapper.writerWithDefaultPrettyPrinter().writeValue(externalFile, new NavData());
                } else {
                    byte[] buf = new byte[4096];
                    int len;
                    while ((len = in.read(buf)) > 0) {
                        out.write(buf, 0, len);
                    }
                }
            } catch (IOException e) {
                log.error("初始化数据文件失败", e);
                throw new RuntimeException("初始化数据文件失败", e);
            }
        }
        // 加载外部文件到内存
        loadFromFile(externalFile);
        log.info("导航数据加载完成，共 {} 个分类",
                navData.getDatas() != null ? navData.getDatas().size() : 0);
    }

    /**
     * 从 JSON 文件读取数据到内存
     */
    private void loadFromFile(File file) {
        try {
            navData = objectMapper.readValue(file, NavData.class);
        } catch (IOException e) {
            log.error("读取数据文件失败，使用空数据", e);
            navData = new NavData();
            navData.setDatas(new ArrayList<>());
        }
        if (navData.getDatas() == null) {
            navData.setDatas(new ArrayList<>());
        }
        // 加载后自动排序
        sortAll();
    }

    /**
     * 将内存数据同步写入外部 JSON 文件
     *
     * 在每次增删改操作后调用，先排序再写入，保证 JSON 中数据有序。
     */
    private void syncToFile() {
        sortAll();
        try {
            objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
            objectMapper.writeValue(new File(adminConfig.getDataFile()), navData);
        } catch (IOException e) {
            log.error("写入数据文件失败", e);
        }
    }

    /**
     * 对三级数据按 sort 字段从小到大排序
     *
     * 排序范围：
     * - 分类列表（Category.sort）
     * - 导航项列表（NavItem.sort）
     * - 环境地址列表（EnvUrl.sort）
     */
    private void sortAll() {
        if (navData.getDatas() == null) return;
        navData.getDatas().sort(Comparator.comparingInt(Category::getSort));
        for (Category cat : navData.getDatas()) {
            if (cat.getList() == null) continue;
            cat.getList().sort(Comparator.comparingInt(NavItem::getSort));
            for (NavItem item : cat.getList()) {
                if (item.getItems() == null) continue;
                item.getItems().sort(Comparator.comparingInt(EnvUrl::getSort));
            }
        }
    }

    // ==================== 查询方法 ====================

    /** 获取完整导航数据（含站点配置） */
    public NavData getData() {
        return navData;
    }

    /** 获取分类列表 */
    public List<Category> getCategories() {
        if (navData.getDatas() == null) {
            return Collections.emptyList();
        }
        return navData.getDatas();
    }

    // ==================== 站点配置 ====================

    /** 保存站点配置（标题/副标题/页脚/首页主题） */
    public void saveSiteConfig(String title, String subtitle, String footer) {
        saveSiteConfig(title, subtitle, footer, null);
    }

    /** 保存站点配置（标题/副标题/页脚/首页主题） */
    public void saveSiteConfig(String title, String subtitle, String footer, String theme) {
        if (title != null) navData.setSiteTitle(title);
        if (subtitle != null) navData.setSiteSubtitle(subtitle);
        if (footer != null) navData.setSiteFooter(footer);
        if (theme != null) navData.setSiteTheme(NavTheme.resolve(theme).getCode());
        syncToFile();
    }

    // ==================== 分类操作 ====================

    /** 添加新分类，自动分配排序序号 */
    public void addCategory(String name) {
        Category category = new Category();
        category.setName(name);
        category.setList(new ArrayList<>());
        // 获取当前最大 sort 值 +1，保证新分类排在最后
        int maxSort = navData.getDatas().stream().mapToInt(Category::getSort).max().orElse(0);
        category.setSort(maxSort + 1);
        navData.getDatas().add(category);
        syncToFile();
    }

    /** 删除指定分类（按列表索引） */
    public void deleteCategory(int categoryIndex) {
        if (categoryIndex >= 0 && categoryIndex < navData.getDatas().size()) {
            navData.getDatas().remove(categoryIndex);
            syncToFile();
        }
    }

    /** 更新分类的名称和排序序号 */
    public void updateCategory(int categoryIndex, String name, int sort) {
        if (categoryIndex >= 0 && categoryIndex < navData.getDatas().size()) {
            Category cat = navData.getDatas().get(categoryIndex);
            cat.setName(name);
            cat.setSort(sort);
            syncToFile();
        }
    }

    // ==================== 导航项操作 ====================

    /**
     * 新增导航项
     *
     * 如果同一分类下已存在同名导航项则覆盖（更新）。
     * 保存前自动移除空 URL 的环境地址行。
     */
    public void saveItem(int categoryIndex, NavItem item) {
        List<Category> categories = navData.getDatas();
        if (categoryIndex < 0 || categoryIndex >= categories.size()) {
            return;
        }
        Category category = categories.get(categoryIndex);
        if (category.getList() == null) {
            category.setList(new ArrayList<>());
        }
        if (item.getItems() == null) {
            item.setItems(new ArrayList<>());
        }
        // 移除空 URL 的行（用户填写时留空的行自动忽略）
        item.getItems().removeIf(e -> e.getUrl() == null || e.getUrl().trim().isEmpty());

        // 按名称匹配，已存在则更新，不存在则新增
        boolean updated = false;
        for (int i = 0; i < category.getList().size(); i++) {
            if (category.getList().get(i).getName().equals(item.getName())) {
                category.getList().set(i, item);
                updated = true;
                break;
            }
        }
        if (!updated) {
            category.getList().add(item);
        }
        syncToFile();
    }

    /**
     * 更新指定导航项（按分类索引 + 导航项索引）
     *
     * 与 saveItem 的区别是：此方法按索引定位而非名称匹配。
     */
    public void updateItem(int categoryIndex, int itemIndex, NavItem item) {
        List<Category> categories = navData.getDatas();
        if (categoryIndex < 0 || categoryIndex >= categories.size()) {
            return;
        }
        Category category = categories.get(categoryIndex);
        if (itemIndex >= 0 && itemIndex < category.getList().size()) {
            if (item.getItems() != null) {
                item.getItems().removeIf(e -> e.getUrl() == null || e.getUrl().trim().isEmpty());
            }
            category.getList().set(itemIndex, item);
            syncToFile();
        }
    }

    /** 删除指定导航项 */
    public void deleteItem(int categoryIndex, int itemIndex) {
        List<Category> categories = navData.getDatas();
        if (categoryIndex >= 0 && categoryIndex < categories.size()) {
            Category category = categories.get(categoryIndex);
            if (itemIndex >= 0 && itemIndex < category.getList().size()) {
                category.getList().remove(itemIndex);
                syncToFile();
            }
        }
    }
}
