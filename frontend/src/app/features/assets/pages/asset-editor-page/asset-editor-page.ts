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
import { AssetAction, AssetDetailResponse, AssetStatus, CatalogStatus, CreateAssetRequest, ErrorCode, TrackingMode, UpdateAssetRequest } from "@api/models";
import { describeHttpError } from "@core/http/http-error-message";
import { parseHttpError } from "@core/http/parse-http-error";
import { ERROR_MESSAGES_VI } from "@core/i18n/error-messages.vi";
import { ASSET_STATUS_LABELS } from "@core/i18n/labels.vi";
import { AppUrl, RouteParamKey } from "@core/routing/route.path";
import { assetCreatedMessage, AssetMessage } from "../../assets-messages";
import { AssetDetailStore } from "../../data/asset-detail.store";
import { AttributeSection, handleReferenceError, rejectControl } from "../../data/asset-form-support";
import { AssetReferenceStore } from "../../data/asset-reference.store";
import { ASSET_STATUS_TONES, AssetFieldLabel, assetTypeNameOf, describeFieldError, FieldVerb, notBlank, SERIAL_MAX_LENGTH } from "../../data/asset-ui";
import { DESCRIPTION_MAX_LENGTH, NAME_MAX_LENGTH } from "@shared/forms/code-format";
import { DynamicAttributeForm } from "@shared/forms/dynamic-attribute-form/dynamic-attribute-form";
import { applyFieldErrors } from "@shared/forms/field-errors";
import { OrgUnitPicker } from "@shared/forms/org-unit-picker/org-unit-picker";
import { SupplierPicker } from "@shared/forms/supplier-picker/supplier-picker";
import { optionalText } from "@shared/text/optional-text";
import { StatusChip } from "@shared/ui/status-chip/status-chip";
import { StatusTone } from "@shared/ui/status-chip/status-tone";
import { ToastService } from "@shared/ui/toast/toast.service";
import { finalize, Observable } from "rxjs";
import { DateField } from "@shared/forms/date-field/date-field";

// Nhập (/assets/new) và sửa kỹ thuật (/assets/:id/edit) tài sản cá biệt
// Sửa: loại, đơn vị quản lý, trạng thái chỉ đọc - gửi lên sẽ 400 UNKNOWN_FIELD
@Component({
    selector: 'app-asset-editor-page',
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
        StatusChip,
        DateField
    ],
    templateUrl: './asset-editor-page.html',
    changeDetection: ChangeDetectionStrategy.OnPush,
    providers: [AssetDetailStore],
})
export class AssetEditorPage {

    private readonly route = inject(ActivatedRoute);
    private readonly router = inject(Router);
    private readonly store = inject(AssetDetailStore);
    private readonly toast = inject(ToastService);
    private readonly fb = inject(NonNullableFormBuilder);
    protected readonly reference = inject(AssetReferenceStore);

    private readonly assetId = this.route.snapshot.paramMap.get(RouteParamKey.ID);
    private readonly serialInput = viewChild<ElementRef<HTMLInputElement>>('serialInput');

    protected readonly isCreate = this.assetId === null;
    protected readonly backUrl = this.assetId ? `${AppUrl.ASSETS}/${this.assetId}` : AppUrl.ASSETS;
    protected readonly asset = this.store.asset;
    protected readonly loading = this.store.loading;
    protected readonly submitting = signal(false);
    protected readonly attributes = new AttributeSection();

    protected readonly form = this.fb.group({
        assetTypeId: this.fb.control<string | null>(null, Validators.required),
        name: ['', [Validators.required, notBlank, Validators.maxLength(NAME_MAX_LENGTH)]],
        serialNumber: ['', [Validators.required, notBlank, Validators.maxLength(SERIAL_MAX_LENGTH)]],
        manufacturer: ['', Validators.maxLength(NAME_MAX_LENGTH)],
        supplierId: this.fb.control<string | null>(null, Validators.required),
        // YYYY-MM-DD từ input type=date - không lệch múi giờ
        warrantyExpiryDate: this.fb.control<string | null>(null),
        managingUnitId: this.fb.control<string | null>(null, Validators.required),
        technicalNote: ['', Validators.maxLength(DESCRIPTION_MAX_LENGTH)],
    });
    protected readonly controls = this.form.controls;

    // Chọn mới chỉ nhận loại ACTIVE, đúng phương thức SERIAL
    protected readonly typeOptions = computed(() => this.reference.assetTypes().filter((type) =>
        type.status === CatalogStatus.ACTIVE && type.trackingMode === TrackingMode.SERIAL));
    protected readonly noTypeOption = computed(() => this.reference.typesLoaded() && this.typeOptions().length === 0);
    protected readonly supplierHint = computed(() => (this.reference.noActiveSupplier() ? AssetMessage.NO_SUPPLIER : ''));
    protected readonly unitHint = computed(() => (this.reference.noCreatableUnit() ? AssetMessage.NO_MANAGING_UNIT : ''));

    protected readonly title = this.isCreate ? AssetMessage.ASSET_CREATE_TITLE : AssetMessage.ASSET_EDIT_TITLE;
    protected readonly label = AssetFieldLabel;
    protected readonly verb = FieldVerb;
    protected readonly message = AssetMessage;
    protected readonly nameMaxLength = NAME_MAX_LENGTH;
    protected readonly serialMaxLength = SERIAL_MAX_LENGTH;
    protected readonly noteMaxLength = DESCRIPTION_MAX_LENGTH;

    constructor() {
        this.reference.ensureLoaded();
        if (this.assetId) {
            this.startEdit(this.assetId);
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

    protected statusLabel(status: AssetStatus): string {
        return ASSET_STATUS_LABELS[status];
    }

    protected statusTone(status: AssetStatus): StatusTone {
        return ASSET_STATUS_TONES[status];
    }

    // continueEntry: "Lưu và nhập tiếp" - chỉ có khi nhập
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
        // Đổi loại -> nạp định nghĩa mới, bỏ giá trị thuộc tính cũ
        this.controls.assetTypeId.valueChanges
            .pipe(takeUntilDestroyed())
            .subscribe((typeId) => this.attributes.load(typeId));
        // Chỉ một đơn vị nhập được -> chọn sẵn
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
        // 404 đã được interceptor toast
        this.store.load(id).subscribe({
            next: (asset) => this.fill(asset),
            error: () => void this.router.navigateByUrl(AppUrl.ASSETS),
        });
    }

    private fill(asset: AssetDetailResponse): void {
        // Quyết định từ allowedActions của server (DISPOSED, ngoài phạm vi...)
        if (!asset.allowedActions.includes(AssetAction.EDIT)) {
            this.toast.warning(AssetMessage.EDIT_NOT_ALLOWED);
            void this.router.navigateByUrl(this.backUrl);
            return;
        }
        this.form.patchValue({
            name: asset.name,
            serialNumber: asset.serialNumber,
            manufacturer: asset.manufacturer ?? '',
            supplierId: asset.supplier.id,
            warrantyExpiryDate: asset.warrantyExpiryDate ?? null,
            technicalNote: asset.technicalNote ?? '',
        });
        // Gồm cả khóa thuộc tính ngừng dùng - hiện dòng chỉ đọc, server tự giữ khi lưu
        this.attributes.load(asset.assetType.id, asset.attributes);
    }

    // PUT thay trọn: gửi đủ các trường được sửa
    private save(): Observable<AssetDetailResponse> {
        const raw = this.form.getRawValue();
        const body: UpdateAssetRequest = {
            name: raw.name.trim(),
            serialNumber: raw.serialNumber.trim(),
            manufacturer: optionalText(raw.manufacturer),
            supplierId: raw.supplierId ?? '',
            warrantyExpiryDate: raw.warrantyExpiryDate ?? undefined,
            attributes: this.attributes.payload(),
            technicalNote: optionalText(raw.technicalNote),
        };
        if (this.assetId) {
            return this.store.update(this.assetId, body);
        }
        const createBody: CreateAssetRequest = {
            ...body,
            assetTypeId: raw.assetTypeId ?? '',
            managingUnitId: raw.managingUnitId ?? '',
        };
        return this.store.create(createBody);
    }

    private onSaved(saved: AssetDetailResponse, continueEntry: boolean): void {
        if (!this.isCreate) {
            this.toast.success(AssetMessage.ASSET_UPDATED);
            void this.router.navigateByUrl(this.backUrl);
            return;
        }
        this.toast.success(assetCreatedMessage(saved.code));
        if (!continueEntry) {
            void this.router.navigate([AppUrl.ASSETS, saved.id]);
            return;
        }
        // Nhập nhiều chiếc cùng model: giữ loại, tên, nhà cung cấp, đơn vị, thuộc tính; chỉ xóa serial
        this.controls.serialNumber.reset();
        this.serialInput()?.nativeElement.focus();
    }

    private onFailed(error: unknown): void {
        const { code, fieldErrors } = parseHttpError(error);
        if (handleReferenceError(code, this.controls, this.reference, this.toast)) {
            return;
        }
        switch (code) {
            case ErrorCode.ASSET_SERIAL_DUPLICATE:
                rejectControl(this.controls.serialNumber, ERROR_MESSAGES_VI[code]);
                return;
            case ErrorCode.VALIDATION_FAILED:
                applyFieldErrors(this.form, fieldErrors);
                this.attributes.applyErrors(fieldErrors);
                return;
            case ErrorCode.ASSET_READ_ONLY:
            case ErrorCode.FORBIDDEN:
                this.toast.error(describeHttpError(error));
                void this.router.navigateByUrl(this.backUrl);
                return;
            case ErrorCode.RESOURCE_NOT_FOUND:
                this.toast.error(describeHttpError(error));
                if (this.isCreate) {
                    // Loại / nhà cung cấp / đơn vị vừa bị xóa
                    this.reference.reloadAll();
                } else {
                    void this.router.navigateByUrl(AppUrl.ASSETS);
                }
                return;
            default:
                this.toast.error(describeHttpError(error));
        }
    }
}