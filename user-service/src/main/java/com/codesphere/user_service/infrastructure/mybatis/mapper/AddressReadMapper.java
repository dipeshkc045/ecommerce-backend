package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.address.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.UUID;

@Mapper
public interface AddressReadMapper {

    @Select("""
        SELECT *
        FROM addresses
        WHERE id = #{id}
    """)
    Address findById(UUID id);

    @Select("""
        SELECT *
        FROM addresses
        WHERE user_id = #{userId}
          AND user_type = #{userType}
        ORDER BY created_at DESC
    """)
    List<Address> findByUserIdAndUserType(@Param("userId") UUID userId,
                                          @Param("userType") Address.UserType userType);

    @Select("""
        SELECT *
        FROM addresses
        WHERE user_id = #{userId}
          AND user_type = #{userType}
          AND is_default = TRUE
        LIMIT 1
    """)
    Address findDefaultAddress(@Param("userId") UUID userId,
                               @Param("userType") Address.UserType userType);

    @Select("""
        SELECT *
        FROM addresses
        WHERE user_id = #{userId}
          AND user_type = #{userType}
          AND is_active = TRUE
        ORDER BY created_at DESC
    """)
    List<Address> findActiveAddresses(@Param("userId") UUID userId,
                                      @Param("userType") Address.UserType userType);
}

