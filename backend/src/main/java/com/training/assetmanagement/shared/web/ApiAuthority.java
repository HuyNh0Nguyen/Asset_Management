package com.training.assetmanagement.shared.web;

// Biểu thức @PreAuthorize dùng chung.
// Dùng hằng String (không dùng enum) vì annotation chỉ nhận hằng lúc biên dịch - cùng lý do với ApiPath
public final class ApiAuthority {

    public static final String ORG_MANAGE = "hasAuthority('ORG_MANAGE')";
    public static final String USER_MANAGE = "hasAuthority('USER_MANAGE')";
    public static final String ORG_OR_USER_MANAGE = "hasAnyAuthority('ORG_MANAGE', 'USER_MANAGE')";
    public static final String ROLE_MANAGE = "hasAuthority('ROLE_MANAGE')";
    public static final String ROLE_OR_USER_MANAGE = "hasAnyAuthority('ROLE_MANAGE', 'USER_MANAGE')";
    public static final String CATALOG_MANAGE = "hasAuthority('CATALOG_MANAGE')";
    public static final String ASSET_VIEW = "hasAuthority('ASSET_VIEW')";
    public static final String ASSET_CREATE = "hasAuthority('ASSET_CREATE')";
    public static final String ASSET_TECH_EDIT = "hasAuthority('ASSET_TECH_EDIT')";
    public static final String ASSET_FINANCE_EDIT = "hasAuthority('ASSET_FINANCE_EDIT')";

    private ApiAuthority() {}
}
