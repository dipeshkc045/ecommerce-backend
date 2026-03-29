package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.payment.entity.PaymentMethod;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Mapper
public interface PaymentMethodReadMapper {

    @Select("""
        SELECT *
        FROM payment_methods
        WHERE id = #{id}
    """)
    PaymentMethod findById(UUID id);

    @Select("""
        SELECT *
        FROM payment_methods
        WHERE user_id = #{userId}
          AND user_type = #{userType}
        ORDER BY created_at DESC
    """)
    List<PaymentMethod> findByUserIdAndUserType(@Param("userId") UUID userId,
                                                @Param("userType") PaymentMethod.UserType userType);

    @Select("""
        SELECT *
        FROM payment_methods
        WHERE user_id = #{userId}
          AND user_type = #{userType}
          AND is_default = TRUE
        LIMIT 1
    """)
    PaymentMethod findDefaultByUser(@Param("userId") UUID userId,
                                    @Param("userType") PaymentMethod.UserType userType);

    @Select("""
        SELECT *
        FROM payment_methods
        WHERE user_id = #{userId}
          AND user_type = #{userType}
          AND is_active = TRUE
        ORDER BY created_at DESC
    """)
    List<PaymentMethod> findActiveByUser(@Param("userId") UUID userId,
                                         @Param("userType") PaymentMethod.UserType userType);

    @Select("""
        SELECT *
        FROM payment_methods
        WHERE token = #{token}
        LIMIT 1
    """)
    PaymentMethod findByToken(String token);

    @Select("""
        SELECT *
        FROM payment_methods
        WHERE expiry_date = #{expiryDate}
          AND is_active = TRUE
        ORDER BY updated_at DESC
    """)
    List<PaymentMethod> findActiveByExpiryDate(LocalDate expiryDate);
}

