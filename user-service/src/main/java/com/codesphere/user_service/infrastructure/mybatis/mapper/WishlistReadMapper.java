package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.wishlist.entity.Wishlist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.UUID;

@Mapper
public interface WishlistReadMapper {

    @Select("""
        SELECT *
        FROM wishlists
        WHERE id = #{id}
    """)
    Wishlist findById(UUID id);

    @Select("""
        SELECT *
        FROM wishlists
        WHERE user_id = #{userId}
        ORDER BY created_at DESC
    """)
    List<Wishlist> findByUserId(UUID userId);

    @Select("""
        SELECT *
        FROM wishlists
        WHERE user_id = #{userId}
          AND is_default = TRUE
        LIMIT 1
    """)
    Wishlist findDefaultByUserId(UUID userId);

    @Select("""
        SELECT *
        FROM wishlists
        WHERE share_token = #{shareToken}
        LIMIT 1
    """)
    Wishlist findByShareToken(String shareToken);
}

