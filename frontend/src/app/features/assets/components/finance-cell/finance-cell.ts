import { ChangeDetectionStrategy, Component, computed, input } from "@angular/core";
import { MatTooltip } from "@angular/material/tooltip";
import { FinanceCellPart, FinanceKind, FinanceResponse, toFinanceSummary } from "../../data/finance-ui";
import { FinanceMessage } from "../../finance-messages";
import { MoneyPipe } from "@shared/text/money.pipe";
import { StatusChip } from "@shared/ui/status-chip/status-chip";
import { StatusTone } from "@shared/ui/status-chip/status-tone";

// Ô Tài chính của một dòng: vắng finance = ngoài phạm vi; cost null = chưa ghi nhận (không tự suy phạm vi)
@Component({
    selector: 'app-finance-cell',
    imports: [MatTooltip, MoneyPipe, StatusChip],
    template: `
        @let current = summary();
        @if (!current) {
            <span class="cell-muted" [matTooltip]="text.OUT_OF_SCOPE">—</span>
        } @else if (current.cost === null) {
            @if (part() === cellPart.RESIDUAL) {
                <span class="cell-muted">—</span>
            } @else {
                <app-status-chip [label]="text.NOT_RECORDED_SHORT" [tone]="tone.WARNING" />
            }
        } @else {
            @if (part() !== cellPart.RESIDUAL) {
                <span class="cell-nowrap">{{ current.cost | money }}</span>
            }
            @if (part() !== cellPart.COST) {
                <span [class]="part() === cellPart.ALL ? 'cell-sub' : 'cell-nowrap'">
                    @if (current.depreciation; as depreciation) {
                        @if (part() === cellPart.ALL) {
                            {{ text.RESIDUAL_PREFIX }}
                        }
                        {{ depreciation.residualValue | money }}
                    } @else {
                        {{ text.INCOMPLETE_SHORT }}
                    }
                </span>
            }
        }
    `,
    changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FinanceCell {

    readonly kind = input.required<FinanceKind>();
    // undefined = dòng không có khóa finance
    readonly finance = input<FinanceResponse | undefined>();
    readonly part = input<FinanceCellPart>(FinanceCellPart.ALL);

    protected readonly summary = computed(() => {
        const finance = this.finance();
        return finance ? toFinanceSummary(this.kind(), finance) : null;
    });
    protected readonly text = FinanceMessage;
    protected readonly tone = StatusTone;
    protected readonly cellPart = FinanceCellPart;
}