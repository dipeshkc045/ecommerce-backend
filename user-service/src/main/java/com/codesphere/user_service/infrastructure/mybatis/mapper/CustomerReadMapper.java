package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.user.entity.Customer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.UUID;

@Mapper
public interface CustomerReadMapper {

    @Select("""
        SELECT *
        FROM customers
        WHERE id = #{id}
    """)
    Customer findById(UUID id);

    @Select("""
        SELECT *
        FROM customers
        WHERE LOWER(email) = LOWER(#{email})
        LIMIT 1
    """)
    Customer findByEmail(String email);

    @Select("""
        SELECT *
        FROM customers
        WHERE phone = #{phone}
        LIMIT 1
    """)
    Customer findByPhone(String phone);

    @Select("""
        SELECT *
        FROM customers
        WHERE keycloak_id = #{keycloakId}
        LIMIT 1
    """)
    Customer findByKeycloakId(String keycloakId);

    @Select("""
        SELECT EXISTS(
            SELECT 1
            FROM customers
            WHERE LOWER(email) = LOWER(#{email})
        )
    """)
    boolean existsByEmail(String email);

    @Select("""
        SELECT EXISTS(
            SELECT 1
            FROM customers
            WHERE phone = #{phone}
        )
    """)
    boolean existsByPhone(String phone);

    @Select("""
        SELECT EXISTS(
            SELECT 1
            FROM customers
            WHERE keycloak_id = #{keycloakId}
        )
    """)
    boolean existsByKeycloakId(String keycloakId);
}

