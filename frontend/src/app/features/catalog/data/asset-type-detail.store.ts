import { computed, inject, Injectable, signal } from "@angular/core";
import { AssetTypeResponse, AttributeDefinitionResponse, AttributeUsageResponse, CreateAttributeDefinitionRequest, UpdateAssetTypeFinanceRequest, UpdateAttributeDefinitionRequest } from "@api/models";
import { CatalogService } from "@api/services";
import { DISPLAY_ORDER_STEP } from "./catalog-ui";
import { finalize, forkJoin, map, Observable, tap } from "rxjs";
import { skipErrorToast } from "@core/http/http-context";

const ignoreError = (): void => undefined;

// Loại + định nghĩa thuộc tính của trang chi tiết - provide ở component trang
@Injectable()
export class AssetTypeDetailStore {

    private readonly api = inject(CatalogService);

    private readonly typeState = signal<AssetTypeResponse | null>(null);
    private readonly definitionsState = signal<AttributeDefinitionResponse[]>([]);
    private readonly loadingState = signal(false);
    private typeId: string | null = null;

    readonly type = this.typeState.asReadonly();
    readonly definitions = this.definitionsState.asReadonly();
    readonly loading = this.loadingState.asReadonly();

    // Gợi ý thứ tự hiển thị khi thêm: max + 10
    readonly nextDisplayOrder = computed(() =>
        this.definitionsState().reduce((max, definition) => Math.max(max, definition.displayOrder), 0) + DISPLAY_ORDER_STEP,
    );

    // Phát lỗi (404) để trang quay về danh sách
    load(id: string): Observable<void> {
        this.typeId = id;
        this.loadingState.set(true);
        return forkJoin({
            type: this.api.getAssetType({ id }),
            definitions: this.api.listAttributeDefinitions({ assetTypeId: id }),
        }).pipe(
            tap(({ type, definitions }) => {
                this.typeState.set(type);
                this.definitionsState.set(definitions);
            }),
            map(() => undefined),
            finalize(() => this.loadingState.set(false)),
        );
    }

    // Nạp lại cả loại (activeAttributeCount, allowedActions) lẫn định nghĩa
    reload(): void {
        if (this.typeId) {
            this.load(this.typeId).subscribe({ error: ignoreError });
        }
    }

    createDefinition(body: CreateAttributeDefinitionRequest): Observable<AttributeDefinitionResponse> {
        return this.api.createAttributeDefinition({ assetTypeId: this.requireTypeId(), body }, skipErrorToast());
    }

    updateDefinition(attributeId: string, body: UpdateAttributeDefinitionRequest): Observable<AttributeDefinitionResponse> {
        return this.api.updateAttributeDefinition({ assetTypeId: this.requireTypeId(), attributeId, body }, skipErrorToast());
    }

    usage(attributeId: string): Observable<AttributeUsageResponse> {
        return this.api.getAttributeUsage({ assetTypeId: this.requireTypeId(), attributeId });
    }

    // 409 để interceptor toast
    deactivateDefinition(attributeId: string): Observable<void> {
        return this.api.deactivateAttributeDefinition({ assetTypeId: this.requireTypeId(), attributeId });
    }

    reactivateDefinition(attributeId: string): Observable<void> {
        return this.api.reactivateAttributeDefinition({ assetTypeId: this.requireTypeId(), attributeId });
    }

    // Hộp thoại tự xử lý lỗi theo ô
    updateFinance(id: string, body: UpdateAssetTypeFinanceRequest): Observable<AssetTypeResponse> {
        return this.api.updateAssetTypeFinance({ id, body }, skipErrorToast());
    }

    private requireTypeId(): string {
        return this.typeId ?? '';
    }
}