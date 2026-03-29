package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.security.entity.SecuritySession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.UUID;

@Mapper
public interface SecuritySessionReadMapper {

    @Select("""
        SELECT *
        FROM security_sessions
        WHERE id = #{id}
    """)
    SecuritySession findById(UUID id);

    @Select("""
        SELECT *
        FROM security_sessions
        WHERE user_id = #{userId}
          AND user_type = #{userType}
          AND is_active = TRUE
        ORDER BY last_activity_at DESC
    """)
    List<SecuritySession> findActiveByUser(@Param("userId") UUID userId,
                                           @Param("userType") SecuritySession.UserType userType);

    @Select("""
        SELECT *
        FROM security_sessions
        WHERE token = #{token}
        LIMIT 1
    """)
    SecuritySession findByToken(String token);
}

