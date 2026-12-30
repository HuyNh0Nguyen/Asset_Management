import { inject, Injectable, signal } from "@angular/core";
import { AssetDetailResponse, CreateAssetRequest, UpdateAssetFinanceRequest, UpdateAssetRequest } from "@api/models";
import { AssetsService } from "@api/services";
import { skipErrorToast } from "@core/http/http-context";
import { finalize, Observable, tap } from "rxjs";

const ignoreError = (): void => undefined;

// Một tài sản - provide ở trang chi tiết và trang nhập / sửa
@Injectable()
export class AssetDetailStore {

    private readonly api = inject(AssetsService);

    private readonly assetState = signal<AssetDetailResponse | null>(null);
    private readonly loadingState = signal(false);
    private currentId: string | null = null;

    readonly asset = this.assetState.asReadonly();
    readonly loading = this.loadingState.asReadonly();

    // 404 để interceptor toast; trang tự điều hướng khi lỗi
    load(id: string): Observable<AssetDetailResponse> {
        this.currentId = id;
        this.loadingState.set(true);
        return this.api.getAsset({ id }).pipe(
            tap((asset) => this.assetState.set(asset)),
            finalize(() => this.loadingState.set(false)),
        );
    }

    reload(): void {
        if (this.currentId) {
            this.load(this.currentId).subscribe({ error: ignoreError });
        }
    }

    // Trang nhập / sửa tự xử lý lỗi theo ô
    create(body: CreateAssetRequest): Observable<AssetDetailResponse> {
        return this.api.createAsset({ body }, skipErrorToast());
    }

    update(id: string, body: UpdateAssetRequest): Observable<AssetDetailResponse> {
        return this.api.updateAsset({ id, body }, skipErrorToast()).pipe(tap((asset) => this.assetState.set(asset)));
    }

    // 422 ASSET_DELETION_BLOCKED để interceptor toast
    delete(id: string): Observable<void> {
        return this.api.deleteAsset({ id });
    }

    // Form tự xử lý lỗi theo ô; thành công thì thay chi tiết - tab hiện số mới ngay
    updateFinance(id: string, body: UpdateAssetFinanceRequest): Observable<AssetDetailResponse> {
        return this.api.updateAssetFinance({ id, body }, skipErrorToast())
            .pipe(tap((asset) => this.assetState.set(asset)));
    }
}