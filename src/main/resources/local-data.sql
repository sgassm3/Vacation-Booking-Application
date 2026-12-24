INSERT INTO countries (country_id, country) VALUES (1, 'United States');
INSERT INTO divisions (division_id, division, country_id) VALUES
    (17, 'Arizona', 1), (11, 'Florida', 1), (23, 'Wyoming', 1),
    (15, 'Arizona', 1), (13, 'Colorado', 1);

INSERT INTO vacations (vacation_id, vacation_title, description, travel_fare_price) VALUES
    (1, 'Sedona', 'Explore the red rock trails of northern Arizona.', 495.00),
    (2, 'Key West', 'Spend a weekend in the Florida Keys.', 695.00);
INSERT INTO excursions (vacation_id, excursion_title, excursion_price) VALUES
    (1, 'Guided canyon hike', 55.00), (2, 'Sunset sail', 85.00);
