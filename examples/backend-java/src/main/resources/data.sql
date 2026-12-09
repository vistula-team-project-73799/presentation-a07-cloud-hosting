-- Sample data for the local H2 database (runs on every start).
-- ids are generated automatically: categories get 1, 2, 3.
INSERT INTO categories (name) VALUES ('University');
INSERT INTO categories (name) VALUES ('Work');
INSERT INTO categories (name) VALUES ('Personal');

INSERT INTO tasks (title, description, completed, category_id) VALUES ('Fuzzy Logic homework', 'Exercises 1-5', FALSE, 1);
INSERT INTO tasks (title, description, completed, category_id) VALUES ('Write README', 'Document the REST API', FALSE, 1);
INSERT INTO tasks (title, description, completed, category_id) VALUES ('Fix login bug', NULL, TRUE, 2);
INSERT INTO tasks (title, description, completed, category_id) VALUES ('Buy milk', NULL, FALSE, 3);
