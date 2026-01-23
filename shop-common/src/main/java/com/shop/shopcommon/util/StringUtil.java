package com.shop.shopcommon.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public class StringUtil {
    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]+");
    private static final Pattern EDGES = Pattern.compile("^-|-$");

    public static String toSlug(String input) {
        if (input == null || input.isBlank()) {
            return "";
        }

        // Chuyển sang chữ thường
        String nowhitespace = WHITESPACE.matcher(input).replaceAll("-");

        // Chuẩn hóa Unicode và loại bỏ dấu tiếng Việt
        String normalized = Normalizer.normalize(nowhitespace, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        String slug = pattern.matcher(normalized).replaceAll("");

        // Chuyển sang chữ thường (lần nữa để đảm bảo) và thay thế đ/Đ
        slug = slug.toLowerCase(Locale.ENGLISH)
                .replaceAll("đ", "d")
                .replaceAll("Đ", "d");

        // Loại bỏ các ký tự không phải chữ cái/số và dấu gạch ngang
        slug = NON_LATIN.matcher(slug).replaceAll("");

        // Xử lý dấu gạch ngang thừa
        slug = slug.replaceAll("-+", "-");

        // Xóa dấu gạch ngang ở đầu và cuối
        slug = EDGES.matcher(slug).replaceAll("");

        return slug;
    }
}
