import { Pipe, PipeTransform } from "@angular/core";
import { formatMoney } from "./money";

// `| money` - pure (khuôn RelativeTimePipe)
@Pipe({ name: 'money' })
export class MoneyPipe implements PipeTransform {

    transform(value: number | null | undefined): string {
        return formatMoney(value);
    }
}