package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.user.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.UUID;

@Mapper
public interface MerchantReadMapper {

    @Select("""
        SELECT *
        FROM merchants
        WHERE id = #{id}
    """)
    Merchant findById(UUID id);

    @Select("""
        SELECT *
        FROM merchants
        WHERE LOWER(email) = LOWER(#{email})
        LIMIT 1
    """)
    Merchant findByEmail(String email);

    @Select("""
        SELECT *
        FROM merchants
        WHERE phone = #{phone}
        LIMIT 1
    """)
    Merchant findByPhone(String phone);

    @Select("""
        SELECT *
        FROM merchants
        WHERE keycloak_id = #{keycloakId}
        LIMIT 1
    """)
    Merchant findByKeycloakId(String keycloakId);

    @Select("""
        SELECT *
        FROM merchants
        WHERE tax_id = #{taxId}
        LIMIT 1
    """)
    Merchant findByTaxId(String taxId);

    @Select("""
        SELECT EXISTS(
            SELECT 1
            FROM merchants
            WHERE LOWER(email) = LOWER(#{email})
        )
    """)
    boolean existsByEmail(String email);

    @Select("""
        SELECT EXISTS(
            SELECT 1
            FROM merchants
            WHERE phone = #{phone}
        )
    """)
    boolean existsByPhone(String phone);

    @Select("""
        SELECT EXISTS(
            SELECT 1
            FROM merchants
            WHERE tax_id = #{taxId}
        )
    """)
    boolean existsByTaxId(String taxId);

    @Select("""
        SELECT EXISTS(
            SELECT 1
            FROM merchants
            WHERE keycloak_id = #{keycloakId}
        )
    """)
    boolean existsByKeycloakId(String keycloakId);
}

