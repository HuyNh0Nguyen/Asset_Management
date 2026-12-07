import { Routes } from "@angular/router";
import { Permission } from "@api/models";
import { permissionGuard } from "@core/auth/permission.guard";
import { RouteDataKey, routeParam, RouteParamKey, RoutePath } from "@core/routing/route.path";
import { AssetTypesStore } from "./data/asset-types.store";
import { AssetTypeActions } from "./data/asset-type-actions";

// Cả vùng Danh mục cần CATALOG_MANAGE; AssetTypesStore dùng chung cho trang danh sách và trang chi tiết
const routes: Routes = [
    {
        path: '',
        canActivate: [permissionGuard],
        data: { [RouteDataKey.PERMISSION]: Permission.CATALOG_MANAGE },
        providers: [AssetTypesStore, AssetTypeActions],
        children: [
            { path: '', pathMatch: 'full', redirectTo: RoutePath.ASSET_TYPES },
            {
                path: RoutePath.ASSET_TYPES,
                loadComponent: () =>
                    import('./pages/asset-type-list/asset-type-list-page').then((m) => m.AssetTypeListPage),
            },
            {
                path: `${RoutePath.ASSET_TYPES}/${routeParam(RouteParamKey.ID)}`,
                loadComponent: () =>
                    import('./pages/asset-type-detail/asset-type-detail-page').then((m) => m.AssetTypeDetailPage),
            },
            {
                path: RoutePath.SUPPLIERS,
                loadComponent: () => import('./pages/supplier-list/supplier-list-page').then((m) => m.SupplierListPage),
            },
        ],
    },
];

export default routes;