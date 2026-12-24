CREATE TABLE countries (
    country_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    country VARCHAR(255),
    create_date DATETIME(6),
    last_update DATETIME(6)
);

CREATE TABLE divisions (
    division_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    division VARCHAR(255),
    country_id BIGINT NOT NULL,
    create_date DATETIME(6),
    last_update DATETIME(6),
    FOREIGN KEY (country_id) REFERENCES countries(country_id)
);

CREATE TABLE customers (
    customer_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_first_name VARCHAR(255) NOT NULL,
    customer_last_name VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    postal_code VARCHAR(255) NOT NULL,
    phone VARCHAR(255) NOT NULL,
    division_id BIGINT,
    create_date DATETIME(6),
    last_update DATETIME(6),
    FOREIGN KEY (division_id) REFERENCES divisions(division_id)
);

CREATE TABLE vacations (
    vacation_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vacation_title VARCHAR(255),
    description TEXT,
    image_url VARCHAR(255),
    travel_fare_price DECIMAL(38,2),
    create_date DATETIME(6),
    last_update DATETIME(6)
);

CREATE TABLE excursions (
    excursion_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    excursion_title VARCHAR(255),
    excursion_price DECIMAL(38,2),
    image_url VARCHAR(255),
    vacation_id BIGINT,
    create_date DATETIME(6),
    last_update DATETIME(6),
    FOREIGN KEY (vacation_id) REFERENCES vacations(vacation_id)
);

CREATE TABLE carts (
    cart_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT,
    party_size INT,
    package_price DECIMAL(38,2),
    status ENUM('pending', 'ordered', 'canceled'),
    order_tracking_number VARCHAR(36),
    create_date DATETIME(6),
    last_update DATETIME(6),
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE cart_items (
    cart_item_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id BIGINT NOT NULL,
    vacation_id BIGINT,
    create_date DATETIME(6),
    last_update DATETIME(6),
    FOREIGN KEY (cart_id) REFERENCES carts(cart_id),
    FOREIGN KEY (vacation_id) REFERENCES vacations(vacation_id)
);

CREATE TABLE excursion_cartitem (
    cart_item_id BIGINT NOT NULL,
    excursion_id BIGINT NOT NULL,
    PRIMARY KEY (cart_item_id, excursion_id),
    FOREIGN KEY (cart_item_id) REFERENCES cart_items(cart_item_id),
    FOREIGN KEY (excursion_id) REFERENCES excursions(excursion_id)
);
