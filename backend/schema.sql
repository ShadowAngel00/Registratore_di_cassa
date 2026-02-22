CREATE DATABASE IF NOT EXISTS bakery_pos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bakery_pos;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('admin','cashier') NOT NULL DEFAULT 'cashier',
  active TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS categories (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS suppliers (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  vat_number VARCHAR(30),
  phone VARCHAR(50),
  email VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS products (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  code VARCHAR(50) NOT NULL UNIQUE,
  category_id INT NOT NULL,
  unit_type ENUM('unit','weight') NOT NULL,
  price_gross_cents INT NOT NULL,
  vat_rate FLOAT NOT NULL,
  active TINYINT(1) NOT NULL DEFAULT 1,
  CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE IF NOT EXISTS product_suppliers (
  id INT AUTO_INCREMENT PRIMARY KEY,
  product_id INT NOT NULL,
  supplier_id INT NOT NULL,
  purchase_price_cents INT NOT NULL,
  CONSTRAINT fk_ps_product FOREIGN KEY (product_id) REFERENCES products(id),
  CONSTRAINT fk_ps_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
);

CREATE TABLE IF NOT EXISTS cash_sessions (
  id INT AUTO_INCREMENT PRIMARY KEY,
  opened_at DATETIME NOT NULL,
  closed_at DATETIME,
  opening_amount_cents INT NOT NULL,
  closing_amount_cents INT,
  expected_amount_cents INT,
  difference_cents INT,
  opened_by_id INT NOT NULL,
  closed_by_id INT,
  active TINYINT(1) NOT NULL DEFAULT 1,
  CONSTRAINT fk_cs_opened_by FOREIGN KEY (opened_by_id) REFERENCES users(id),
  CONSTRAINT fk_cs_closed_by FOREIGN KEY (closed_by_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS receipts (
  id INT AUTO_INCREMENT PRIMARY KEY,
  cash_session_id INT NOT NULL,
  number INT NOT NULL,
  created_at DATETIME NOT NULL,
  operator_id INT NOT NULL,
  status ENUM('issued','cancelled') NOT NULL DEFAULT 'issued',
  total_net_cents INT NOT NULL,
  total_tax_cents INT NOT NULL,
  total_gross_cents INT NOT NULL,
  table_label VARCHAR(50),
  eat_in TINYINT(1) NOT NULL DEFAULT 0,
  CONSTRAINT fk_r_session FOREIGN KEY (cash_session_id) REFERENCES cash_sessions(id),
  CONSTRAINT fk_r_operator FOREIGN KEY (operator_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS receipt_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  receipt_id INT NOT NULL,
  product_id INT NOT NULL,
  quantity DOUBLE NOT NULL,
  unit_price_gross_cents INT NOT NULL,
  discount_gross_cents INT NOT NULL DEFAULT 0,
  total_net_cents INT NOT NULL,
  total_tax_cents INT NOT NULL,
  total_gross_cents INT NOT NULL,
  CONSTRAINT fk_ri_receipt FOREIGN KEY (receipt_id) REFERENCES receipts(id),
  CONSTRAINT fk_ri_product FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS payments (
  id INT AUTO_INCREMENT PRIMARY KEY,
  receipt_id INT NOT NULL,
  method ENUM('cash','card') NOT NULL,
  amount_cents INT NOT NULL,
  CONSTRAINT fk_p_receipt FOREIGN KEY (receipt_id) REFERENCES receipts(id)
);

CREATE INDEX idx_receipts_created_at ON receipts(created_at);
CREATE INDEX idx_payments_method ON payments(method);
