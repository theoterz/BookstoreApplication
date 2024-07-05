INSERT INTO genres(genre_id, name) VALUES(1, 'Fantasy');
INSERT INTO genres(genre_id, name) VALUES(2, 'Crime');
INSERT INTO genres(genre_id, name) VALUES(3, 'Sci-Fi');
INSERT INTO genres(genre_id, name) VALUES(4, 'Literature');

INSERT INTO books(book_id, title, author, price, available, genre_id, isbn, publication_year) VALUES(1, 'The Green Mile', 'Stephen King', 13, true, 1, '9780452278905', '1996-01-01');
INSERT INTO books(book_id, title, author, price, available, genre_id, isbn, publication_year) VALUES(2, 'The Lord of the Rings', 'J. R. R. Tolkien', 20, true, 1, '9780007105007', '1954-07-29');
INSERT INTO books(book_id, title, author, price, available, genre_id, isbn, publication_year) VALUES(3, 'Lord of the Flies', 'William Golding', 9.99, true, 4, '9781573226127', '1954-09-29');

INSERT INTO users (user_Id, username, password, email, role) VALUES (1, 'user1', '$2a$10$3B9N/jBEwmQG2kxTmMj20OHvf0Z0m1npECMhdBlbYBYOkhSXdkm3a', 'user1@gmail.com', 0);
INSERT INTO users (user_Id, username, password, email, role) VALUES (2, 'user2', '$2a$10$HZTKvZLu445XRQLZCQCzxO/Ck2CXrdPtmEZRdyuLXmw5qAjmYTuyu', 'user2@gmail.com', 0);

INSERT INTO carts (cart_Id, user_id, created_at) VALUES (1, 1, '2024-05-28');
INSERT INTO carts (cart_Id, user_id, created_at) VALUES (2, 2, '2024-05-30');

INSERT INTO cart_items(cart_item_id, cart_id, book_id, quantity, total_price) VALUES(1, 1, 1, 3, 39.0);
INSERT INTO cart_items(cart_item_id, cart_id, book_id, quantity, total_price) VALUES(2, 1, 2, 2, 40.0);
INSERT INTO cart_items(cart_item_id, cart_id, book_id, quantity, total_price) VALUES(3, 2, 1, 1, 13.0);

INSERT INTO orders(order_id, user_id, order_date, status, total_price, billing_address, shipping_address) VALUES(1, 2, '2024-06-25', 1, 33.0, 'Test Street 1', 'Test Street 1');
INSERT INTO orders(order_id, user_id, order_date, status, total_price, billing_address, shipping_address) VALUES(2, 2, '2024-06-26', 0, 20.0, 'Test Street 2', 'Test Street 2');

INSERT INTO order_items(order_item_id, order_id, book_id, quantity, total_price) VALUES(1, 1, 1, 1, 13.0);
INSERT INTO order_items(order_item_id, order_id, book_id, quantity, total_price) VALUES(2, 1, 2, 1, 20.0);
INSERT INTO order_items(order_item_id, order_id, book_id, quantity, total_price) VALUES(3, 2, 2, 1, 20.0);