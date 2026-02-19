-- data.sql
CREATE USER dish_manager WITH PASSWORD 'dish2025';
CREATE DATABASE mini_dish_db OWNER dish_manager;
-- Dishes
INSERT INTO Dish (name, dish_type, price) VALUES
('Salade fraîche',      'START',    2500.00),
('Poulet grillé',       'MAIN',     8500.00),
('Riz aux légumes',     'MAIN',     4500.00),
('Gâteau au chocolat',  'DESSERT',  3500.00),
('Salade de fruits',    'DESSERT',  2800.00);

-- Ingrédients (certains rattachés, d'autres non)
INSERT INTO Ingredient (name, price, category, dish_id) VALUES
('Laitue',      800.00,  'VEGETABLE', 1),
('Tomate',      600.00,  'VEGETABLE', 1),
('Poulet',      4500.00, 'ANIMAL',    2),
('Chocolat',    3000.00, 'OTHER',     4),
('Beurre',      2500.00, 'DAIRY',     4);



