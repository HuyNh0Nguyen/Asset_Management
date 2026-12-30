import { Routes } from "@angular/router";
import { Permission } from "@api/models";
import { permissionGuard } from "@core/auth/permission.guard";
import { RouteDataKey, routeParam, RouteParamKey, RoutePath } from "@core/routing/route.path";
import { AssetTypesStore } from "./data/asset-types.store";
import { AssetTypeActions } from "./data/asset-type-actions";
import { PermissionRequirement } from "@core/auth/permission-requirement";

// Loại tài sản: Kế toán / Lãnh đạo vào để xem, sửa thông số tài chính
const ASSET_TYPE_PERMISSIONS: PermissionRequirement = [Permission.CATALOG_MANAGE, Permission.ASSET_FINANCE_VIEW];

// Guard đặt theo từng route con (nhà cung cấp giữ CATALOG_MANAGE).
// AssetTypesStore dùng chung cho trang danh sách và trang chi tiết
const routes: Routes = [
    {
        path: '',
        providers: [AssetTypesStore, AssetTypeActions],
        children: [
            { path: '', pathMatch: 'full', redirectTo: RoutePath.ASSET_TYPES },
            {
                path: RoutePath.ASSET_TYPES,
                canActivate: [permissionGuard],
                data: { [RouteDataKey.PERMISSION]: ASSET_TYPE_PERMISSIONS },
                loadComponent: () =>
                    import('./pages/asset-type-list/asset-type-list-page').then((m) => m.AssetTypeListPage),
            },
            {
                path: `${RoutePath.ASSET_TYPES}/${routeParam(RouteParamKey.ID)}`,
                canActivate: [permissionGuard],
                data: { [RouteDataKey.PERMISSION]: ASSET_TYPE_PERMISSIONS },
                loadComponent: () =>
                    import('./pages/asset-type-detail/asset-type-detail-page').then((m) => m.AssetTypeDetailPage),
            },
            {
                path: RoutePath.SUPPLIERS,
                canActivate: [permissionGuard],
                data: { [RouteDataKey.PERMISSION]: Permission.CATALOG_MANAGE },
                loadComponent: () => import('./pages/supplier-list/supplier-list-page').then((m) => m.SupplierListPage),
            },
        ],
    },
];

export default routes;