CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(50),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INTEGER DEFAULT 0,
    category VARCHAR(100),
    image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    status VARCHAR(50) DEFAULT 'NEW',
    total_amount DECIMAL(10,2),
    delivery_type VARCHAR(50),
    delivery_address TEXT,
    delivery_cost DECIMAL(10,2),
    has_insurance BOOLEAN DEFAULT FALSE,
    has_gift_wrap BOOLEAN DEFAULT FALSE,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT REFERENCES orders(id),
    product_id BIGINT REFERENCES products(id),
    quantity INTEGER NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    is_bundle BOOLEAN DEFAULT FALSE,
    bundle_name VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS order_status_history (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT REFERENCES orders(id),
    old_status VARCHAR(50),
    new_status VARCHAR(50),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    comment TEXT
);

CREATE TABLE IF NOT EXISTS payments (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT REFERENCES orders(id),
    payment_type VARCHAR(50),
    amount DECIMAL(10,2),
    status VARCHAR(50) DEFAULT 'PENDING',
    transaction_id VARCHAR(255),
    paid_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS deliveries (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT REFERENCES orders(id),
    delivery_type VARCHAR(50),
    tracking_number VARCHAR(255),
    estimated_days INTEGER,
    cost DECIMAL(10,2),
    status VARCHAR(50) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =====================================================================
-- SEED DATA
-- =====================================================================

-- Users (5)
INSERT INTO users (name, email, phone, address) VALUES
('Алексей Иванов', 'alexey@example.com', '+7 900 123-45-67', 'Москва, ул. Ленина, 10'),
('Мария Петрова', 'maria@example.com', '+7 911 234-56-78', 'Санкт-Петербург, пр. Невский, 5'),
('Дмитрий Сидоров', 'dmitry@example.com', '+7 922 345-67-89', 'Новосибирск, ул. Советская, 22'),
('Елена Козлова', 'elena@example.com', '+7 933 456-78-90', 'Екатеринбург, ул. Мира, 8'),
('Сергей Новиков', 'sergey@example.com', '+7 944 567-89-01', 'Казань, ул. Баумана, 15')
ON CONFLICT DO NOTHING;

-- Products: add image_url column, then insert 10 products
ALTER TABLE products ADD COLUMN IF NOT EXISTS image_url VARCHAR(500);

INSERT INTO products (name, description, price, stock_quantity, category, image_url) VALUES
('iPhone 15 Pro', 'Смартфон Apple с чипом A17 Pro, 256GB', 89990.00, 15, 'Электроника', NULL),
('Samsung Galaxy S24', 'Флагманский Android смартфон, 128GB', 74990.00, 20, 'Электроника', NULL),
('MacBook Air M3', 'Ноутбук Apple 13", 8GB RAM, 256GB SSD', 129990.00, 8, 'Компьютеры', NULL),
('Sony WH-1000XM5', 'Беспроводные наушники с шумоподавлением', 24990.00, 30, 'Аудио', NULL),
('Nike Air Max 270', 'Кроссовки мужские, размер 42', 9990.00, 50, 'Одежда', NULL),
('Adidas Ultraboost 23', 'Беговые кроссовки, размер 41', 12990.00, 40, 'Одежда', NULL),
('Xiaomi Robot Vacuum', 'Робот-пылесос с влажной уборкой', 19990.00, 12, 'Бытовая техника', NULL),
('Kindle Paperwhite', 'Электронная книга, 8GB, без рекламы', 8990.00, 25, 'Электроника', NULL),
('LEGO Technic 42156', 'Конструктор LEGO, 1400 деталей', 5990.00, 35, 'Игрушки', NULL),
('Кофемашина DeLonghi', 'Автоматическая кофемашина ECAM 290.61', 44990.00, 10, 'Бытовая техника', NULL)
ON CONFLICT DO NOTHING;

-- Orders (5 in various states)

-- NEW order
INSERT INTO orders (user_id, status, total_amount, delivery_type, delivery_address, delivery_cost, has_insurance, has_gift_wrap, notes)
VALUES (1, 'NEW', 99980.00, 'STANDARD', 'Москва, ул. Ленина, 10', 200.00, false, false, 'Позвонить перед доставкой')
ON CONFLICT DO NOTHING;

-- PAID order
INSERT INTO orders (user_id, status, total_amount, delivery_type, delivery_address, delivery_cost, has_insurance, has_gift_wrap, notes)
VALUES (2, 'PAID', 25190.00, 'EXPRESS', 'Санкт-Петербург, пр. Невский, 5', 500.00, true, false, '')
ON CONFLICT DO NOTHING;

-- SHIPPED order
INSERT INTO orders (user_id, status, total_amount, delivery_type, delivery_address, delivery_cost, has_insurance, has_gift_wrap, notes)
VALUES (3, 'SHIPPED', 130190.00, 'EXPRESS', 'Новосибирск, ул. Советская, 22', 500.00, true, true, 'Хрупкий товар')
ON CONFLICT DO NOTHING;

-- DELIVERED order
INSERT INTO orders (user_id, status, total_amount, delivery_type, delivery_address, delivery_cost, has_insurance, has_gift_wrap, notes)
VALUES (4, 'DELIVERED', 10190.00, 'STANDARD', 'Екатеринбург, ул. Мира, 8', 200.00, false, false, '')
ON CONFLICT DO NOTHING;

-- CANCELLED order
INSERT INTO orders (user_id, status, total_amount, delivery_type, delivery_address, delivery_cost, has_insurance, has_gift_wrap, notes)
VALUES (5, 'CANCELLED', 74990.00, 'PICKUP', '', 0.00, false, false, 'Отменён клиентом')
ON CONFLICT DO NOTHING;

-- Order items

-- Items for order 1 (NEW)
INSERT INTO order_items (order_id, product_id, quantity, unit_price)
SELECT o.id, p.id, 1, p.price FROM orders o, products p
WHERE o.user_id=1 AND o.status='NEW' AND p.name='iPhone 15 Pro' LIMIT 1 ON CONFLICT DO NOTHING;
INSERT INTO order_items (order_id, product_id, quantity, unit_price)
SELECT o.id, p.id, 1, p.price FROM orders o, products p
WHERE o.user_id=1 AND o.status='NEW' AND p.name='Sony WH-1000XM5' LIMIT 1 ON CONFLICT DO NOTHING;

-- Items for order 2 (PAID)
INSERT INTO order_items (order_id, product_id, quantity, unit_price)
SELECT o.id, p.id, 1, p.price FROM orders o, products p
WHERE o.user_id=2 AND o.status='PAID' AND p.name='Sony WH-1000XM5' LIMIT 1 ON CONFLICT DO NOTHING;

-- Items for order 3 (SHIPPED)
INSERT INTO order_items (order_id, product_id, quantity, unit_price)
SELECT o.id, p.id, 1, p.price FROM orders o, products p
WHERE o.user_id=3 AND o.status='SHIPPED' AND p.name='MacBook Air M3' LIMIT 1 ON CONFLICT DO NOTHING;

-- Items for order 4 (DELIVERED)
INSERT INTO order_items (order_id, product_id, quantity, unit_price)
SELECT o.id, p.id, 1, p.price FROM orders o, products p
WHERE o.user_id=4 AND o.status='DELIVERED' AND p.name='Nike Air Max 270' LIMIT 1 ON CONFLICT DO NOTHING;

-- Items for order 5 (CANCELLED)
INSERT INTO order_items (order_id, product_id, quantity, unit_price)
SELECT o.id, p.id, 1, p.price FROM orders o, products p
WHERE o.user_id=5 AND o.status='CANCELLED' AND p.name='Samsung Galaxy S24' LIMIT 1 ON CONFLICT DO NOTHING;

-- Order status history
INSERT INTO order_status_history (order_id, old_status, new_status, comment)
SELECT o.id, 'NEW', 'PAID', 'Оплачено картой' FROM orders o WHERE o.user_id=2 AND o.status='PAID' LIMIT 1 ON CONFLICT DO NOTHING;

INSERT INTO order_status_history (order_id, old_status, new_status, comment)
SELECT o.id, 'NEW', 'PAID', 'Оплачено' FROM orders o WHERE o.user_id=3 AND o.status='SHIPPED' LIMIT 1 ON CONFLICT DO NOTHING;
INSERT INTO order_status_history (order_id, old_status, new_status, comment)
SELECT o.id, 'PAID', 'SHIPPED', 'Передан в службу доставки' FROM orders o WHERE o.user_id=3 AND o.status='SHIPPED' LIMIT 1 ON CONFLICT DO NOTHING;

INSERT INTO order_status_history (order_id, old_status, new_status, comment)
SELECT o.id, 'NEW', 'PAID', 'Оплачено' FROM orders o WHERE o.user_id=4 AND o.status='DELIVERED' LIMIT 1 ON CONFLICT DO NOTHING;
INSERT INTO order_status_history (order_id, old_status, new_status, comment)
SELECT o.id, 'PAID', 'SHIPPED', 'Отправлен' FROM orders o WHERE o.user_id=4 AND o.status='DELIVERED' LIMIT 1 ON CONFLICT DO NOTHING;
INSERT INTO order_status_history (order_id, old_status, new_status, comment)
SELECT o.id, 'SHIPPED', 'DELIVERED', 'Доставлен получателю' FROM orders o WHERE o.user_id=4 AND o.status='DELIVERED' LIMIT 1 ON CONFLICT DO NOTHING;

INSERT INTO order_status_history (order_id, old_status, new_status, comment)
SELECT o.id, 'NEW', 'CANCELLED', 'Отменён по запросу клиента' FROM orders o WHERE o.user_id=5 AND o.status='CANCELLED' LIMIT 1 ON CONFLICT DO NOTHING;

-- Payments
INSERT INTO payments (order_id, payment_type, amount, status, transaction_id, paid_at)
SELECT o.id, 'STRIPE', o.total_amount, 'COMPLETED', 'TXN-STRIPE-001', NOW()
FROM orders o WHERE o.user_id=2 AND o.status='PAID' LIMIT 1 ON CONFLICT DO NOTHING;

INSERT INTO payments (order_id, payment_type, amount, status, transaction_id, paid_at)
SELECT o.id, 'PAYPAL', o.total_amount, 'COMPLETED', 'TXN-PAYPAL-002', NOW()
FROM orders o WHERE o.user_id=3 AND o.status='SHIPPED' LIMIT 1 ON CONFLICT DO NOTHING;

INSERT INTO payments (order_id, payment_type, amount, status, transaction_id, paid_at)
SELECT o.id, 'CASH', o.total_amount, 'COMPLETED', 'TXN-CASH-003', NOW()
FROM orders o WHERE o.user_id=4 AND o.status='DELIVERED' LIMIT 1 ON CONFLICT DO NOTHING;

-- Auth columns (added by migration)
ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(20) DEFAULT 'CUSTOMER';
ALTER TABLE users ADD COLUMN IF NOT EXISTS password_hash VARCHAR(32);

-- Set roles and MD5 passwords
-- alexey@example.com → ADMIN, password: admin123
UPDATE users SET role = 'ADMIN', password_hash = md5('admin123') WHERE email = 'alexey@example.com';
-- all other users → CUSTOMER, password: 123456
UPDATE users SET role = 'CUSTOMER', password_hash = md5('123456') WHERE email != 'alexey@example.com';
