package com.fernirx.music_service.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;

/**
 * Enum Role dùng để phân quyền USER và ADMIN.
 *
 * LƯU Ý QUAN TRỌNG:
 * - Trong DB đang lưu giá trị là "admin" / "user" (chữ thường)
 * - Nhưng tên enum mặc định là ADMIN / USER (chữ hoa)
 * → Nếu không xử lý thì Hibernate sẽ gọi Enum.valueOf("admin") → lỗi No enum constant
 *
 * Giải pháp:
 * • @JsonValue + getValue()      → Khi serialize ra JSON → trả về "admin"/"user" (chữ thường)
 * • @JsonCreator + fromValue()  → Khi deserialize từ JSON → chấp nhận cả "admin", "ADMIN", "AdMiN"...
 * • Dùng thêm StringToEnumConverter ở dưới để Hibernate đọc đúng từ DB
 */
public enum Role {
    USER("user"),
    ADMIN("admin");

    private final String value;

    Role(String value) {
        this.value = value;
    }

    /** Dùng để Jackson ghi ra JSON đúng giá trị trong DB (admin/user) */
    @JsonValue
    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }

    /**
     * Dùng để Jackson (và một số trường hợp khác) có thể convert từ String về enum
     * Không phân biệt hoa thường → "admin", "ADMIN", "AdMiN" đều được
     */
    @JsonCreator
    public static Role fromValue(String value) {
        if (value == null) return null;
        return Arrays.stream(values())
                .filter(r -> r.value.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown role: " + value));
    }
}