CREATE TABLE tb_cart (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    user_id      BIGINT,
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES tb_user (id),
    CONSTRAINT uk_cart_user UNIQUE (user_id)
);
