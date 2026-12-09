-- =====================================================================
-- KioscoPay: datos iniciales de demostración
--
-- Uso (la base debe tener las tablas, pero vacías):
--   1. Desplegar el backend una vez: Hibernate crea las tablas (DDL_AUTO=update).
--   2. Ejecutar este archivo contra la base:
--      psql "URL_PUBLICA_DE_POSTGRES" -v ON_ERROR_STOP=1 -f docs/sql/datos_iniciales.sql
--      (o abrirlo en DBeaver / pgAdmin y ejecutarlo completo)
-- Si se ejecuta dos veces falla por llaves duplicadas: es intencional.
-- =====================================================================

--
-- PostgreSQL database dump
--

\restrict 0cZAnb6BqCqK7cVHBC3QR5ybZmyWUFDW415AyZk1uLgpZjnTIZDppFE4UQdVV9y

-- Dumped from database version 17.12 (Debian 17.12-1.pgdg13+1)
-- Dumped by pg_dump version 17.12 (Debian 17.12-1.pgdg13+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Data for Name: rol; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.rol (id_rol, nombre) VALUES (1, 'PADRE');
INSERT INTO public.rol (id_rol, nombre) VALUES (2, 'CAJERO');
INSERT INTO public.rol (id_rol, nombre) VALUES (3, 'ADMIN');


--
-- Data for Name: usuario; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.usuario (id_usuario, activo, apellidos, correo, dni, fecha_registro, nombres, password_hash, id_rol) VALUES (1, true, 'Valdivia Rojas', 'patricia.valdivia@kioscopay.pe', '41827365', '2026-03-02 08:00:00', 'Patricia Elena', '$2a$10$F7i/XVneF4taJNHqTEdu0u6PYnxhwSrcspDaeFanRnlb2OU/VShH2', 3);
INSERT INTO public.usuario (id_usuario, activo, apellidos, correo, dni, fecha_registro, nombres, password_hash, id_rol) VALUES (2, true, 'Huamán Quispe', 'rosa.huaman@kioscopay.pe', '43765120', '2026-03-02 08:00:00', 'Rosa María', '$2a$10$BL/DNIXbXRYgzFgPyJJ3tuz.XrvEh2mtzr1zAPrf/9qnqMpGUVaBC', 2);
INSERT INTO public.usuario (id_usuario, activo, apellidos, correo, dni, fecha_registro, nombres, password_hash, id_rol) VALUES (3, true, 'Mendoza Cárdenas', 'jorge.mendoza@kioscopay.pe', '72093418', '2026-03-02 08:00:00', 'Jorge Luis', '$2a$10$NcTQ4A1S8YEB7lXdbDOOaOo5w1QzDGIQvkYDGQmLVOAF22xxUFON.', 2);
INSERT INTO public.usuario (id_usuario, activo, apellidos, correo, dni, fecha_registro, nombres, password_hash, id_rol) VALUES (4, true, 'Pérez Salazar', 'jcperez.salazar@gmail.com', '45109283', '2026-11-21 21:14:00', 'Juan Carlos', '$2a$10$NBtZ/ZRNz1AWNGCIqLF0je02rqK7EIv8QbPVjI8m0lv4kcuva.l6m', 1);
INSERT INTO public.usuario (id_usuario, activo, apellidos, correo, dni, fecha_registro, nombres, password_hash, id_rol) VALUES (5, true, 'Fernández Torres', 'lucia.fernandez.t@hotmail.com', '46892031', '2026-11-22 19:42:00', 'Lucía', '$2a$10$q1rliVLnI2ffMjnFNwa2VOjm5kUdysNjgvCPauG43mIOIo0YBFnk.', 1);
INSERT INTO public.usuario (id_usuario, activo, apellidos, correo, dni, fecha_registro, nombres, password_hash, id_rol) VALUES (6, true, 'Chávez Ramos', 'mchavez.ramos@outlook.com', '40318876', '2026-11-23 22:05:00', 'Miguel Ángel', '$2a$10$0KoSF6OmMnv0hGmuPZffpepTYGo3bdpVmIO81W9E1MjcdPZznF5ym', 1);
INSERT INTO public.usuario (id_usuario, activo, apellidos, correo, dni, fecha_registro, nombres, password_hash, id_rol) VALUES (7, true, 'Vargas Palomino', 'carmen.vargas.p@gmail.com', '70214598', '2026-11-24 20:31:00', 'Carmen Rosa', '$2a$10$VDZm81HfG0uAr5fHJGk7Pu6/1boCPGSMaxr9BwYZlNGbNHLK3ahhe', 1);


--
-- Data for Name: alumno; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.alumno (id_alumno, activo, apellidos, codigo_alumno, grado, nombres, seccion, id_padre) VALUES (1, true, 'Pérez Gutiérrez', 'AL-2026-0001', '3.º Primaria', 'Sofía', 'A', 4);
INSERT INTO public.alumno (id_alumno, activo, apellidos, codigo_alumno, grado, nombres, seccion, id_padre) VALUES (2, true, 'Pérez Gutiérrez', 'AL-2026-0002', '6.º Primaria', 'Mateo', 'B', 4);
INSERT INTO public.alumno (id_alumno, activo, apellidos, codigo_alumno, grado, nombres, seccion, id_padre) VALUES (3, true, 'Ríos Fernández', 'AL-2026-0003', '1.º Secundaria', 'Valentina', 'A', 5);
INSERT INTO public.alumno (id_alumno, activo, apellidos, codigo_alumno, grado, nombres, seccion, id_padre) VALUES (4, true, 'Chávez Lozano', 'AL-2026-0004', '4.º Primaria', 'Diego', 'A', 6);
INSERT INTO public.alumno (id_alumno, activo, apellidos, codigo_alumno, grado, nombres, seccion, id_padre) VALUES (5, true, 'Chávez Lozano', 'AL-2026-0005', '2.º Secundaria', 'Camila', 'B', 6);
INSERT INTO public.alumno (id_alumno, activo, apellidos, codigo_alumno, grado, nombres, seccion, id_padre) VALUES (6, true, 'Medina Vargas', 'AL-2026-0006', '5.º Primaria', 'Sebastián', 'A', 7);


--
-- Data for Name: billetera; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.billetera (id_billetera, fecha_actualizacion, limite_diario, saldo, id_alumno) VALUES (1, '2026-12-03 10:15:00', 8.00, 26.00, 1);
INSERT INTO public.billetera (id_billetera, fecha_actualizacion, limite_diario, saldo, id_alumno) VALUES (2, '2026-12-03 10:19:00', 12.00, 25.50, 2);
INSERT INTO public.billetera (id_billetera, fecha_actualizacion, limite_diario, saldo, id_alumno) VALUES (3, '2026-12-03 12:42:00', 15.00, 32.00, 3);
INSERT INTO public.billetera (id_billetera, fecha_actualizacion, limite_diario, saldo, id_alumno) VALUES (4, '2026-12-03 10:10:00', 10.00, 12.50, 4);
INSERT INTO public.billetera (id_billetera, fecha_actualizacion, limite_diario, saldo, id_alumno) VALUES (5, '2026-12-03 10:28:00', 15.00, 15.00, 5);
INSERT INTO public.billetera (id_billetera, fecha_actualizacion, limite_diario, saldo, id_alumno) VALUES (6, '2026-12-03 10:12:00', 10.00, 4.00, 6);


--
-- Data for Name: categoria; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.categoria (id_categoria, activo, nombre) VALUES (1, true, 'Frutas');
INSERT INTO public.categoria (id_categoria, activo, nombre) VALUES (2, true, 'Bebidas');
INSERT INTO public.categoria (id_categoria, activo, nombre) VALUES (3, true, 'Sándwiches y salados');
INSERT INTO public.categoria (id_categoria, activo, nombre) VALUES (4, true, 'Snacks');
INSERT INTO public.categoria (id_categoria, activo, nombre) VALUES (5, true, 'Postres');


--
-- Data for Name: producto; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (14, true, false, 'Chocolate con maní', 2, 2.50, 24, 4);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (1, true, true, 'Plátano de seda', 0, 1.00, 29, 1);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (2, true, true, 'Manzana delicia', 0, 1.50, 23, 1);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (3, true, true, 'Ensalada de frutas con granola', 0, 4.00, 10, 1);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (4, true, true, 'Agua mineral sin gas 625 ml', 0, 1.50, 30, 2);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (5, true, false, 'Chicha morada 400 ml', 1, 2.00, 22, 2);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (6, true, false, 'Yogurt bebible de fresa 200 ml', 1, 2.50, 19, 2);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (7, true, true, 'Jugo de naranja natural', 0, 3.00, 11, 2);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (8, true, true, 'Sándwich de pollo', 0, 5.00, 14, 3);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (9, true, true, 'Triple de palta, huevo y tomate', 0, 4.50, 12, 3);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (10, true, false, 'Empanada de carne', 1, 4.00, 13, 3);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (11, true, true, 'Pan con queso fresco', 0, 2.50, 18, 3);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (12, true, false, 'Galletas de chocolate rellenas', 2, 1.50, 38, 4);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (13, true, false, 'Papitas fritas 40 g', 2, 2.00, 27, 4);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (15, true, false, 'Gelatina de fresa', 1, 1.50, 17, 5);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (16, true, false, 'Arroz con leche', 1, 2.50, 13, 5);
INSERT INTO public.producto (id_producto, activo, es_saludable, nombre, octogonos, precio, stock, id_categoria) VALUES (17, true, false, 'Alfajor de maicena', 2, 2.00, 19, 5);


--
-- Data for Name: venta; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (1, 'PAGADA', '2026-11-27 10:10:00', 4.50, 1, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (2, 'PAGADA', '2026-11-27 10:14:00', 5.00, 6, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (3, 'PAGADA', '2026-11-27 10:20:00', 6.00, 2, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (4, 'PAGADA', '2026-11-27 10:25:00', 7.00, 3, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (5, 'PAGADA', '2026-11-27 12:45:00', 2.00, 2, 3);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (6, 'PAGADA', '2026-11-30 10:05:00', 3.50, 1, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (7, 'PAGADA', '2026-11-30 10:11:00', 4.00, 4, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (8, 'PAGADA', '2026-11-30 10:18:00', 8.00, 2, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (9, 'PAGADA', '2026-11-30 10:20:00', 6.00, 3, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (10, 'PAGADA', '2026-11-30 10:26:00', 7.00, 5, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (11, 'PAGADA', '2026-11-30 12:50:00', 2.00, 3, 3);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (12, 'PAGADA', '2026-12-01 10:09:00', 5.00, 4, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (13, 'PAGADA', '2026-12-01 10:12:00', 6.50, 1, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (14, 'PAGADA', '2026-12-01 10:17:00', 6.00, 6, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (16, 'PAGADA', '2026-12-01 10:25:00', 3.00, 2, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (17, 'PAGADA', '2026-12-01 10:24:00', 7.50, 5, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (18, 'PAGADA', '2026-12-01 10:27:00', 7.50, 3, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (19, 'PAGADA', '2026-12-02 10:08:00', 3.00, 1, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (20, 'PAGADA', '2026-12-02 10:13:00', 5.50, 4, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (21, 'PAGADA', '2026-12-02 10:16:00', 7.00, 2, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (22, 'PAGADA', '2026-12-02 10:21:00', 6.00, 3, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (23, 'PAGADA', '2026-12-02 12:48:00', 4.00, 5, 3);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (24, 'PAGADA', '2026-12-03 10:10:00', 3.00, 4, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (25, 'PAGADA', '2026-12-03 10:12:00', 5.00, 6, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (26, 'PAGADA', '2026-12-03 10:15:00', 6.50, 1, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (27, 'PAGADA', '2026-12-03 10:19:00', 8.50, 2, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (28, 'PAGADA', '2026-12-03 10:24:00', 8.00, 3, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (29, 'PAGADA', '2026-12-03 10:28:00', 6.50, 5, 2);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (30, 'PAGADA', '2026-12-03 12:42:00', 1.50, 3, 3);
INSERT INTO public.venta (id_venta, estado, fecha, total, id_alumno, id_cajero) VALUES (15, 'ANULADA', '2026-12-01 10:22:00', 4.50, 2, 2);


--
-- Data for Name: detalle_venta; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (1, 1, 2.50, 2.50, 11, 1);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (2, 1, 2.00, 2.00, 5, 1);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (3, 1, 5.00, 5.00, 8, 2);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (4, 1, 4.00, 4.00, 10, 3);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (5, 1, 2.00, 2.00, 5, 3);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (6, 1, 4.00, 4.00, 3, 4);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (7, 1, 3.00, 3.00, 7, 4);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (8, 1, 2.00, 2.00, 13, 5);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (9, 1, 1.00, 1.00, 1, 6);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (10, 1, 2.50, 2.50, 6, 6);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (11, 1, 2.00, 2.00, 13, 7);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (12, 1, 2.00, 2.00, 5, 7);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (13, 1, 5.00, 5.00, 8, 8);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (14, 1, 3.00, 3.00, 7, 8);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (15, 1, 4.50, 4.50, 9, 9);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (16, 1, 1.50, 1.50, 4, 9);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (17, 1, 5.00, 5.00, 8, 10);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (18, 1, 2.00, 2.00, 5, 10);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (19, 1, 2.00, 2.00, 17, 11);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (20, 1, 2.50, 2.50, 11, 12);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (21, 1, 2.50, 2.50, 6, 12);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (22, 1, 5.00, 5.00, 8, 13);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (23, 1, 1.50, 1.50, 4, 13);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (24, 1, 4.00, 4.00, 10, 14);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (25, 1, 2.00, 2.00, 5, 14);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (26, 2, 1.50, 3.00, 12, 15);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (27, 1, 1.50, 1.50, 4, 15);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (28, 1, 1.50, 1.50, 12, 16);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (29, 1, 1.50, 1.50, 4, 16);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (30, 1, 4.50, 4.50, 9, 17);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (31, 1, 3.00, 3.00, 7, 17);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (32, 1, 5.00, 5.00, 8, 18);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (33, 1, 2.50, 2.50, 6, 18);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (34, 1, 1.50, 1.50, 15, 19);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (35, 1, 1.50, 1.50, 2, 19);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (36, 1, 4.00, 4.00, 10, 20);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (37, 1, 1.50, 1.50, 15, 20);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (38, 1, 4.50, 4.50, 9, 21);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (39, 1, 2.50, 2.50, 6, 21);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (40, 1, 4.00, 4.00, 3, 22);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (41, 1, 2.00, 2.00, 5, 22);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (42, 1, 2.50, 2.50, 16, 23);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (43, 1, 1.50, 1.50, 4, 23);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (44, 1, 1.50, 1.50, 12, 24);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (45, 1, 1.50, 1.50, 4, 24);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (46, 1, 2.00, 2.00, 13, 25);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (47, 1, 1.50, 1.50, 15, 25);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (48, 1, 1.50, 1.50, 4, 25);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (49, 1, 4.50, 4.50, 9, 26);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (50, 1, 2.00, 2.00, 5, 26);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (51, 1, 4.00, 4.00, 10, 27);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (52, 1, 2.50, 2.50, 16, 27);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (53, 1, 2.00, 2.00, 5, 27);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (54, 1, 5.00, 5.00, 8, 28);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (55, 1, 3.00, 3.00, 7, 28);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (56, 1, 4.00, 4.00, 10, 29);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (57, 1, 2.50, 2.50, 6, 29);
INSERT INTO public.detalle_venta (id_detalle, cantidad, precio_unitario, subtotal, id_producto, id_venta) VALUES (58, 1, 1.50, 1.50, 2, 30);


--
-- Data for Name: movimiento; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (1, '2026-11-27 07:45:00', 50.00, 50.00, 'RECARGA', 1, NULL);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (2, '2026-11-27 07:46:00', 60.00, 60.00, 'RECARGA', 2, NULL);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (3, '2026-11-27 07:30:00', 40.00, 40.00, 'RECARGA', 3, NULL);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (4, '2026-11-27 07:50:00', 20.00, 20.00, 'RECARGA', 6, NULL);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (5, '2026-11-27 10:10:00', 4.50, 45.50, 'CONSUMO', 1, 1);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (6, '2026-11-27 10:14:00', 5.00, 15.00, 'CONSUMO', 6, 2);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (7, '2026-11-27 10:20:00', 6.00, 54.00, 'CONSUMO', 2, 3);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (8, '2026-11-27 10:25:00', 7.00, 33.00, 'CONSUMO', 3, 4);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (9, '2026-11-27 12:45:00', 2.00, 52.00, 'CONSUMO', 2, 5);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (10, '2026-11-30 07:40:00', 30.00, 30.00, 'RECARGA', 4, NULL);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (11, '2026-11-30 07:41:00', 40.00, 40.00, 'RECARGA', 5, NULL);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (12, '2026-11-30 10:05:00', 3.50, 42.00, 'CONSUMO', 1, 6);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (13, '2026-11-30 10:11:00', 4.00, 26.00, 'CONSUMO', 4, 7);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (14, '2026-11-30 10:18:00', 8.00, 44.00, 'CONSUMO', 2, 8);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (15, '2026-11-30 10:20:00', 6.00, 27.00, 'CONSUMO', 3, 9);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (16, '2026-11-30 10:26:00', 7.00, 33.00, 'CONSUMO', 5, 10);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (17, '2026-11-30 12:50:00', 2.00, 25.00, 'CONSUMO', 3, 11);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (18, '2026-12-01 10:09:00', 5.00, 21.00, 'CONSUMO', 4, 12);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (19, '2026-12-01 10:12:00', 6.50, 35.50, 'CONSUMO', 1, 13);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (20, '2026-12-01 10:17:00', 6.00, 9.00, 'CONSUMO', 6, 14);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (21, '2026-12-01 10:22:00', 4.50, 39.50, 'CONSUMO', 2, 15);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (22, '2026-12-01 10:24:00', 4.50, 44.00, 'REEMBOLSO', 2, 15);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (23, '2026-12-01 10:25:00', 3.00, 41.00, 'CONSUMO', 2, 16);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (24, '2026-12-01 10:24:00', 7.50, 25.50, 'CONSUMO', 5, 17);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (25, '2026-12-01 10:27:00', 7.50, 17.50, 'CONSUMO', 3, 18);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (26, '2026-12-02 10:08:00', 3.00, 32.50, 'CONSUMO', 1, 19);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (27, '2026-12-02 10:13:00', 5.50, 15.50, 'CONSUMO', 4, 20);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (28, '2026-12-02 10:16:00', 7.00, 34.00, 'CONSUMO', 2, 21);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (29, '2026-12-02 10:21:00', 6.00, 11.50, 'CONSUMO', 3, 22);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (30, '2026-12-02 12:48:00', 4.00, 21.50, 'CONSUMO', 5, 23);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (31, '2026-12-02 19:10:00', 30.00, 41.50, 'RECARGA', 3, NULL);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (32, '2026-12-03 10:10:00', 3.00, 12.50, 'CONSUMO', 4, 24);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (33, '2026-12-03 10:12:00', 5.00, 4.00, 'CONSUMO', 6, 25);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (34, '2026-12-03 10:15:00', 6.50, 26.00, 'CONSUMO', 1, 26);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (35, '2026-12-03 10:19:00', 8.50, 25.50, 'CONSUMO', 2, 27);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (36, '2026-12-03 10:24:00', 8.00, 33.50, 'CONSUMO', 3, 28);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (37, '2026-12-03 10:28:00', 6.50, 15.00, 'CONSUMO', 5, 29);
INSERT INTO public.movimiento (id_movimiento, fecha, monto, saldo_resultante, tipo, id_billetera, id_venta) VALUES (38, '2026-12-03 12:42:00', 1.50, 32.00, 'CONSUMO', 3, 30);


--
-- Data for Name: restriccion; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.restriccion (id_restriccion, fecha_registro, id_alumno, id_categoria, id_producto) VALUES (1, '2026-11-25 21:30:00', 1, 4, NULL);
INSERT INTO public.restriccion (id_restriccion, fecha_registro, id_alumno, id_categoria, id_producto) VALUES (2, '2026-11-26 22:12:00', 4, NULL, 14);


--
-- Name: alumno_id_alumno_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.alumno_id_alumno_seq', 6, true);


--
-- Name: billetera_id_billetera_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.billetera_id_billetera_seq', 6, true);


--
-- Name: categoria_id_categoria_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.categoria_id_categoria_seq', 5, true);


--
-- Name: detalle_venta_id_detalle_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.detalle_venta_id_detalle_seq', 58, true);


--
-- Name: movimiento_id_movimiento_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.movimiento_id_movimiento_seq', 38, true);


--
-- Name: producto_id_producto_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.producto_id_producto_seq', 17, true);


--
-- Name: restriccion_id_restriccion_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.restriccion_id_restriccion_seq', 2, true);


--
-- Name: rol_id_rol_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.rol_id_rol_seq', 3, true);


--
-- Name: usuario_id_usuario_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.usuario_id_usuario_seq', 7, true);


--
-- Name: venta_id_venta_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.venta_id_venta_seq', 30, true);


--
-- PostgreSQL database dump complete
--

\unrestrict 0cZAnb6BqCqK7cVHBC3QR5ybZmyWUFDW415AyZk1uLgpZjnTIZDppFE4UQdVV9y

