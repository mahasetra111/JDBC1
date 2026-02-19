import java.util.List;


public class Main {
    public static void main(String[] args) {
        DataRetriever dr = new DataRetriever();

        // Test 1 : Lecture simple
        System.out.println("=== Test findDishById(1) ===");
        Dish salade = dr.findDishById(1);
        printDish(salade);

        // Test 2 : Pagination
        System.out.println("\n=== Test findIngredients page 1 size 3 ===");
        List<Ingredient> page1 = dr.findIngredients(1, 3);
        page1.forEach(System.out::println);

        // Test 3 : Critères (point h)
        System.out.println("\n=== Test findIngredientsByCriteria \"cho\", null, \"Gâteau\", 1, 10 ===");
        List<Ingredient> crit = dr.findIngredientsByCriteria("cho", null, "Gâteau", 1, 10);
        crit.forEach(System.out::println);

        // Test 4 : Création ingrédients OK
        System.out.println("\n=== Test createIngredients (nouveaux) ===");
        List<Ingredient> nouveaux = List.of(
                new Ingredient("Poivron", 700.0, CategoryEnum.VEGETABLE),
                new Ingredient("Basilic", 1200.0, CategoryEnum.VEGETABLE)
        );
        try {
            List<Ingredient> crees = dr.createIngredients(nouveaux);
            crees.forEach(System.out::println);
        } catch (Exception e) {
            System.out.println("Erreur inattendue : " + e.getMessage());
        }

        // Test 5 : Création avec doublon → doit échouer
        System.out.println("\n=== Test createIngredients avec doublon (doit échouer) ===");
        List<Ingredient> avecDoublon = List.of(
                new Ingredient("Tomate", 999.0, CategoryEnum.VEGETABLE),  // existe déjà
                new Ingredient("Ciboulette", 400.0, CategoryEnum.VEGETABLE)
        );
        try {
            dr.createIngredients(avecDoublon);
            System.out.println("ERREUR : devrait avoir levé une exception !");
        } catch (RuntimeException e) {
            System.out.println("OK - Exception attendue : " + e.getMessage());
        }

        // Test 6 : Créer un nouveau plat + ingrédients
        System.out.println("\n=== Test saveDish nouveau plat ===");
        Dish soupe = new Dish("Soupe du jour", DishTypeEnum.START, 3800.0);
        soupe.addIngredient(new Ingredient("Courgette", 600.0, CategoryEnum.VEGETABLE));
        soupe.addIngredient(new Ingredient("Pommes de terre", 800.0, CategoryEnum.VEGETABLE));

        dr.saveDish(soupe);
        System.out.println("Nouveau plat créé avec ID = " + soupe.getId());

        // Vérification immédiate
        Dish verif = dr.findDishById(soupe.getId());
        printDish(verif);

        // Test 7 : Modifier plat existant (remplacer ingrédients)
        System.out.println("\n=== Test saveDish mise à jour (remplacer ingrédients) ===");
        Dish saladeUpdate = dr.findDishById(1);
        if (saladeUpdate != null) {
            saladeUpdate.setIngredients(List.of(
                    new Ingredient("Fromage", 2500.0, CategoryEnum.DAIRY)
            ));
            dr.saveDish(saladeUpdate);

            // Vérif
            Dish apres = dr.findDishById(1);
            printDish(apres);
        }
    }

    private static void printDish(Dish d) {
        if (d == null) {
            System.out.println("Plat non trouvé");
            return;
        }
        System.out.println(d);
        System.out.println("Prix : " + d.getPrice());
        System.out.println("Ingrédients (" + d.getIngredients().size() + ") :");
        d.getIngredients().forEach(ing -> System.out.println("  - " + ing));
    }
}