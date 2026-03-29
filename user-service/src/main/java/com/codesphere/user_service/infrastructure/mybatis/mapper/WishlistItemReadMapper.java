package com.codesphere.user_service.infrastructure.mybatis.mapper;

import com.codesphere.user_service.domain.wishlist.entity.WishlistItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.UUID;

@Mapper
public interface WishlistItemReadMapper {

    @Select("""
        SELECT *
        FROM wishlist_items
        WHERE id = #{id}
    """)
    WishlistItem findById(UUID id);

    @Select("""
        SELECT *
        FROM wishlist_items
        WHERE wishlist_id = #{wishlistId}
        ORDER BY added_at DESC
    """)
    List<WishlistItem> findByWishlistId(UUID wishlistId);

    @Select("""
        SELECT *
        FROM wishlist_items
        WHERE wishlist_id = #{wishlistId}
          AND product_id = #{productId}
        LIMIT 1
    """)
    WishlistItem findByWishlistIdAndProductId(@Param("wishlistId") UUID wishlistId,
                                              @Param("productId") UUID productId);
}

