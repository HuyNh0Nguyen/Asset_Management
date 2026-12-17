import { Router, Routes } from "@angular/router";
import { Permission } from "@api/models";
import { permissionGuard } from "@core/auth/permission.guard";
import { AppUrl, QueryParamKey, RouteDataKey, routeParam, RouteParamKey, RoutePath } from "@core/routing/route.path";
import { AssetReferenceStore } from "./data/asset-reference.store";
import { inject } from "@angular/core";
import { AssetListTab } from "./data/asset-ui";
import { AssetListPage } from "./pages/asset-list-page/asset-list-page";
import { AssetEditorPage } from "./pages/asset-editor-page/asset-editor-page";
import { BatchEditorPage } from "./pages/batch-editor-page/batch-editor-page";
import { BatchDetailPage } from "./pages/batch-detail-page/batch-detail-page";
import { AssetDetailPage } from "./pages/asset-detail-page/asset-detail-page";

const ID = routeParam(RouteParamKey.ID);

function guarded(permission: Permission) {
    return { canActivate: [permissionGuard], data: { [RouteDataKey.PERMISSION]: permission } };
}

// 'new' khai trước ':id' để khớp trước
const ASSET_ROUTES: Routes = [
    {
        path: '',
        providers: [AssetReferenceStore],
        children: [
            { path: '', component: AssetListPage, ...guarded(Permission.ASSET_VIEW) },
            { path: RoutePath.NEW, component: AssetEditorPage, ...guarded(Permission.ASSET_CREATE) },
            // /assets/batches -> danh sách, tab lô
            {
                path: RoutePath.BATCHES,
                pathMatch: 'full',
                redirectTo: () => inject(Router).createUrlTree([AppUrl.ASSETS], {
                    queryParams: { [QueryParamKey.TAB]: AssetListTab.BATCHES },
                }),
            },
            { path: `${RoutePath.BATCHES}/${RoutePath.NEW}`, component: BatchEditorPage, ...guarded(Permission.ASSET_CREATE) },
            { path: `${RoutePath.BATCHES}/${ID}`, component: BatchDetailPage, ...guarded(Permission.ASSET_VIEW) },
            { path: `${RoutePath.BATCHES}/${ID}/${RoutePath.EDIT}`, component: BatchEditorPage, ...guarded(Permission.ASSET_TECH_EDIT) },
            { path: ID, component: AssetDetailPage, ...guarded(Permission.ASSET_VIEW) },
            { path: `${ID}/${RoutePath.EDIT}`, component: AssetEditorPage, ...guarded(Permission.ASSET_TECH_EDIT) },
        ],
    },
];

export default ASSET_ROUTES;