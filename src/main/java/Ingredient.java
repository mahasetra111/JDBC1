public class Ingredient {
    private int id;
    private String name;
    private double price;
    private CategoryEnum category;
    private Integer dishId;           // peut être null
    private Dish dish;                // référence objet (optionnel mais utile)

    // Constructeurs
    public Ingredient() {}

    public Ingredient(String name, double price, CategoryEnum category) {
        this.name = name;
        this.price = price;
        this.category = category;
    }

    // Getters + Setters ...
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public CategoryEnum getCategory() { return category; }
    public void setCategory(CategoryEnum category) { this.category = category; }
    public Integer getDishId() { return dishId; }
    public void setDishId(Integer dishId) { this.dishId = dishId; }
    public Dish getDish() { return dish; }
    public void setDish(Dish dish) { this.dish = dish; this.dishId = (dish != null) ? dish.getId() : null; }

    @Override
    public String toString() {
        return String.format("Ingredient{id=%d, name='%s', price=%.2f, category=%s}",
                id, name, price, category);
    }
}