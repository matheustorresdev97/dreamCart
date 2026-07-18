CREATE TABLE tb_image (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_name    VARCHAR(255),
    file_type    VARCHAR(255),
    image        LONGBLOB,
    download_url VARCHAR(255),
    product_id   BIGINT,
    CONSTRAINT fk_image_product FOREIGN KEY (product_id) REFERENCES tb_product (id)
);
