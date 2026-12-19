-- ============================================================
--  Orders for the WorkShop project
--  Run this in MySQL Workbench AFTER clients.sql and products.sql
--  (an order points to a client and a product).
--  It is safe to run again: nothing is created twice.
-- ============================================================

CREATE DATABASE IF NOT EXISTS workshop;
USE workshop;

CREATE TABLE IF NOT EXISTS orders (
    id         INT         NOT NULL,
    client_id  INT         NOT NULL,
    product_id INT         NOT NULL,
    quantity   INT         NOT NULL DEFAULT 1,
    order_date DATE        NOT NULL,
    status     VARCHAR(20) NOT NULL DEFAULT 'Pending',

    PRIMARY KEY (id),

    -- the client and product must exist; changing their id updates the order,
    -- and a client or product that has orders can't be deleted
    CONSTRAINT fk_orders_client FOREIGN KEY (client_id)
        REFERENCES clients (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_orders_product FOREIGN KEY (product_id)
        REFERENCES products (id) ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT chk_orders_quantity CHECK (quantity > 0)
);

-- Sample data (uses client 1 and 2 from clients.sql, products 1, 3 and 5 from products.sql)
INSERT IGNORE INTO orders (id, client_id, product_id, quantity, order_date, status) VALUES
    (1, 1, 1, 2,  '2026-12-15', 'Delivered'),
    (2, 2, 3, 5,  '2026-12-17', 'Shipped'),
    (3, 1, 5, 10, '2026-12-18', 'Pending');
