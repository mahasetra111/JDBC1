import java.sql.*;
import java.util.*;

public class DataRetriever {
    private final DBConnection db = new DBConnection();  // ← instance unique

    private Connection getConnection() throws SQLException {
        return db.getConnection();   // appel via l'instance
    }




    // a) Récupère un plat + ses ingrédients
    public Dish findDishById(Integer id) {
        if (id == null) return null;

        String sql = """
            SELECT d.id, d.name, d.dish_type, d.price,
                   i.id AS ing_id, i.name AS ing_name, i.price AS ing_price,
                   i.category AS ing_category
            FROM Dish d
            LEFT JOIN Ingredient i ON d.id = i.dish_id
            WHERE d.id = ?
            ORDER BY i.id
            """;

        Dish dish = null;
        List<Ingredient> ingredients = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (dish == null) {
                        dish = new Dish(
                                rs.getInt("id"),
                                rs.getString("name"),
                                DishTypeEnum.valueOf(rs.getString("dish_type")),
                                rs.getDouble("price")
                        );
                    }

                    int ingId = rs.getInt("ing_id");
                    if (!rs.wasNull()) {
                        Ingredient ing = new Ingredient(
                                rs.getString("ing_name"),
                                rs.getDouble("ing_price"),
                                CategoryEnum.valueOf(rs.getString("ing_category"))
                        );
                        ing.setId(ingId);
                        ing.setDishId(id);
                        ingredients.add(ing);
                    }
                }
            }

            if (dish != null) {
                dish.setIngredients(ingredients);
            }

            return dish;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération du plat id = " + id, e);
        }
    }

    // Liste paginée de tous les ingrédients
    public List<Ingredient> findIngredients(int page, int size) {
        if (page < 1 || size < 1) {
            throw new IllegalArgumentException("page et size doivent être >= 1");
        }

        String sql = """
            SELECT id, name, price, category, dish_id
            FROM Ingredient
            ORDER BY id
            LIMIT ? OFFSET ?
            """;

        List<Ingredient> ingredients = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, size);
            ps.setInt(2, (page - 1) * size);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ingredient ing = new Ingredient(
                            rs.getString("name"),
                            rs.getDouble("price"),
                            CategoryEnum.valueOf(rs.getString("category"))
                    );
                    ing.setId(rs.getInt("id"));
                    ing.setDishId(rs.getObject("dish_id", Integer.class));
                    ingredients.add(ing);
                }
            }

            return ingredients;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur récupération ingrédients paginés", e);
        }
    }

    // Création multiple d'ingrédients – tout ou rien + contrôle unicité nom
    public List<Ingredient> createIngredients(List<Ingredient> newIngredients) {
        if (newIngredients == null || newIngredients.isEmpty()) {
            return Collections.emptyList();
        }

        List<Ingredient> created = new ArrayList<>();

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement check = conn.prepareStatement("SELECT id FROM Ingredient WHERE name = ?");
                 PreparedStatement insert = conn.prepareStatement(
                         "INSERT INTO Ingredient (name, price, category) VALUES (?, ?, ?::ingredient_category_enum) RETURNING id")) {

                for (Ingredient ing : newIngredients) {
                    String name = ing.getName();
                    if (name == null || name.trim().isEmpty()) {
                        throw new RuntimeException("Le nom de l'ingrédient est obligatoire");
                    }

                    // Vérification doublon
                    check.setString(1, name);
                    try (ResultSet rsCheck = check.executeQuery()) {
                        if (rsCheck.next()) {
                            throw new RuntimeException("Un ingrédient nommé '" + name + "' existe déjà");
                        }
                    }

                    // Insertion
                    insert.setString(1, name);
                    insert.setDouble(2, ing.getPrice());
                    insert.setString(3, ing.getCategory().name());

                    try (ResultSet rs = insert.executeQuery()) {
                        if (rs.next()) {
                            ing.setId(rs.getInt("id"));
                            created.add(ing);
                        }
                    }
                }

                conn.commit();
                return created;

            } catch (Exception e) {
                conn.rollback();
                throw e instanceof RuntimeException ? (RuntimeException) e : new RuntimeException("Échec création ingrédients", e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur connexion base de données", e);
        }
    }

    // Sauvegarde / mise à jour d'un plat + ses ingrédients
    public Dish saveDish(Dish dishToSave) {
        if (dishToSave == null) {
            throw new IllegalArgumentException("Le plat ne peut pas être null");
        }

        boolean isNew = (dishToSave.getId() == 0);

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);

            try {
                // 1. Sauvegarde du plat
                if (isNew) {
                    String insertDish = "INSERT INTO Dish (name, dish_type, price) VALUES (?, ?::dish_type_enum, ?) RETURNING id";
                    try (PreparedStatement ps = conn.prepareStatement(insertDish)) {
                        ps.setString(1, dishToSave.getName());
                        ps.setString(2, dishToSave.getDishType().name());
                        ps.setDouble(3, dishToSave.getPrice());
                        try (ResultSet rs = ps.executeQuery()) {
                            rs.next();
                            dishToSave.setId(rs.getInt(1));
                        }
                    }
                } else {
                    String updateDish = "UPDATE Dish SET name = ?, dish_type = ?::dish_type_enum, price = ? WHERE id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(updateDish)) {
                        ps.setString(1, dishToSave.getName());
                        ps.setString(2, dishToSave.getDishType().name());
                        ps.setDouble(3, dishToSave.getPrice());
                        ps.setInt(4, dishToSave.getId());
                        ps.executeUpdate();
                    }
                }

                // 2. Supprimer les anciens ingrédients du plat
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM Ingredient WHERE dish_id = ?")) {
                    ps.setInt(1, dishToSave.getId());
                    ps.executeUpdate();
                }

                // 3. Réinsérer les ingrédients actuels
                String insertIng = """
                        INSERT INTO Ingredient (name, price, category, dish_id)
                        VALUES (?, ?, ?::ingredient_category_enum, ?)
                        RETURNING id
                        """;

                try (PreparedStatement ps = conn.prepareStatement(insertIng)) {
                    for (Ingredient ing : dishToSave.getIngredients()) {
                        ps.setString(1, ing.getName());
                        ps.setDouble(2, ing.getPrice());
                        ps.setString(3, ing.getCategory().name());
                        ps.setInt(4, dishToSave.getId());

                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                ing.setId(rs.getInt("id"));
                                ing.setDishId(dishToSave.getId());
                            }
                        }
                    }
                }

                conn.commit();
                return dishToSave;

            } catch (Exception e) {
                conn.rollback();
                throw new RuntimeException("Échec sauvegarde du plat", e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur transactionnelle", e);
        }
    }

    // Recherche de plats par nom d'ingrédient (contient)
    public List<Dish> findDishesByIngredientName(String ingredientName) {
        if (ingredientName == null || ingredientName.trim().isEmpty()) {
            return Collections.emptyList();
        }

        String sql = """
            SELECT DISTINCT d.id, d.name, d.dish_type, d.price
            FROM Dish d
            JOIN Ingredient i ON d.id = i.dish_id
            WHERE i.name ILIKE ?
            ORDER BY d.name
            """;

        List<Dish> dishes = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + ingredientName.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Dish dish = new Dish(
                            rs.getInt("id"),
                            rs.getString("name"),
                            DishTypeEnum.valueOf(rs.getString("dish_type")),
                            rs.getDouble("price")
                    );
                    dishes.add(dish);
                }
            }

            return dishes;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur recherche plats par ingrédient", e);
        }
    }

    // Recherche ingrédients avec critères (tous optionnels)
    public List<Ingredient> findIngredientsByCriteria(
            String ingredientName,
            CategoryEnum category,
            String dishName,
            int page,
            int size) {

        if (page < 1 || size < 1) {
            throw new IllegalArgumentException("page et size doivent être >= 1");
        }

        StringBuilder sql = new StringBuilder("""
            SELECT i.id, i.name, i.price, i.category, i.dish_id
            FROM Ingredient i
            LEFT JOIN Dish d ON i.dish_id = d.id
            WHERE 1=1
            """);

        List<Object> params = new ArrayList<>();

        if (ingredientName != null && !ingredientName.trim().isEmpty()) {
            sql.append(" AND i.name ILIKE ? ");
            params.add("%" + ingredientName.trim() + "%");
        }

        if (category != null) {
            sql.append(" AND i.category = ?::ingredient_category_enum ");
            params.add(category.name());
        }

        if (dishName != null && !dishName.trim().isEmpty()) {
            sql.append(" AND d.name ILIKE ? ");
            params.add("%" + dishName.trim() + "%");
        }

        sql.append(" ORDER BY i.name LIMIT ? OFFSET ?");
        params.add(size);
        params.add((page - 1) * size);

        List<Ingredient> ingredients = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Ingredient ing = new Ingredient(
                            rs.getString("name"),
                            rs.getDouble("price"),
                            CategoryEnum.valueOf(rs.getString("category"))
                    );
                    ing.setId(rs.getInt("id"));
                    ing.setDishId(rs.getObject("dish_id", Integer.class));
                    ingredients.add(ing);
                }
            }

            return ingredients;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur recherche par critères", e);
        }
    }
}