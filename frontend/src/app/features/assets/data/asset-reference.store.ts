import { computed, inject, Injectable, signal } from "@angular/core";
import { AssetTypeResponse, AttributeDefinitionResponse, CatalogStatus, OrgUnitNodeResponse, OrgUnitStatus, SupplierOptionResponse } from "@api/models";
import { AssetsService, CatalogService, OrganizationService } from "@api/services";
import { OrgUnitSelectable } from "@shared/forms/org-unit-picker/org-unit-picker.model";
import { Observable, of, tap } from "rxjs";

const ignoreError = (): void => undefined;

// Dữ liệu tham chiếu của cả feature (loại, nhà cung cấp, cây đơn vị, đơn vị nhập được, định nghĩa thuộc tính)
// Provide ở route gốc của assets; null = chưa nạp
@Injectable()
export class AssetReferenceStore {

    private readonly catalogApi = inject(CatalogService);
    private readonly organizationApi = inject(OrganizationService);
    private readonly assetsApi = inject(AssetsService);

    private readonly typesState = signal<AssetTypeResponse[] | null>(null);
    private readonly suppliersState = signal<SupplierOptionResponse[] | null>(null);
    private readonly unitsState = signal<OrgUnitNodeResponse[] | null>(null);
    private readonly managingIdsState = signal<ReadonlySet<string> | null>(null);
    private readonly definitionCache = new Map<string, AttributeDefinitionResponse[]>();
    private started = false;

    readonly assetTypes = computed(() => this.typesState() ?? []);
    readonly suppliers = computed(() => this.suppliersState() ?? []);
    readonly orgUnits = computed(() => this.unitsState() ?? []);
    readonly typesLoaded = computed(() => this.typesState() !== null);

    // Đơn vị nhập được = ACTIVE + có trong /managing-unit-options - FE không tự suy phạm vi
    readonly creatableUnits = computed(() => {
        const ids = this.managingIdsState();
        return ids ? this.orgUnits().filter((node) => node.status === OrgUnitStatus.ACTIVE && ids.has(node.id)) : [];
    });
    readonly unitSelectable = computed<OrgUnitSelectable>(() => {
        const ids = this.managingIdsState();
        return (node) => !!ids?.has(node.id);
    });
    readonly noCreatableUnit = computed(() =>
        this.managingIdsState() !== null && this.unitsState() !== null && this.creatableUnits().length === 0,
    );
    readonly noActiveSupplier = computed(() => {
        const suppliers = this.suppliersState();
        return suppliers !== null && !suppliers.some((supplier) => supplier.status === CatalogStatus.ACTIVE);
    });

    // Gọi ở mọi trang của feature; chỉ nạp lần đầu
    ensureLoaded(): void {
        if (this.started) {
            return;
        }
        this.started = true;
        this.reloadAll();
    }

    reloadAll(): void {
        this.reloadTypes();
        this.reloadSuppliers();
        this.reloadOrgUnits();
    }

    reloadTypes(): void {
        this.catalogApi.listAssetTypes().subscribe({ next: (types) => this.typesState.set(types), error: ignoreError });
    }

    reloadSuppliers(): void {
        this.catalogApi.listSupplierOptions().subscribe({ next: (suppliers) => this.suppliersState.set(suppliers), error: ignoreError });
    }

    reloadOrgUnits(): void {
        this.organizationApi.getOrgUnitTree().subscribe({ next: (nodes) => this.unitsState.set(nodes), error: ignoreError });
    }

    // Chỉ trang nhập gọi (cần ASSET_CREATE)
    reloadManagingUnits(): void {
        this.assetsApi.listManagingUnitOptions().subscribe({
            next: (ids) => this.managingIdsState.set(new Set(ids)),
            error: ignoreError,
        });
    }

    // Gồm cả INACTIVE. refresh = true cho form ghi (phải theo định nghĩa hiện hành)
    definitionsOf(typeId: string, refresh = false): Observable<AttributeDefinitionResponse[]> {
        const cached = this.definitionCache.get(typeId);
        if (cached && !refresh) {
            return of(cached);
        }
        return this.catalogApi.listAttributeDefinitions({ assetTypeId: typeId })
            .pipe(tap((definitions) => this.definitionCache.set(typeId, definitions)));
    }
}