CREATE DATABASE IF NOT EXISTS restaurante_lab CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE restaurante_lab;
CREATE TABLE IF NOT EXISTS mesa (id INT PRIMARY KEY, numero INT NOT NULL UNIQUE);
CREATE TABLE IF NOT EXISTS plato (id INT PRIMARY KEY, nombre VARCHAR(100) NOT NULL, precio DECIMAL(10,2) NOT NULL, CHECK(precio>=0));
CREATE TABLE IF NOT EXISTS pedido (id BIGINT PRIMARY KEY AUTO_INCREMENT, mesa_id INT NOT NULL, fecha_hora DATETIME NOT NULL, presupuesto DECIMAL(12,2) NOT NULL, CONSTRAINT fk_pedido_mesa FOREIGN KEY (mesa_id) REFERENCES mesa(id));
CREATE TABLE IF NOT EXISTS detalle_pedido (id BIGINT PRIMARY KEY AUTO_INCREMENT, pedido_id BIGINT NOT NULL, plato_id INT NOT NULL, cantidad INT NOT NULL, precio_unitario DECIMAL(10,2) NOT NULL, importe DECIMAL(12,2) NOT NULL, CONSTRAINT fk_detalle_pedido FOREIGN KEY(pedido_id) REFERENCES pedido(id),CONSTRAINT fk_detalle_plato FOREIGN KEY(plato_id) REFERENCES plato(id),CHECK(cantidad>0));
INSERT INTO mesa(id,numero) VALUES(1,1),(2,2),(3,3),(4,4) ON DUPLICATE KEY UPDATE numero=VALUES(numero);
INSERT INTO plato(id,nombre,precio) VALUES(1,'Pollo a la brasa',25.00),(2,'Jugo natural',8.00),(3,'Sopa criolla',15.00) ON DUPLICATE KEY UPDATE nombre=VALUES(nombre),precio=VALUES(precio);
