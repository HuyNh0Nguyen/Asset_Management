package com.training.assetmanagement.shared.web;

// Đường dẫn HTTP dùng chung.
// Dùng hằng String (không dùng enum) vì annotation mapping chỉ nhận hằng lúc biên dịch.
public final class ApiPath {

    // ---------- Tiền tố, ký tự đại diện ----------
    public static final String API = "/api";
    public static final String ALL_SUBPATHS = "/**";

    // ---------- Gốc tài nguyên: Gắn ở @RequestMapping của controller ----------
    public static final String AUTH = API + "/auth";
    public static final String ME = API + "/me";
    public static final String ORG_UNITS = API + "/org-units";
    public static final String RANKS = API + "/ranks";
    public static final String USERS = API + "/users";
    public static final String ROLES = API + "/roles";
    public static final String PERMISSIONS = API + "/permissions";
    public static final String ASSET_TYPES = API + "/asset-types";
    public static final String SUPPLIERS = API + "/suppliers";
    public static final String ASSETS = API + "/assets";
    public static final String BATCHES = API + "/batches";
    public static final String NOTIFICATIONS = API + "/notifications";
    public static final String DEV = API + "/dev";
    public static final String DEV_STORAGE_PROBES = DEV + "/storage/probes";
    public static final String DEV_EMAIL_PROBES = DEV + "/email/probes";

    // ---------- Đoạn con: Gắn ở @GetMapping/@PostMapping ----------
    // Xác thực
    public static final String LOGIN = "/login";
    public static final String LOGOUT = "/logout";
    public static final String CHANGE_PASSWORD = "/change-password";

    // Danh mục
    public static final String ASSET_TYPE_ATTRIBUTES = "/{assetTypeId}/attributes";
    public static final String ASSET_TYPE_ATTRIBUTE = ASSET_TYPE_ATTRIBUTES + "/{attributeId}";
    public static final String ASSET_TYPE_ATTRIBUTE_USAGE = ASSET_TYPE_ATTRIBUTE + "/usage";
    public static final String ASSET_TYPE_ATTRIBUTE_DEACTIVATE = ASSET_TYPE_ATTRIBUTE + "/deactivate";
    public static final String ASSET_TYPE_ATTRIBUTE_REACTIVATE = ASSET_TYPE_ATTRIBUTE + "/reactivate";
    // Danh sách rút gọn cho bộ chọn
    public static final String OPTIONS = "/options";

    // Công cụ dev
    public static final String PROBE_URL = "/{probeId}/url";

    // Dùng chung cho các tài nguyên
    public static final String BY_ID = "/{id}";
    public static final String TREE = "/tree";
    public static final String DEACTIVATION_CHECK = BY_ID + "/deactivation-check";
    public static final String DEACTIVATE = BY_ID + "/deactivate";
    public static final String REACTIVATE = BY_ID + "/reactivate";
    public static final String RESET_PASSWORD = BY_ID + "/reset-password";
    public static final String AVATAR = "/avatar";
    public static final String USER_AVATAR = BY_ID + AVATAR;
    public static final String UNIT_CHANGE_CHECK = BY_ID + "/unit-change-check";

    // Tổ chức
    public static final String DELETION_CHECK = BY_ID + "/deletion-check";
    public static final String MOVE = BY_ID + "/move";
    public static final String MOVE_CHECK = BY_ID + "/move-check";
    public static final String HEAD_CANDIDATES = BY_ID + "/head-candidates";

    // Tài sản: Đơn vị quản lý người gọi được nhập vào (khai trước BY_ID)
    public static final String MANAGING_UNIT_OPTIONS = "/managing-unit-options";
    public static final String FINANCE = BY_ID + "/finance";

    // Thông báo (khai sau BY_ID - Java cầm tham chiếu tới hằng khai phía dưới)
    public static final String UNREAD_COUNT = "/unread-count";
    public static final String MARK_READ = BY_ID + "/read";
    public static final String READ_ALL = "/read-all";

    // ---------- Đường dẫn đầy đủ: Dùng ngoài controller (security, OpenAPI) ----------
    public static final String AUTH_LOGIN = AUTH + LOGIN;
    public static final String AUTH_LOGOUT = AUTH + LOGOUT;
    public static final String AUTH_CHANGE_PASSWORD = AUTH + CHANGE_PASSWORD;
    public static final String API_DOCS = API + "/v3/api-docs";
    public static final String SWAGGER_UI = API + "/swagger-ui";
    public static final String SWAGGER_UI_ENTRY = API + "/docs";
    public static final String ACTUATOR_HEALTH = "/actuator/health";
    public static final String ERROR = "/error";

    private ApiPath() {}
}
