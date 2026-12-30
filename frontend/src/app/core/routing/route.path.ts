// Đoạn đường dẫn dùng trong khai báo route
export enum RoutePath {
    LOGIN = 'login',
    CHANGE_PASSWORD = 'change-password',
    DEV_TOOLS = 'dev-tools',
    PROBES = 'probes',
    ATTRIBUTE_FORM = 'attribute-form',
    ORGANIZATION = 'organization',
    ORG_UNITS = 'org-units',
    RANKS = 'ranks',
    USERS = 'users',
    ROLES = 'roles',
    ROLE_DETAIL = ':id',
    ME = 'me',
    NOTIFICATIONS = 'notifications',
    CATALOG = 'catalog',
    ASSET_TYPES = 'asset-types',
    SUPPLIERS = 'suppliers',
    ASSETS = 'assets',
    BATCHES = 'batches',
    NEW = 'new',
    EDIT = 'edit',
}

// Đường dẫn tuyệt đối dùng khi điều hướng
export enum AppUrl {
    HOME = '/',
    LOGIN = '/login',
    CHANGE_PASSWORD = '/change-password',
    PROBES = '/dev-tools/probes',
    ATTRIBUTE_FORM = '/dev-tools/attribute-form',
    ORG_UNITS = '/organization/org-units',
    RANKS = '/organization/ranks',
    USERS = '/users',
    ROLES = '/roles',
    ROLE_NEW = '/roles/new',
    MY_ACCOUNT = '/me',
    NOTIFICATIONS = '/notifications',
    ASSET_TYPES = '/catalog/asset-types',
    SUPPLIERS = '/catalog/suppliers',
    ASSETS = '/assets',
    ASSET_NEW = '/assets/new',
    BATCHES = '/assets/batches',
    BATCH_NEW = '/assets/batches/new',
}

// Khóa query param dùng chung
export enum QueryParamKey {
    RETURN_URL = 'returnUrl',
    SEARCH = 'q',
    ORG_UNIT_ID = 'orgUnitId',
    ROLE_ID = 'roleId',
    STATUS = 'status',
    PAGE = 'page',
    SIZE = 'size',
    SORT = 'sort',
    UNREAD = 'unread',
    TAB = 'tab',
    ASSET_TYPE_ID = 'assetTypeId',
    MANAGING_UNIT_ID = 'managingUnitId',
    SUPPLIER_ID = 'supplierId',
    WARRANTY_FROM = 'warrantyFrom',
    WARRANTY_TO = 'warrantyTo',
    // Lặp: attr=<mã>:<EQ|CONTAINS>:<giá trị>
    ATTR = 'attr',
    FINANCE_RECORDED = 'financeRecorded',
}

// Khóa route data dùng chung
export enum RouteDataKey {
    PERMISSION = 'permission',
}

// Khóa tham số đường dẫn
export enum RouteParamKey {
    ID = 'id',
}

// Đoạn tham số trong khai báo route: RouteParamKey.ID -> ':id' (khớp paramMap.get(RouteParamKey.ID))
export function routeParam(key: RouteParamKey): string {
    return `:${key}`;
}