package com.base.common.aspect;

/**
 * 请求URL与菜单路由URL转换规则
 * 作用：将后端API接口URL转换为前端菜单路由URL，用于数据权限匹配
 */
public enum UrlMatchEnum {

    CGFORM_DATA("/online/cgform/api/getData/", "/online/cgformList/"),
    CGFORM_EXCEL_DATA("/online/cgform/api/exportXls/", "/online/cgformList/"),
    CGFORM_TREE_DATA("/online/cgform/api/getTreeData/", "/online/cgformList/"),
    CGREPORT_DATA("/online/cgreport/api/getColumnsAndData/", "/online/cgreport/"),
    CGREPORT_EXCEL_DATA("/online/cgreport/api/exportXls/", "/online/cgreport/");

    /**
     * 后端请求URL前缀
     */
    private final String url;

    /**
     * 前端菜单路由URL前缀
     */
    private final String matchUrl;

    UrlMatchEnum(String url, String matchUrl) {
        this.url = url;
        this.matchUrl = matchUrl;
    }

    /**
     * 根据接口URL获取对应的菜单路由URL
     * @param url 后端接口URL
     * @return 前端菜单路由URL
     */
    public static String getMatchResultByUrl(String url) {
        for (UrlMatchEnum matchEnum : values()) {
            if (url.contains(matchEnum.url)) {
                return url.replace(matchEnum.url, matchEnum.matchUrl);
            }
        }
        return null;
    }
}