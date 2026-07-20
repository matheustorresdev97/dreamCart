CREATE TABLE tb_orders (
    order_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_date   DATE,
    total_amount DECIMAL(10, 2),
    order_status VARCHAR(255) NOT NULL,
    user_id      BIGINT,
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES tb_user (id),
    CONSTRAINT ck_order_status CHECK (order_status IN ('PENDING', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED'))
);
