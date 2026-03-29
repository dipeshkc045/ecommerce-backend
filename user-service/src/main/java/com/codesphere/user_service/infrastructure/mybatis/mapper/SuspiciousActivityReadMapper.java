package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.security.entity.SuspiciousActivity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.UUID;

@Mapper
public interface SuspiciousActivityReadMapper {

    @Select("""
        SELECT *
        FROM suspicious_activities
        WHERE user_id = #{userId}
        ORDER BY detected_at DESC
        LIMIT #{limit} OFFSET #{offset}
    """)
    List<SuspiciousActivity> findByUser(@Param("userId") UUID userId,
                                        @Param("limit") int limit,
                                        @Param("offset") long offset);

    @Select("""
        SELECT *
        FROM suspicious_activities
        WHERE user_id = #{userId}
          AND status = #{status}
        ORDER BY detected_at DESC
        LIMIT #{limit} OFFSET #{offset}
    """)
    List<SuspiciousActivity> findByUserAndStatus(@Param("userId") UUID userId,
                                                 @Param("status") SuspiciousActivity.Status status,
                                                 @Param("limit") int limit,
                                                 @Param("offset") long offset);

    @Select("""
        SELECT COUNT(1)
        FROM suspicious_activities
        WHERE user_id = #{userId}
    """)
    long countByUser(UUID userId);

    @Select("""
        SELECT COUNT(1)
        FROM suspicious_activities
        WHERE user_id = #{userId}
          AND status = #{status}
    """)
    long countByUserAndStatus(@Param("userId") UUID userId,
                              @Param("status") SuspiciousActivity.Status status);
}

