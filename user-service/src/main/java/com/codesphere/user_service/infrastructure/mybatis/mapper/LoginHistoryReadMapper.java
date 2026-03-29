package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.security.entity.LoginHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.UUID;

@Mapper
public interface LoginHistoryReadMapper {

    @Select("""
        SELECT *
        FROM login_history
        WHERE user_id = #{userId}
          AND user_type = #{userType}
        ORDER BY login_timestamp DESC
        LIMIT #{limit} OFFSET #{offset}
    """)
    List<LoginHistory> findByUserAndType(@Param("userId") UUID userId,
                                         @Param("userType") LoginHistory.UserType userType,
                                         @Param("limit") int limit,
                                         @Param("offset") long offset);

    @Select("""
        SELECT COUNT(1)
        FROM login_history
        WHERE user_id = #{userId}
          AND user_type = #{userType}
    """)
    long countByUserAndType(@Param("userId") UUID userId,
                            @Param("userType") LoginHistory.UserType userType);
}

