-- ==========================================
-- LIMPIAR TABLAS
-- ==========================================

-- 1. Eliminar primero los registros de las tablas dependientes o intermedias
DELETE FROM purchase_details;
DELETE FROM sale_details;
DELETE FROM user_roles;

-- 2. Eliminar compras y ventas
DELETE FROM purchases;
DELETE FROM sales;

-- 3. Eliminar productos y clientes (clients depende de users, debe borrarse antes)
DELETE FROM products;
DELETE FROM clients;

-- 4. Eliminar proveedores, usuarios y roles
DELETE FROM suppliers;
DELETE FROM users;
DELETE FROM roles;


-- ==========================================
-- RESTABLECER AUTO_INCREMENT
-- ==========================================

ALTER TABLE purchase_details AUTO_INCREMENT = 1;
ALTER TABLE sale_details AUTO_INCREMENT = 1;
ALTER TABLE purchases AUTO_INCREMENT = 1;
ALTER TABLE sales AUTO_INCREMENT = 1;
ALTER TABLE products AUTO_INCREMENT = 1;
ALTER TABLE suppliers AUTO_INCREMENT = 1;
ALTER TABLE clients AUTO_INCREMENT = 1;
ALTER TABLE users AUTO_INCREMENT = 1;