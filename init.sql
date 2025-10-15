-- 1. Create table
CREATE TABLE public.manufacturer
(
    id   bigint NOT NULL,
    name character varying(255)
);

CREATE TABLE public.category_id
(
    id   bigint                NOT NULL,
    name character varying(50) NOT NULL
);

CREATE TABLE public.appliance
(
    id              bigint  NOT NULL,
    characteristic  character varying(255),
    description     character varying(255),
    model           character varying(255),
    name            character varying(255),
    power           integer,
    price           numeric(38, 2),
    manufacturer_id bigint,
    stock_quantity  integer NOT NULL,
    category_id     bigint  NOT NULL
);

CREATE TABLE public.client
(
    id       bigint                 NOT NULL,
    email    character varying(255),
    name     character varying(255) NOT NULL,
    password character varying(255) NOT NULL,
    card     character varying(255)
);


CREATE TABLE public.employee
(
    id         bigint                 NOT NULL,
    email      character varying(255),
    name       character varying(255) NOT NULL,
    password   character varying(255) NOT NULL,
    department character varying(255)
);


CREATE TABLE public.orders
(
    id          bigint                 NOT NULL,
    status      character varying(255) NOT NULL,
    client_id   bigint,
    employee_id bigint,
    order_date  timestamp(6) without time zone
);

CREATE TABLE public.cart_items
(
    id           bigint  NOT NULL,
    quantity     integer NOT NULL,
    appliance_id bigint  NOT NULL,
    client_id    bigint  NOT NULL
);

CREATE TABLE public.order_rows
(
    id           bigint         NOT NULL,
    quantity     bigint         NOT NULL,
    unit_price   numeric(38, 2) NOT NULL,
    appliance_id bigint,
    order_id     bigint
);

--2.Insert data

-- Manufacturers
INSERT INTO public.manufacturer (id, name)
VALUES (1, 'Samsung'),
       (2, 'LG'),
       (3, 'Bosch'),
       (4, 'Siemens'),
       (5, 'Whirlpool'),
       (6, 'Electrolux'),
       (7, 'Philips'),
       (8, 'Braun'),
       (9, 'Tefal');

-- Categories
INSERT INTO public.category_id (id, name)
VALUES (1, 'Dishwasher'),
       (2, 'TV'),
       (3, 'Refrigerator'),
       (4, 'Washing Machine'),
       (5, 'Microwave Oven'),
       (6, 'Coffee Machine'),
       (7, 'Blender'),
       (8, 'Food processor'),
       (9, 'Electric Kettle'),
       (10, 'Smart Home Device');

-- Appliances
INSERT INTO public.appliance (id, characteristic, description, model, name, power, price, manufacturer_id,
                              stock_quantity, category_id)
VALUES (1, '12 place settings, A++ energy rating, multiple wash programs',
        'Compact dishwasher perfect for medium-sized households', 'SN25J8900UF', 'Bosch Serie 4 Built-in ', 2400,
        749.99, 3, 30, 1),
       (2, '14 place settings, A+++ energy rating, stainless steel',
        'Full-size dishwasher with advanced cleaning technology', 'SMS88TI36E', 'Siemens iQ500 ', 2100, 899.99, 4, 15,
        1),
       (3, '55-inch 4K OLED, HDR10, webOS smart platform',
        'Premium OLED TV with stunning picture quality and smart features', 'OLED55C3PUA', 'LG C3 OLED Smart TV', 150,
        1899.99, 2, 6, 2),
       (4, '43-inch Full HD, Smart TV, multiple connectivity options',
        'Compact smart TV ideal for bedrooms and smaller spaces', 'PUS7506', 'Philips 750 Series Smart TV', 85, 449.99,
        7, 20, 2),
       (5, '50-inch 4K QLED, Tizen OS, Quantum Processor', 'Mid-size QLED TV with brilliant colors and smart features',
        'QN50Q60CAFXZA', 'Samsung Q60C QLED TV', 120, 799.99, 1, 14, 2),
       (6, '617L capacity, French door, InstaView technology',
        'Large capacity French door refrigerator with smart features', 'GMX844MCKV', 'LG French Door ', 180, 2299.99, 2,
        5, 3),
       (7, '228L capacity, frost-free, energy efficient', 'Compact refrigerator perfect for small families',
        'ERB3AF12WX', 'Electrolux CombiCool', 120, 649.99, 6, 18, 3),
       (8, '6kg load, top loading, multiple wash programs', 'Space-saving top-load washer ideal for smaller homes',
        'WTB86202W', 'Whirlpool Top Load', 1800, 449.99, 5, 16, 4),
       (9, '505L capacity, side-by-side design, water dispenser',
        'American-style refrigerator with ice and water dispenser', 'KA92NVI35', 'Siemens iQ300 Side-by-Side', 200,
        1599.99, 4, 7, 3),
       (10, 'Automatic espresso maker, 15 bar pressure, milk frother',
        'Professional-grade espresso machine with built-in grinder', 'EP3246/70', 'Philips 3200 Series ', 1500, 899.99,
        7, 8, 6),
       (11, 'Bean-to-cup, 19 bar pressure, one-touch operation',
        'Fully automatic coffee machine with premium brewing system', 'KF 9170 SI', 'Braun PurAroma 7', 1300, 649.99, 8,
        12, 6),
       (12, 'Drip coffee maker, 1.25L capacity, programmable timer',
        'Traditional drip coffee maker with programmable features', 'CM4708', 'Tefal Coffee Maker', 1000, 129.99, 9, 35,
        6),
       (13, 'Fully automatic, LatteGo system, 5 coffee varieties', 'Premium coffee machine with easy-clean milk system',
        'EP5447/90', 'Philips LatteGo Series', 1850, 1199.99, 7, 6, 6),
       (14, '1400W motor, 2L jug, variable speed control',
        'High-performance blender for smoothies and food preparation', 'HR3573/90', 'Philips Avance Blender', 1400,
        199.99, 7, 28, 7),
       (15, '1000W motor, 1.75L jug, ice crush function', 'Versatile blender with powerful motor and multiple programs',
        'JB7192', 'Braun PowerBlend 7 ', 1000, 149.99, 8, 32, 7),
       (16, '800W motor, 1.5L jug, compact design', 'Compact blender perfect for daily smoothie making', 'BL420840',
        'Tefal BlendForce Blender', 800, 89.99, 9, 40, 7),
       (17, '600W motor, 1.2L jug, personal blender cups', 'Personal blender with to-go cups for on-the-move lifestyle',
        'TB216B66', 'Electrolux Sport Blender', 600, 69.99, 6, 45, 7);

-- Clients
INSERT INTO public.client (id, email, name, password, card)
VALUES (1, 'user@gmail.com', 'postgres', '1111', '4000056655665556'),
       (2, 'client1@gmail.com', 'client1', '$2a$10$ii4LbZq1d2rVRiwCcbMeqO7s/VvwIvgSrvlO3Z42KeK31FW/D8a22', NULL),
       (3, 'client2@gmail.com', 'client2', '$2a$10$DXhBCck0qGmpb0NjGc9klOng3QEMc2L5ntFEgH0FuF3.SjcrROf6G', NULL),
       (4, 'client3@gmail.com', 'client3', '$2a$10$kR1veTbIYGsjmzWqgoIAB.0u5lbedmlYrCp/j5OL7Qh4ffLVsLI1e', NULL),
       (5, 'client4@gmail.com', 'client4', '$2a$10$UUDWUHw4UeOwJiMXecSRoOAisM.8xz9PRZCnjPY7a05zsE7X7c/WS', NULL),
       (6, 'client5@gmail.com', 'client5', '$2a$10$oLvjTyNCnlwXOga1AHH7luaSiGse2qYoB9cNt/s2098f1W.TMRY4C', NULL),
       (7, 'client6@gmail.com', 'Client6', '$2a$10$EKxnVVCxrWxX8Xk6k5H9su4MZTNMGVJ/I.TyzgTXLpPSWAjd6tt4q', NULL);

-- Employees
INSERT INTO public.employee (id, email, name, password, department)
VALUES (1, 'anpi31415@gmail.com', 'lina', '$2a$10$DXhBCck0qGmpb0NjGc9klOng3QEMc2L5ntFEgH0FuF3.SjcrROf6G', NULL);

--3.Set sequence values
SELECT pg_catalog.setval('public.appliance_id_seq', 39, true);
SELECT pg_catalog.setval('public.category_id_id_seq', 10, true);
SELECT pg_catalog.setval('public.client_id_seq', 7, true);
SELECT pg_catalog.setval('public.employee_id_seq', 1, false);
SELECT pg_catalog.setval('public.manufacturer_id_seq', 9, true);
SELECT pg_catalog.setval('public.orders_id_seq', 30, true);
SELECT pg_catalog.setval('public.order_rows_id_seq', 30, true);