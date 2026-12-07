import { MatDialog } from "@angular/material/dialog";
import { confirmAction } from "@shared/ui/confirm-dialog/confirm-dialog";
import { ConfirmDialogData } from "@shared/ui/confirm-dialog/confirm-dialog.model";
import { ToastService } from "@shared/ui/toast/toast.service";
import { catchError, map, Observable, of, switchMap, tap } from "rxjs";

// Kết quả của một thao tác có xác nhận
export enum CatalogActionOutcome {
    DONE = 'DONE',
    // Lỗi đã được error.interceptor toast - bên gọi nạp lại
    FAILED = 'FAILED',
    CANCELLED = 'CANCELLED',
}

// Xác nhận -> gọi API -> toast thành công
export function confirmAndRun(
    dialog: MatDialog,
    toast: ToastService,
    data: ConfirmDialogData,
    request: () => Observable<unknown>,
    successMessage: string,
): Observable<CatalogActionOutcome> {
    return confirmAction(dialog, data).pipe(
        switchMap((confirmed) => {
            if (!confirmed) {
                return of(CatalogActionOutcome.CANCELLED);
            }
            return request().pipe(
                tap(() => toast.success(successMessage)),
                map(() => CatalogActionOutcome.DONE),
                catchError(() => of(CatalogActionOutcome.FAILED)),
            );
        }),
    );
}

// Nạp lại trù khi người dùng hủy
export function needsReload(outcome: CatalogActionOutcome): boolean {
    return outcome !== CatalogActionOutcome.CANCELLED;
}