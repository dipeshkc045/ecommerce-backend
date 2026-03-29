package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.preferences.entity.UserPreferences;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.UUID;

@Mapper
public interface UserPreferencesReadMapper {

    @Select("""
        SELECT *
        FROM user_preferences
        WHERE user_id = #{userId}
        LIMIT 1
    """)
    UserPreferences findByUserId(UUID userId);
}

