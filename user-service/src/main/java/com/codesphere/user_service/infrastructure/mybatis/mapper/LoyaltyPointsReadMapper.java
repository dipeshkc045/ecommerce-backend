package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.loyalty.entity.LoyaltyPoints;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.UUID;

@Mapper
public interface LoyaltyPointsReadMapper {

    @Select("""
        SELECT *
        FROM loyalty_points
        WHERE user_id = #{userId}
        LIMIT 1
    """)
    LoyaltyPoints findByUserId(UUID userId);

    @Select("""
        SELECT *
        FROM loyalty_points
        WHERE referral_code = #{referralCode}
        LIMIT 1
    """)
    LoyaltyPoints findByReferralCode(String referralCode);
}

