CREATE TABLE roles (
    role_name VARCHAR(30) NOT NULL PRIMARY KEY
);

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE user_roles (
    user_id INT NOT NULL,
    role_name VARCHAR(30) NOT NULL,
    PRIMARY KEY (user_id, role_name),
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (role_name) REFERENCES roles(role_name) ON DELETE CASCADE
);


CREATE TABLE clients
(
    client_id    INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT UNIQUE,
    name         VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20)  NOT NULL,
    address      VARCHAR(150) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY(user_id) REFERENCES users(user_id)
);

CREATE TABLE suppliers
(
    supplier_id  INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20)  NOT NULL,
    address      VARCHAR(150) NOT NULL
);

CREATE TABLE products
(
    product_id  INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100)   NOT NULL,
    price       DECIMAL(10, 2) NOT NULL,
    stock       INT            NOT NULL DEFAULT 0,
    supplier_id INT            NOT NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers (supplier_id)
);

CREATE TABLE sales
(
    sale_id   INT AUTO_INCREMENT PRIMARY KEY,
    date      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    client_id INT      NOT NULL,
    FOREIGN KEY (client_id) REFERENCES clients (client_id)
);

CREATE TABLE sale_details
(
    detail_id  INT AUTO_INCREMENT PRIMARY KEY,
    sale_id    INT            NOT NULL,
    product_id INT            NOT NULL,
    quantity   INT            NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales (sale_id),
    FOREIGN KEY (product_id) REFERENCES products (product_id)
);

CREATE TABLE purchases
(
    purchase_id INT AUTO_INCREMENT PRIMARY KEY,
    date        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    supplier_id INT      NOT NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers (supplier_id)
);

CREATE TABLE purchase_details
(
    detail_id   INT AUTO_INCREMENT PRIMARY KEY,
    purchase_id INT            NOT NULL,
    product_id  INT            NOT NULL,
    quantity    INT            NOT NULL,
    unit_cost   DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (purchase_id) REFERENCES purchases (purchase_id),
    FOREIGN KEY (product_id) REFERENCES products (product_id)
);

