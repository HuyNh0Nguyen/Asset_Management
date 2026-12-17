import { ChangeDetectionStrategy, Component, computed, effect, ElementRef, inject, signal, untracked, viewChild } from "@angular/core";
import { takeUntilDestroyed } from "@angular/core/rxjs-interop";
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, Validators } from "@angular/forms";
import { MatButton, MatIconButton } from "@angular/material/button";
import { MatError, MatFormField, MatHint, MatLabel } from "@angular/material/form-field";
import { MatIcon } from "@angular/material/icon";
import { MatInput } from "@angular/material/input";
import { MatProgressBar } from "@angular/material/progress-bar";
import { MatOption, MatSelect, MatSelectTrigger } from "@angular/material/select";
import { ActivatedRoute, Router, RouterLink } from "@angular/router";
import { BatchAction, BatchDetailResponse, CatalogStatus, CreateBatchRequest, ErrorCode, TrackingMode, UpdateBatchRequest } from "@api/models";
import { describeHttpError } from "@core/http/http-error-message";
import { parseHttpError } from "@core/http/parse-http-error";
import { ERROR_MESSAGES_VI } from "@core/i18n/error-messages.vi";
import { AppUrl, RouteParamKey } from "@core/routing/route.path";
import { AssetMessage, batchCreatedMessage } from "../../assets-messages";
import { AttributeSection, handleReferenceError } from "../../data/asset-form-support";
import { AssetReferenceStore } from "../../data/asset-reference.store";
import { AssetFieldLabel, assetTypeNameOf, BATCH_QUANTITY_MAX, BATCH_QUANTITY_MIN, describeFieldError, FieldVerb, integerValue, LOCATION_MAX_LENGTH, notBlank } from "../../data/asset-ui";
import { BatchDetailStore } from "../../data/batch-detail.store";
import { DESCRIPTION_MAX_LENGTH, NAME_MAX_LENGTH } from "@shared/forms/code-format";
import { DynamicAttributeForm } from "@shared/forms/dynamic-attribute-form/dynamic-attribute-form";
import { applyFieldErrors } from "@shared/forms/field-errors";
import { OrgUnitPicker } from "@shared/forms/org-unit-picker/org-unit-picker";
import { SupplierPicker } from "@shared/forms/supplier-picker/supplier-picker";
import { optionalText } from "@shared/text/optional-text";
import { ToastService } from "@shared/ui/toast/toast.service";
import { finalize, Observable } from "rxjs";

// Nhập (/assets/batches/new) và sửa (/assets/batches/:id/edit) lô
// Mua thêm cùng tên là lô mới; số lượng chỉ đổi được khi chưa có biến động ngoài T01
@Component({
    selector: 'app-batch-editor-page',
    imports: [
        ReactiveFormsModule,
        RouterLink,
        MatFormField,
        MatLabel,
        MatHint,
        MatError,
        MatInput,
        MatSelect,
        MatSelectTrigger,
        MatOption,
        MatButton,
        MatIconButton,
        MatIcon,
        MatProgressBar,
        OrgUnitPicker,
        SupplierPicker,
        DynamicAttributeForm,
    ],
    templateUrl: './batch-editor-page.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [BatchDetailStore],
})
export class BatchEditorPage {

    private readonly route = inject(ActivatedRoute);
    private readonly router = inject(Router);
    private readonly store = inject(BatchDetailStore);
    private readonly toast = inject(ToastService);
    private readonly fb = inject(NonNullableFormBuilder);
    protected readonly reference = inject(AssetReferenceStore);

    private readonly batchId = this.route.snapshot.paramMap.get(RouteParamKey.ID);
    private readonly quantityInput = viewChild<ElementRef<HTMLInputElement>>('quantityInput');

    protected readonly isCreate = this.batchId === null;
    protected readonly backUrl = this.batchId ? `${AppUrl.BATCHES}/${this.batchId}` : AppUrl.BATCHES;
    protected readonly batch = this.store.batch;
    protected readonly loading = this.store.loading;
    protected readonly submitting = signal(false);
    protected readonly attributes = new AttributeSection();

    protected readonly form = this.fb.group({
        assetTypeId: this.fb.control<string | null>(null, Validators.required),
        // Khóa gộp nhóm - server trim trước khi lưu
        name: ['', [Validators.required, notBlank, Validators.maxLength(NAME_MAX_LENGTH)]],
        quantity: this.fb.control<number | null>(null, [
            Validators.required, integerValue, Validators.min(BATCH_QUANTITY_MIN),
        ]),
        supplierId: this.fb.control<string | null>(null, Validators.required),
        location: ['', Validators.maxLength(LOCATION_MAX_LENGTH)],
        managingUnitId: this.fb.control<string | null>(null, Validators.required),
        technicalNote: ['', Validators.maxLength(DESCRIPTION_MAX_LENGTH)],
    });
    protected readonly controls = this.form.controls;

    protected readonly typeOptions = computed(() => this.reference.assetTypes().filter((type) =>
        type.status === CatalogStatus.ACTIVE && type.trackingMode === TrackingMode.QUANTITY));
    protected readonly noTypeOption = computed(() => this.reference.typesLoaded() && this.typeOptions().length === 0);
    protected readonly supplierHint = computed(() => (this.reference.noActiveSupplier() ? AssetMessage.NO_SUPPLIER : ''));
    protected readonly unitHint = computed(() => (this.reference.noCreatableUnit() ? AssetMessage.NO_MANAGING_UNIT : ''));
    // Quyết định từ allowedActions, FE không tự suy từ bộ đếm
    protected readonly quantityLocked = computed(() => {
        const batch = this.batch();
        return !!batch && !batch.allowedActions.includes(BatchAction.CHANGE_QUANTITY);
    });

    protected readonly title = this.isCreate ? AssetMessage.BATCH_CREATE_TITLE : AssetMessage.BATCH_EDIT_TITLE;
    protected readonly label = AssetFieldLabel;
    protected readonly verb = FieldVerb;
    protected readonly message = AssetMessage;
    protected readonly nameMaxLength = NAME_MAX_LENGTH;
    protected readonly locationMaxLength = LOCATION_MAX_LENGTH;
    protected readonly noteMaxLength = DESCRIPTION_MAX_LENGTH;
    protected readonly quantityMin = BATCH_QUANTITY_MIN;
    protected readonly quantityMax = BATCH_QUANTITY_MAX;

    constructor() {
        this.reference.ensureLoaded();
        if (this.batchId) {
            this.startEdit(this.batchId);
        } else {
            this.startCreate();
        }
    }

    protected errorOf(control: AbstractControl, label: AssetFieldLabel, verb = FieldVerb.INPUT): string {
        return describeFieldError(control.errors, label, verb);
    }

    protected typeName(id: string | null): string {
        return assetTypeNameOf(this.typeOptions(), id);
    }

    protected submit(continueEntry: boolean): void {
        if (this.submitting()) {
            return;
        }
        if (this.form.invalid || this.attributes.group.invalid) {
            this.form.markAllAsTouched();
            this.attributes.group.markAllAsTouched();
            return;
        }
        this.submitting.set(true);
        this.save()
            .pipe(finalize(() => this.submitting.set(false)))
            .subscribe({
                next: (saved) => this.onSaved(saved, continueEntry),
                error: (error: unknown) => this.onFailed(error),
            });
    }

    private startCreate(): void {
        this.reference.reloadManagingUnits();
        this.controls.assetTypeId.valueChanges
            .pipe(takeUntilDestroyed())
            .subscribe((typeId) => this.attributes.load(typeId));
        effect(() => {
            const units = this.reference.creatableUnits();
            untracked(() => {
                if (units.length === 1 && !this.controls.managingUnitId.value) {
                    this.controls.managingUnitId.setValue(units[0].id);
                }
            });
        });
    }

    private startEdit(id: string): void {
        this.controls.assetTypeId.disable();
        this.controls.managingUnitId.disable();
        this.store.load(id).subscribe({
            next: (batch) => this.fill(batch),
            error: () => void this.router.navigateByUrl(AppUrl.BATCHES),
        });
    }

    private fill(batch: BatchDetailResponse): void {
        if (!batch.allowedActions.includes(BatchAction.EDIT)) {
            this.toast.warning(AssetMessage.EDIT_NOT_ALLOWED);
            void this.router.navigateByUrl(this.backUrl);
            return;
        }
        this.form.patchValue({
            name: batch.name,
            quantity: batch.quantity,
            supplierId: batch.supplier.id,
            location: batch.location ?? '',
            technicalNote: batch.technicalNote ?? '',
        });
        this.applyQuantityLock(batch);
        this.attributes.load(batch.assetType.id, batch.attributes);
    }

    // Ô khóa vẫn gửi số hiện tại (getRawValue) - server chỉ kiểm khi số lượng đổi
    private applyQuantityLock(batch: BatchDetailResponse): void {
        if (batch.allowedActions.includes(BatchAction.CHANGE_QUANTITY)) {
            this.controls.quantity.enable();
        } else {
            this.controls.quantity.disable();
        }
    }

    private save(): Observable<BatchDetailResponse> {
        const raw = this.form.getRawValue();
        const body: UpdateBatchRequest = {
            name: raw.name.trim(),
            quantity: raw.quantity ?? 0,
            supplierId: raw.supplierId ?? '',
            location: optionalText(raw.location),
            attributes: this.attributes.payload(),
            technicalNote: optionalText(raw.technicalNote),
        };
        if (this.batchId) {
            return this.store.update(this.batchId, body);
        }
        const createBody: CreateBatchRequest = {
            ...body,
            assetTypeId: raw.assetTypeId ?? '',
            managingUnitId: raw.managingUnitId ?? '',
        };
        return this.store.create(createBody);
    }

    private onSaved(saved: BatchDetailResponse, continueEntry: boolean): void {
        if (!this.isCreate) {
            this.toast.success(AssetMessage.BATCH_UPDATED);
            void this.router.navigateByUrl(this.backUrl);
            return;
        }
        this.toast.success(batchCreatedMessage(saved.code));
        if (!continueEntry) {
            void this.router.navigate([AppUrl.BATCHES, saved.id]);
            return;
        }
        // Nhập tiếp: giữ mọi ô, chỉ xóa số lượng
        this.controls.quantity.reset();
        this.quantityInput()?.nativeElement.focus();
    }

    private onFailed(error: unknown): void {
        const { code, fieldErrors } = parseHttpError(error);
        if (handleReferenceError(code, this.controls, this.reference, this.toast)) {
            return;
        }
        switch (code) {
            case ErrorCode.VALIDATION_FAILED:
                applyFieldErrors(this.form, fieldErrors);
                this.attributes.applyErrors(fieldErrors);
                return;
            case ErrorCode.BATCH_QUANTITY_LOCKED:
                // Vừa có biến động; trả số lượng về giá trị hiện tại, khóa ô
                this.toast.error(ERROR_MESSAGES_VI[code]);
                this.reloadQuantity();
                return;
            case ErrorCode.ASSET_READ_ONLY:
            case ErrorCode.FORBIDDEN:
                this.toast.error(describeHttpError(error));
                void this.router.navigateByUrl(this.backUrl);
                return;
            case ErrorCode.RESOURCE_NOT_FOUND:
                this.toast.error(describeHttpError(error));
                if (this.isCreate) {
                    this.reference.reloadAll();
                } else {
                    void this.router.navigateByUrl(AppUrl.BATCHES);
                }
                return;
            default:
                this.toast.error(describeHttpError(error));
        }
    }

    private reloadQuantity(): void {
        if (!this.batchId) {
            return;
        }
        this.store.load(this.batchId).subscribe({
            next: (batch) => {
                this.controls.quantity.setValue(batch.quantity);
                this.applyQuantityLock(batch);
            },
            error: () => void this.router.navigateByUrl(AppUrl.BATCHES),
        });
    }
}