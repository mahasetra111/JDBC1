import java.util.ArrayList;
import java.util.List;

public class Dish {

    private int id;
    private String name;
    private DishTypeEnum dishType;
    private double price;                       // ← prix stocké en base (colonne price)
    private List<Ingredient> ingredients = new ArrayList<>();

    // Constructeurs
    public Dish() {
    }

    public Dish(String name, DishTypeEnum dishType, double price) {
        this.name = name;
        this.dishType = dishType;
        this.price = price;
    }

    public Dish(int id, String name, DishTypeEnum dishType, double price) {
        this.id = id;
        this.name = name;
        this.dishType = dishType;
        this.price = price;
    }

    // Méthode demandée dans l'énoncé
    public double getPrice() {
        // Version la plus courante dans ce genre d'exercice :
        // on retourne le prix stocké en base
        return price;

        // Alternative (si le sujet veut le prix calculé) :
        // return ingredients.stream().mapToDouble(Ingredient::getPrice).sum();
        // → décommentez cette ligne SI le TD insiste sur "prix = somme des ingrédients"
    }

    // Méthode calculée (optionnelle mais souvent utile)
    public double calculateIngredientsTotalPrice() {
        return ingredients.stream()
                .mapToDouble(Ingredient::getPrice)
                .sum();
    }

    // Getters & Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DishTypeEnum getDishType() {
        return dishType;
    }

    public void setDishType(DishTypeEnum dishType) {
        this.dishType = dishType;
    }

    public double getPriceStored() {   // pour être explicite quand on parle du prix en base
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public List<Ingredient> getIngredients() {
        return new ArrayList<>(ingredients);   // copie défensive
    }

    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients.clear();
        if (ingredients != null) {
            for (Ingredient ing : ingredients) {
                addIngredient(ing);
            }
        }
    }

    public void addIngredient(Ingredient ingredient) {
        if (ingredient != null) {
            this.ingredients.add(ingredient);
            // Option : relation bidirectionnelle
            // ingredient.setDish(this);
        }
    }

    public void removeIngredient(Ingredient ingredient) {
        this.ingredients.remove(ingredient);
        // ingredient.setDish(null); si bidirectionnel
    }

    @Override
    public String toString() {
        return "Dish{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", dishType=" + dishType +
                ", price=" + price +
                ", ingredientsCount=" + ingredients.size() +
                // ", ingredientsTotal=" + calculateIngredientsTotalPrice() +
                '}';
    }
}