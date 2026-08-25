package com.nav.model;

import java.util.List;

/**
 * 导航项模型
 *
 * 对应每个具体的导航目标。支持两种形态：
 * 1. 二级链接（直达）：填写 url 字段，前台显示为可点击的名称
 * 2. 三级链接（环境分组）：填写 items 数组，前台显示名称 + 多个环境标签
 *
 * 两种形态互斥，url 优先级高于 items（url 有值时前台忽略 items）。
 */
public class NavItem {

    /** 导航名称，前台展示的名称文字 */
    private String name;

    /** 排序序号，数字越小排越前 */
    private int sort;

    /**
     * 直达地址（二级链接）
     * 填写后前台直接渲染为可点击的链接，忽略 items 中的多环境地址。
     */
    private String url;

    /** 导航说明，在名称下方显示灰色说明文字，支持 title 悬浮查看全文 */
    private String instruction;

    /**
     * 环境地址列表（三级链接）
     * 每个元素是一个"环境名 + URL"对，前台渲染为多个标签。
     * 未填写 url 时使用此字段。
     */
    private List<EnvUrl> items;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getSort() {
        return sort;
    }

    public void setSort(int sort) {
        this.sort = sort;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getInstruction() {
        return instruction;
    }

    public void setInstruction(String instruction) {
        this.instruction = instruction;
    }

    public List<EnvUrl> getItems() {
        return items;
    }

    public void setItems(List<EnvUrl> items) {
        this.items = items;
    }
}
