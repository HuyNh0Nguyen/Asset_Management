import { inject, Injectable, signal } from "@angular/core";
import { AssetTypeResponse, CreateAssetTypeRequest, UpdateAssetTypeRequest } from "@api/models";
import { CatalogService } from "@api/services";
import { skipErrorToast } from "@core/http/http-context";
import { finalize, Observable } from "rxjs";

// Lỗi HTTP đã được error.interceptor hiện toast - ở đây chỉ nuốt
const ignoreError = (): void => undefined;

// Trọn danh sách loại (server đã sắp theo tên) - provide ở route, dùng chung cho danh sách và chỉ tiết
@Injectable()
export class AssetTypesStore {

    private readonly api = inject(CatalogService);

    private readonly typesState = signal<AssetTypeResponse[]>([]);
    private readonly loadingState = signal(false);
    private readonly loadedState = signal(false);

    readonly types = this.typesState.asReadonly();
    readonly loading = this.loadingState.asReadonly();
    readonly loaded = this.loadedState.asReadonly();

    load(): void {
        this.loadingState.set(true);
        this.api.listAssetTypes()
            .pipe(finalize(() => this.loadingState.set(false)))
            .subscribe({
                next: (types) => {
                    this.typesState.set(types);
                    this.loadedState.set(true);
                },
                error: ignoreError,
            });
    }

    // 404 để interceptor toast
    get(id: string): Observable<AssetTypeResponse> {
        return this.api.getAssetType({ id });
    }

    // Lệnh ghi trả Observable - hộp thoại tự xử lý lỗi có nghĩa riêng
    create(body: CreateAssetTypeRequest): Observable<AssetTypeResponse> {
        return this.api.createAssetType({ body }, skipErrorToast());
    }

    update(id: string, body: UpdateAssetTypeRequest): Observable<AssetTypeResponse> {
        return this.api.updateAssetType({ id, body }, skipErrorToast());
    }

    // 409 / 422 để interceptor toast (câu 422 đã kèm gợi ý "hãy dùng Ngừng dùng")
    deactivate(id: string): Observable<void> {
        return this.api.deactivateAssetType({ id });
    }

    reactivate(id: string): Observable<void> {
        return this.api.reactivateAssetType({ id });
    }

    delete(id: string): Observable<void> {
        return this.api.deleteAssetType({ id });
    }
}