package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.loyalty.entity.LoyaltyTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.UUID;

@Mapper
public interface LoyaltyTransactionReadMapper {

    @Select("""
        SELECT *
        FROM loyalty_transactions
        WHERE user_id = #{userId}
        ORDER BY transaction_timestamp DESC
        LIMIT #{limit} OFFSET #{offset}
    """)
    List<LoyaltyTransaction> findByUserId(@Param("userId") UUID userId,
                                          @Param("limit") int limit,
                                          @Param("offset") long offset);

    @Select("""
        SELECT COUNT(1)
        FROM loyalty_transactions
        WHERE user_id = #{userId}
    """)
    long countByUserId(UUID userId);
}

