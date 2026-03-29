CREATE TABLE wishlists (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    is_shared BOOLEAN NOT NULL DEFAULT FALSE,
    share_token VARCHAR(255),
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE wishlist_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    wishlist_id UUID NOT NULL,
    product_id UUID NOT NULL,
    product_name VARCHAR(255),
    product_image_url VARCHAR(500),
    price_at_added DECIMAL(10, 2),
    current_price DECIMAL(10, 2),
    price_drop_alert_enabled BOOLEAN DEFAULT TRUE,
    back_in_stock_alert_enabled BOOLEAN DEFAULT TRUE,
    price_drop_alert_sent_at TIMESTAMP,
    back_in_stock_alert_sent_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (wishlist_id) REFERENCES wishlists(id) ON DELETE CASCADE
);

CREATE INDEX idx_wishlist_user_id ON wishlists(user_id);
CREATE INDEX idx_wishlist_shared ON wishlists(is_shared);
CREATE INDEX idx_wishlist_item_wishlist_id ON wishlist_items(wishlist_id);
CREATE INDEX idx_wishlist_item_product_id ON wishlist_items(product_id);
