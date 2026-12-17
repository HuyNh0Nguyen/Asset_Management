// Ô tùy chọn: trim, rỗng -> undefined (JSON bỏ khóa, server nhận null)
export function optionalText(value: string | null | undefined): string | undefined {
    const trimmed = value?.trim() ?? '';
    return trimmed === '' ? undefined : trimmed;
}