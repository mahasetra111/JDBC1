-- schema.sql

-- Suppression si existe (utile en dev)
DROP TYPE IF EXISTS dish_type_enum CASCADE;
DROP TYPE IF EXISTS ingredient_category_enum CASCADE;
DROP TABLE IF EXISTS Ingredient CASCADE;
DROP TABLE IF EXISTS Dish CASCADE;

-- Types ENUM
CREATE TYPE dish_type_enum AS ENUM ('START', 'MAIN', 'DESSERT');
CREATE TYPE ingredient_category_enum AS ENUM ('VEGETABLE', 'ANIMAL', 'MARINE', 'DAIRY', 'OTHER');

-- Table Dish
CREATE TABLE Dish (
    id          SERIAL          PRIMARY KEY,
    name        VARCHAR(120)    NOT NULL,
    dish_type   dish_type_enum  NOT NULL,
    price       NUMERIC(10,2)   NOT NULL DEFAULT 0.00
);



-- Table Ingredient
CREATE TABLE Ingredient (
    id          SERIAL                      PRIMARY KEY,
    name        VARCHAR(100)                NOT NULL,
    price       NUMERIC(10,2)               NOT NULL,
    category    ingredient_category_enum    NOT NULL,
    dish_id     INTEGER                     REFERENCES Dish(id) ON DELETE SET NULL
);

-- Index utiles (accélère les recherches)
CREATE INDEX idx_ingredient_dish_id ON Ingredient(dish_id);
CREATE INDEX idx_dish_type      ON Dish(dish_type);