import { computed, inject, Injectable, signal } from "@angular/core";
import { CreateSupplierRequest, PageResponseSupplierResponse, SupplierResponse, UpdateSupplierRequest } from "@api/models";
import { CatalogService } from "@api/services";
import { SupplierListQuery, toListSuppliersParams } from "./supplier-list-query";
import { finalize, Observable, Subscription } from "rxjs";
import { skipErrorToast } from "@core/http/http-context";

const ignoreError = (): void => undefined;

// Trang hiện tại + bộ lọc - provide ở trang Nhà cung cấp
@Injectable()
export class SuppliersStore {

    private readonly api = inject(CatalogService);

    private readonly pageState = signal<PageResponseSupplierResponse | null>(null);
    private readonly loadingState = signal(false);
    private lastQuery: SupplierListQuery | null = null;
    private listRequest: Subscription | null = null;

    readonly suppliers = computed<SupplierResponse[]>(() => this.pageState()?.items ?? []);
    readonly total = computed(() => this.pageState()?.totalElements ?? 0);
    readonly loading = this.loadingState.asReadonly();

    // Lọc mới thì bỏ kết quả của lần lọc trước
    load(query: SupplierListQuery): void {
        this.lastQuery = query;
        this.listRequest?.unsubscribe();
        this.loadingState.set(true);
        this.listRequest = this.api.listSuppliers(toListSuppliersParams(query))
            .pipe(finalize(() => this.loadingState.set(false)))
            .subscribe({ next: (page) => this.pageState.set(page), error: ignoreError });
    }

    reload(): void {
        if (this.lastQuery) {
            this.load(this.lastQuery);
        }
    }

    create(body: CreateSupplierRequest): Observable<SupplierResponse> {
        return this.api.createSupplier({ body }, skipErrorToast());
    }

    update(id: string, body: UpdateSupplierRequest): Observable<SupplierResponse> {
        return this.api.updateSupplier({ id, body }, skipErrorToast());
    }

    // 409 / 422 để interceptor toast
    deactivate(id: string): Observable<void> {
        return this.api.deactivateSupplier({ id });
    }

    reactivate(id: string): Observable<void> {
        return this.api.reactivateSupplier({ id });
    }

    delete(id: string): Observable<void> {
        return this.api.deleteSupplier({ id });
    }
}