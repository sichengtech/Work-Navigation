package com.nav.model;

/**
 * 环境地址对模型
 *
 * 对应三级导航结构中最底层的"环境 + URL"组合。
 * 如：{ "env": "生产环境", "url": "https://xxx.com", "sort": 1 }
 *
 * 前台渲染为蓝色标签，点击可打开对应地址。
 */
public class EnvUrl {

    /** 环境名称，如"生产环境"、"测试环境"、"官网前台"等 */
    private String env;

    /** 具体 URL 地址 */
    private String url;

    /** 排序序号，同一导航项内数字越小排越前 */
    private int sort;

    public EnvUrl() {
    }

    public EnvUrl(String env, String url) {
        this.env = env;
        this.url = url;
    }

    public String getEnv() {
        return env;
    }

    public void setEnv(String env) {
        this.env = env;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public int getSort() {
        return sort;
    }

    public void setSort(int sort) {
        this.sort = sort;
    }
}
