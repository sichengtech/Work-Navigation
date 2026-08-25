package com.nav.model;

import java.util.List;

/**
 * 导航分类模型
 *
 * 对应 JSON 中 datas[] 数组的每个元素，如"业务系统入口"、"外部工具"等。
 * sort 字段控制分类在前台的显示顺序，可在后台编辑。
 */
public class Category {

    /** 分类名称，如"业务系统入口"、"外部工具" */
    private String name;

    /** 排序序号，数字越小排越前 */
    private int sort;

    /** 该分类下的导航项列表 */
    private List<NavItem> list;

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

    public List<NavItem> getList() {
        return list;
    }

    public void setList(List<NavItem> list) {
        this.list = list;
    }
}
