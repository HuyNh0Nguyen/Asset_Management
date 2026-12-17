import { MatDialog } from "@angular/material/dialog";
import { ToastService } from "../toast/toast.service";
import { ConfirmDialogData } from "./confirm-dialog.model";
import { catchError, map, Observable, of, switchMap, tap } from "rxjs";
import { confirmAction } from "./confirm-dialog";

// Kết quả của một thao tác có xác nhận
export enum ActionOutcome {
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
): Observable<ActionOutcome> {
    return confirmAction(dialog, data).pipe(
        switchMap((confirmed) => {
            if (!confirmed) {
                return of(ActionOutcome.CANCELLED);
            }
            return request().pipe(
                tap(() => toast.success(successMessage)),
                map(() => ActionOutcome.DONE),
                catchError(() => of(ActionOutcome.FAILED)),
            );
        }),
    );
}

// Nạp lại trừ khi người dùng hủy
export function needsReload(outcome: ActionOutcome): boolean {
    return outcome !== ActionOutcome.CANCELLED;
}