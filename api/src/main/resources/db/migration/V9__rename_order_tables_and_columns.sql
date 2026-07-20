ALTER TABLE tb_orders RENAME TO tb_order;
ALTER TABLE tb_order_items RENAME TO tb_order_item;
ALTER TABLE tb_order RENAME COLUMN order_id TO id;
