import { computed, inject, Injectable, signal } from "@angular/core";
import { AssetListItemResponse, BatchGroupResponse, PageResponseAssetListItemResponse, PageResponseBatchGroupResponse } from "@api/models";
import { AssetsService } from "@api/services";
import { finalize, Subscription } from "rxjs";
import { AssetListQuery, toListAssetsParams, toListBatchGroupsParams } from "./asset-list-query";
import { AssetListTab } from "./asset-ui";

const ignoreError = (): void => undefined;

// Trang hiện tại của hai tab - provide ở trang danh sách
@Injectable()
export class AssetListStore {

    private readonly api = inject(AssetsService);

    private readonly assetPage = signal<PageResponseAssetListItemResponse | null>(null);
    private readonly groupPage = signal<PageResponseBatchGroupResponse | null>(null);
    private readonly loadingState = signal(false);
    private listRequest: Subscription | null = null;

    readonly assets = computed<AssetListItemResponse[]>(() => this.assetPage()?.items ?? []);
    readonly assetTotal = computed(() => this.assetPage()?.totalElements ?? 0);
    readonly groups = computed<BatchGroupResponse[]>(() => this.groupPage()?.items ?? []);
    readonly groupTotal = computed(() => this.groupPage()?.totalElements ?? 0);
    readonly loading = this.loadingState.asReadonly();

    // Lọc / đổi tab mới thì bỏ kết quả của lần trước
    load(query: AssetListQuery): void {
        this.listRequest?.unsubscribe();
        this.loadingState.set(true);
        if (query.tab === AssetListTab.BATCHES) {
            this.listRequest = this.api.listBatchGroups(toListBatchGroupsParams(query))
                // finalize gọi tại chỗ để kiểu phần tử suy từ API (khai riêng sẽ thành unknown)
                .pipe(finalize(() => this.loadingState.set(false)))
                .subscribe({ next: (page) => this.groupPage.set(page), error: ignoreError });
            return;
        }
        this.listRequest = this.api.listAssets(toListAssetsParams(query))
            .pipe(finalize(() => this.loadingState.set(false)))
            .subscribe({ next: (page) => this.assetPage.set(page), error: ignoreError });
    }
}