package com.training.assetmanagement.shared.persistence;

// Mẫu LIKE "chứa" an toàn: Thoát \ % _ trong từ khóa (VD "50%" không thành ký tự đại diện)
public final class LikePatterns {

    public static final char ESCAPE = '\\';
    private static final String WILDCARD = "%";

    public static String contains(String text) {
        return WILDCARD + escape(text.trim()) + WILDCARD;
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private LikePatterns() {}
}
