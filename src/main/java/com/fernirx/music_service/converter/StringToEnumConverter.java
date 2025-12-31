
package com.fernirx.music_service.converter;

import com.fernirx.music_service.enums.Role;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class StringToEnumConverter implements AttributeConverter<Role, String> {

    @Override
    public String convertToDatabaseColumn(Role role) {
        return role == null ? null : role.getValue();
    }

    @Override
    public Role convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return Role.ADMIN.getValue().equalsIgnoreCase(dbData) ? Role.ADMIN : Role.USER;
    }
}