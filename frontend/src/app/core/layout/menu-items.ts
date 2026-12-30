import { AppUrl } from "@core/routing/route.path";
import { MenuItem } from "./menu-item.model";
import { Permission } from "@api/models";

// SessionStore.visibleMenuItems lọc theo mã quyền từ /api/me - không lọc theo tên vai trò
export const MENU_ITEMS: MenuItem[] = [
    { label: 'Tài sản', icon: 'inventory_2', url: AppUrl.ASSETS, permission: Permission.ASSET_VIEW },
    { label: 'Người dùng', icon: 'group', url: AppUrl.USERS, permission: Permission.USER_MANAGE },
    { label: 'Phân quyền', icon: 'admin_panel_settings', url: AppUrl.ROLES, permission: Permission.ROLE_MANAGE },
    { label: 'Cơ cấu tổ chức', icon: 'account_tree', url: AppUrl.ORG_UNITS, permission: Permission.ORG_MANAGE },
    { label: 'Cấp bậc', icon: 'military_tech', url: AppUrl.RANKS, permission: Permission.ORG_MANAGE },
    { 
      label: 'Loại tài sản', icon: 'category', url: AppUrl.ASSET_TYPES,
      permission: [Permission.CATALOG_MANAGE, Permission.ASSET_FINANCE_VIEW],  
    },
    { label: 'Nhà cung cấp', icon: 'local_shipping', url: AppUrl.SUPPLIERS, permission: Permission.CATALOG_MANAGE },
    { label: 'Thử ảnh & email', icon: 'science', url: AppUrl.PROBES },
    { label: 'Thử form thuộc tính', icon: 'dynamic_form', url: AppUrl.ATTRIBUTE_FORM },
];