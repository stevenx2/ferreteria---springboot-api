INSERT INTO users (username, password, enabled) VALUES
('marco_cliente', '$2a$10$scYaCDwJZuCyU/M8035rQe1WKMOgTpCSx5SIk1Mg0SGRBYkEwkqQO', FALSE);

SET @marco_id = LAST_INSERT_ID();

INSERT INTO clients (client_id ,name, phone_number, address, user_id,active) VALUES
(7,'Marco Barbablanca', '3173952789', 'Transversal 54 # 70-20, Medellín', @marco_id,FALSE);

INSERT INTO user_roles (user_id, role_name) VALUES
(@marco_id, 'CLIENT');
