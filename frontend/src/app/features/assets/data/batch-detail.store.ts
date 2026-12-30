import { inject, Injectable, signal } from "@angular/core";
import { BatchDetailResponse, CreateBatchRequest, UpdateBatchFinanceRequest, UpdateBatchRequest } from "@api/models";
import { AssetsService } from "@api/services";
import { skipErrorToast } from "@core/http/http-context";
import { finalize, Observable, tap } from "rxjs";

const ignoreError = (): void => undefined;

// Một lô - provide ở trang chi tiết và trang nhập / sửa lô
@Injectable()
export class BatchDetailStore {

    private readonly api = inject(AssetsService);

    private readonly batchState = signal<BatchDetailResponse | null>(null);
    private readonly loadingState = signal(false);
    private currentId: string | null = null;

    readonly batch = this.batchState.asReadonly();
    readonly loading = this.loadingState.asReadonly();

    load(id: string): Observable<BatchDetailResponse> {
        this.currentId = id;
        this.loadingState.set(true);
        return this.api.getBatch({ id }).pipe(
            tap((batch) => this.batchState.set(batch)),
            finalize(() => this.loadingState.set(false)),
        );
    }

    reload(): void {
        if (this.currentId) {
            this.load(this.currentId).subscribe({ error: ignoreError });
        }
    }

    create(body: CreateBatchRequest): Observable<BatchDetailResponse> {
        return this.api.createBatch({ body }, skipErrorToast());
    }

    update(id: string, body: UpdateBatchRequest): Observable<BatchDetailResponse> {
        return this.api.updateBatch({ id, body }, skipErrorToast()).pipe(tap((batch) => this.batchState.set(batch)));
    }

    delete(id: string): Observable<void> {
        return this.api.deleteBatch({ id });
    }

    updateFinance(id: string, body: UpdateBatchFinanceRequest): Observable<BatchDetailResponse> {
        return this.api.updateBatchFinance({ id, body }, skipErrorToast())
            .pipe(tap((batch) => this.batchState.set(batch)));
    }
}