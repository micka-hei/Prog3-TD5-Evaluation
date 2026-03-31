package com.ingredient;

import com.ingredient.datasource.DataSource;
import com.ingredient.entity.Ingredient;
import com.ingredient.entity.StockValue;
import com.ingredient.repository.DishRepository;
import com.ingredient.repository.IngredientRepository;
import com.ingredient.repository.OrderRepository;

import java.time.Instant;

public class Main {
    public static void main(String[] args) {
        // Initialisation des composants
        DataSource dataSource = new DataSource();
        IngredientRepository ingredientRepository = new IngredientRepository(dataSource);
        DishRepository dishRepository = new DishRepository(dataSource, ingredientRepository);
        OrderRepository orderRepository = new OrderRepository(dataSource, dishRepository);

        // Utilisation des repositories
        Ingredient ingredientOne = ingredientRepository.findById(1);
        System.out.println(ingredientOne.getStockValueAt(Instant.now()));
        System.out.println(ingredientRepository.getStockValueAt(Instant.now(), 1));
    }
}