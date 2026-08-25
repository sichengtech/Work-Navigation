package com.nav.model;

/**
 * 首页主题注册表。
 *
 * 新增主题时，只需要补充枚举项并提供对应 CSS 文件。
 */
public enum NavTheme {
    AURORA_GLASS("aurora-glass", "极光玻璃", "/css/themes/aurora-glass.css"),
    AMETHYST_CLASSIC("amethyst-classic", "紫晶经典", "/css/themes/amethyst-classic.css"),
    DEEP_TERMINAL("deep-terminal", "深空终端", "/css/themes/deep-terminal.css"),
    PINE_MORNING("pine-morning", "松林清晨", "/css/themes/pine-morning.css"),
    CYBER_GRID("cyber-grid", "赛博矩阵", "/css/themes/cyber-grid.css"),
    WARM_KRAFT("warm-kraft", "暖阳信笺", "/css/themes/warm-kraft.css");

    public static final NavTheme DEFAULT = AURORA_GLASS;

    private final String code;
    private final String displayName;
    private final String cssPath;

    NavTheme(String code, String displayName, String cssPath) {
        this.code = code;
        this.displayName = displayName;
        this.cssPath = cssPath;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCssPath() {
        return cssPath;
    }

    public static NavTheme resolve(String code) {
        if (code != null) {
            for (NavTheme theme : values()) {
                if (theme.code.equals(code)) {
                    return theme;
                }
            }
        }
        return DEFAULT;
    }
}
