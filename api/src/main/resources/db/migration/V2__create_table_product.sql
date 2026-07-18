CREATE TABLE tb_product (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255),
    brand       VARCHAR(255),
    price       DECIMAL(10, 2),
    inventory   INT NOT NULL,
    description VARCHAR(255),
    category_id BIGINT,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES tb_category (id)
);
