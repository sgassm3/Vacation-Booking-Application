INSERT INTO countries (country_id, country) VALUES (1, 'United States');
INSERT INTO divisions (division_id, division, country_id) VALUES
    (17, 'Arizona', 1), (11, 'Florida', 1), (23, 'Wyoming', 1),
    (13, 'Colorado', 1);

INSERT INTO customers (customer_first_name, customer_last_name, address, postal_code,
                       phone, division_id, create_date, last_update) VALUES
    ('Alex', 'Reed', '10 Example Way, Phoenix', '85001', '602-555-0101', 17, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Sam', 'Chen', '20 Example Way, Orlando', '32801', '407-555-0102', 11, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Jo', 'Ellis', '30 Example Way, Casper', '82601', '307-555-0103', 23, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Mia', 'Lane', '40 Example Way, Mesa', '85201', '480-555-0104', 17, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Leo', 'Patel', '50 Example Way, Denver', '80202', '303-555-0105', 13, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO vacations (vacation_id, vacation_title, description, travel_fare_price) VALUES
    (1, 'Sedona', 'Explore the red rock trails of northern Arizona.', 495.00),
    (2, 'Key West', 'Sail past the coral reefs of the Florida Keys.', 695.00),
    (3, 'Lake Tahoe', 'Paddle the clear coves of the Sierra Nevada.', 595.00),
    (4, 'Portland', 'Follow the lighthouse trail along the Maine coast.', 445.00),
    (5, 'Santa Fe', 'Discover adobe courtyards and local galleries in New Mexico.', 395.00),
    (6, 'Maui', 'Watch the sunrise over the volcanic peaks of Hawaii.', 895.00);
INSERT INTO excursions (vacation_id, excursion_title, excursion_price) VALUES
    (1, 'Guided canyon hike', 55.00), (2, 'Sunset sail', 85.00),
    (3, 'Emerald Bay kayak tour', 65.00), (4, 'Casco Bay harbor cruise', 45.00),
    (5, 'Canyon Road art walk', 35.00), (6, 'Haleakala sunrise tour', 95.00);
