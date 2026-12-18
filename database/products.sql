-- ============================================================
--  Products for the WorkShop project (MySQL 8.0.16 or newer)
--  Run this once in MySQL Workbench or the mysql command line:
--      mysql -u root -p < database/products.sql
--  It is safe to run again: nothing is created twice.
-- ============================================================

CREATE DATABASE IF NOT EXISTS workshop;
USE workshop;

-- ------------------------------------------------------------
--  CATEGORIES
--  The "Category" drop-down on the Products page is filled
--  from this table. To add a new category, just insert a row:
--      INSERT INTO categories (name) VALUES ('Toys');
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS categories (
    name VARCHAR(50) NOT NULL,
    PRIMARY KEY (name)
);

INSERT IGNORE INTO categories (name) VALUES
    ('Accessories'),
    ('Cleaning'),
    ('Electronics'),
    ('Food & Drinks'),
    ('Furniture'),
    ('Other'),
    ('Stationery');

-- ------------------------------------------------------------
--  PRODUCTS
--  id          typed in by the user (like Clients), so no AUTO_INCREMENT
--  category    must be one of the categories above (drop-down)
--  unit        Piece / Box / Pack (radio buttons)
--  available   1 = for sale, 0 = hidden from sale (checkbox)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS products (
    id          INT                        NOT NULL,
    name        VARCHAR(100)               NOT NULL,
    category    VARCHAR(50)                NOT NULL,
    price       DECIMAL(10, 2)             NOT NULL,
    quantity    INT                        NOT NULL DEFAULT 0,
    unit        ENUM('Piece','Box','Pack') NOT NULL DEFAULT 'Piece',
    available   BOOLEAN                    NOT NULL DEFAULT TRUE,
    description VARCHAR(255)               NULL,

    PRIMARY KEY (id),
    INDEX idx_products_name (name),

    -- a product's category must exist; renaming a category renames it
    -- in its products too, and a category in use can't be deleted
    CONSTRAINT fk_products_category FOREIGN KEY (category)
        REFERENCES categories (name)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    CONSTRAINT chk_products_id       CHECK (id > 0),
    CONSTRAINT chk_products_price    CHECK (price >= 0),
    CONSTRAINT chk_products_quantity CHECK (quantity >= 0)
);

-- ------------------------------------------------------------
--  LOW STOCK VIEW: products for sale with 5 or fewer left.
--  Use it in reports:  SELECT * FROM low_stock_products;
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW low_stock_products AS
    SELECT id, name, category, quantity, unit
    FROM products
    WHERE available = TRUE AND quantity <= 5
    ORDER BY quantity;

-- ------------------------------------------------------------
--  Sample data (optional: delete this part if you don't want it)
-- ------------------------------------------------------------
INSERT IGNORE INTO products (id, name, category, price, quantity, unit, available, description) VALUES
    (1, 'Wireless Mouse',      'Electronics',    15.99,  40, 'Piece', TRUE,  '2.4 GHz, USB receiver'),
    (2, 'Mechanical Keyboard', 'Electronics',    59.90,   4, 'Piece', TRUE,  'Blue switches'),
    (3, 'USB-C Cable 1m',      'Accessories',     6.50, 120, 'Piece', TRUE,  NULL),
    (4, 'Office Chair',        'Furniture',     129.00,   3, 'Piece', TRUE,  'Adjustable height'),
    (5, 'A4 Paper',            'Stationery',      4.75, 200, 'Pack',  TRUE,  '500 sheets, 80 g/m2'),
    (6, 'Blue Pens',           'Stationery',      3.20,  60, 'Box',   TRUE,  'Box of 12'),
    (7, 'Mineral Water',       'Food & Drinks',   2.50,  30, 'Pack',  TRUE,  'Pack of 6 x 1.5 L'),
    (8, 'Old Model Webcam',    'Electronics',    25.00,  10, 'Piece', FALSE, 'Discontinued');

-- ------------------------------------------------------------
--  ONLY if you already ran the FIRST version of this file
--  (products table without unit/available), run these once:
--
--  ALTER TABLE products
--      ADD COLUMN unit ENUM('Piece','Box','Pack') NOT NULL DEFAULT 'Piece' AFTER quantity,
--      ADD COLUMN available BOOLEAN NOT NULL DEFAULT TRUE AFTER unit,
--      DROP INDEX idx_products_category;
--  INSERT IGNORE INTO categories (name) SELECT DISTINCT category FROM products;
--  ALTER TABLE products
--      ADD CONSTRAINT fk_products_category FOREIGN KEY (category)
--      REFERENCES categories (name) ON UPDATE CASCADE ON DELETE RESTRICT;
-- ------------------------------------------------------------

-- ------------------------------------------------------------
--  Note for the Orders page (later): an order line should point
--  to a product like this, so changing a product's id updates its
--  orders, and a product that is in an order can't be deleted:
--
--    product_id INT NOT NULL,
--    FOREIGN KEY (product_id) REFERENCES products (id)
--        ON UPDATE CASCADE ON DELETE RESTRICT
-- ------------------------------------------------------------
