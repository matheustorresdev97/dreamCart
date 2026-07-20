CREATE TABLE tb_order_items (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    quantity   INT NOT NULL,
    price      DECIMAL(10, 2),
    order_id   BIGINT,
    product_id BIGINT,
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES tb_orders (order_id),
    CONSTRAINT fk_order_item_product FOREIGN KEY (product_id) REFERENCES tb_product (id)
);
