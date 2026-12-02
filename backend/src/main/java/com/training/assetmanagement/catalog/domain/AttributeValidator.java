package com.training.assetmanagement.catalog.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.regex.Pattern;

// TODO: Thu MỌI vi phạm, không ném: Phần 2 trả 400, phần 5 gom lỗi từng dòng tệp
public final class AttributeValidator {

    private static final Pattern DATE_SHAPE = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    // existing: attributes_json hiện tại (tạo mới / nhập tệp: Map.of()); incoming: phần người dùng gửi
    public static AttributeWrite apply(List<AttributeSpec> definitions, Map<String, Object> existing,
                                       Map<String, Object> incoming) {
        Map<String, AttributeSpec> byCode = new LinkedHashMap<>();
        definitions.forEach(spec -> byCode.put(spec.code(), spec));
        Map<String, Object> values = new LinkedHashMap<>();
        List<AttributeViolation> violations = new ArrayList<>();
        Set<String> failedCodes = new HashSet<>();

        // Giữ giá trị của thuộc tính ngừng dun và khóa mồ côi (chỉ có thể do SQL tay)
        existing.forEach((code, value) -> {
            AttributeSpec spec = byCode.get(code);
            if (value != null && (spec == null || !spec.isActive())) {
                values.put(code, value);
            }
        });

        incoming.forEach((code, raw) -> {
            // null = văng lỗi
            if (raw == null) {
                return;
            }
            AttributeSpec spec = byCode.get(code);
            if (spec == null) {
                violations.add(new AttributeViolation(code, AttributeViolationReason.UNKNOWN_ATTRIBUTE));
                failedCodes.add(code);
                return;
            }
            // Từ chối, không âm thầm bỏ
            if (!spec.isActive()) {
                violations.add(new AttributeViolation(code, AttributeViolationReason.INACTIVE_ATTRIBUTE));
                failedCodes.add(code);
                return;
            }
            Outcome outcome = normalize(spec, raw);
            if (outcome.reason() != null) {
                violations.add(new AttributeViolation(code, outcome.reason()));
                failedCodes.add(code);
            } else if (outcome.value() != null) {
                values.put(code, outcome.value());
            }
        });

        // Khóa ACTIVE văng trong incoming bị bỏ (cách "xóa giá trị" của form) -> kiểm bắt buộc trên values
        byCode.values().stream()
            .filter(spec -> spec.isActive() && spec.required())
            .filter(spec -> !values.containsKey(spec.code()) && !failedCodes.contains(spec.code()))
            .forEach(spec -> violations.add(new AttributeViolation(spec.code(), AttributeViolationReason.REQUIRED)));

        return new AttributeWrite(Collections.unmodifiableMap(values), List.copyOf(violations));
    }

    public static Outcome normalize(AttributeSpec spec, Object raw) {
        return switch (spec.dataType()) {
            case TEXT -> normalizeText(raw);
            case NUMBER -> normalizeNumber(raw);
            case DATE -> normalizeDate(raw);
            case BOOLEAN -> raw instanceof Boolean ? Outcome.ok(raw) : Outcome.fail(AttributeViolationReason.TYPE_MISMATCH);
            case SELECT -> normalizeSelect(spec, raw);
        };
    }

    // strip(); chuỗi rỗng -> văng
    private static Outcome normalizeText(Object raw) {
        if (!(raw instanceof String text)) {
            return Outcome.fail(AttributeViolationReason.TYPE_MISMATCH);
        }
        String stripped = text.strip();
        if (stripped.isEmpty()) {
            return Outcome.ok(null);
        }
        return stripped.length() > CatalogFieldFormat.TEXT_VALUE_MAX_LENGTH
            ? Outcome.fail(AttributeViolationReason.TOO_LONG)
            : Outcome.ok(stripped);
    }

    // Số JSON hữu hạn; chuỗi "16" là sai kiểu (đường nhập tệp tự đổi trước khi gọi)
    private static Outcome normalizeNumber(Object raw) {
        if (!(raw instanceof Number number)) {
            return Outcome.fail(AttributeViolationReason.TYPE_MISMATCH);
        }
        boolean finite = !(number instanceof Double || number instanceof Float) || Double.isFinite(number.doubleValue());
        return finite ? Outcome.ok(number) : Outcome.fail(AttributeViolationReason.TYPE_MISMATCH);
    }

    // YYYY-MM-DD, ngày phải có thật (2026-02-30 -> INVALID_DATE)
    private static Outcome normalizeDate(Object raw) {
        if (!(raw instanceof String text)) {
            return Outcome.fail(AttributeViolationReason.TYPE_MISMATCH);
        }
        if (!DATE_SHAPE.matcher(text).matches()) {
            return Outcome.fail(AttributeViolationReason.INVALID_DATE);
        }
        try {
            LocalDate.parse(text, DATE_FORMAT);
            return Outcome.ok(text);
        } catch (DateTimeParseException ex) {
            return Outcome.fail(AttributeViolationReason.INVALID_DATE);
        }
    }

    // Giá trị là MÃ lựa chọn, phân biệt hoa thường
    private static Outcome normalizeSelect(AttributeSpec spec, Object raw) {
        if (!(raw instanceof String code)) {
            return Outcome.fail(AttributeViolationReason.TYPE_MISMATCH);
        }
        return spec.optionCodes().contains(code) ? Outcome.ok(code) : Outcome.fail(AttributeViolationReason.UNKNOWN_OPTION);
    }

    // value null + reason null = văng sau chuẩn hóa
    private record Outcome(Object value, AttributeViolationReason reason) {

        static Outcome ok(Object value) {
            return new Outcome(value, null);
        }

        static Outcome fail(AttributeViolationReason reason) {
            return new Outcome(null, reason);
        }
    }

    private AttributeValidator() {}
}
