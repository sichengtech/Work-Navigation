package com.nav.model;

import java.util.List;

/**
 * 根数据模型 — 对应 JSON 文件的最外层结构
 *
 * 包含站点配置信息（标题/副标题/页脚）以及所有导航分类数据。
 * 这些字段都在管理后台的"站点设置"面板中可编辑。
 */
public class NavData {

    /** 站点标题，显示在浏览器标签和页面顶部大标题，默认"工作导航" */
    private String siteTitle = "工作导航";

    /** 副标题，显示在顶部标题栏右侧，默认"研发团队内部系统导航" */
    private String siteSubtitle = "研发团队内部系统导航";

    /** 页脚文字，显示在页面底部，默认"研发工作导航" */
    private String siteFooter = "研发工作导航";

    /** 首页主题，默认"极光玻璃" */
    private String siteTheme = NavTheme.DEFAULT.getCode();

    /** 导航分类列表，每个分类包含名称、排序号和导航项列表 */
    private List<Category> datas;

    public String getSiteTitle() {
        return siteTitle;
    }

    public void setSiteTitle(String siteTitle) {
        this.siteTitle = siteTitle;
    }

    public String getSiteSubtitle() {
        return siteSubtitle;
    }

    public void setSiteSubtitle(String siteSubtitle) {
        this.siteSubtitle = siteSubtitle;
    }

    public String getSiteFooter() {
        return siteFooter;
    }

    public void setSiteFooter(String siteFooter) {
        this.siteFooter = siteFooter;
    }

    public String getSiteTheme() {
        return siteTheme;
    }

    public void setSiteTheme(String siteTheme) {
        this.siteTheme = siteTheme;
    }

    public List<Category> getDatas() {
        return datas;
    }

    public void setDatas(List<Category> datas) {
        this.datas = datas;
    }
}
