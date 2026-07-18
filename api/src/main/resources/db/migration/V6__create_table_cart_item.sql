CREATE TABLE tb_cart_item (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    quantity    INT NOT NULL,
    unit_price  DECIMAL(10, 2),
    total_price DECIMAL(10, 2),
    product_id  BIGINT,
    cart_id     BIGINT,
    CONSTRAINT fk_cart_item_product FOREIGN KEY (product_id) REFERENCES tb_product (id),
    CONSTRAINT fk_cart_item_cart FOREIGN KEY (cart_id) REFERENCES tb_cart (id)
);
