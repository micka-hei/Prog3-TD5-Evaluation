package com.ingredient.controller;

import com.ingredient.datasource.DataSource;
import com.ingredient.dto.DishDTO;
import com.ingredient.dto.DishIngredientDTO;
import com.ingredient.dto.IngredientDTO;
import com.ingredient.entity.*;
import com.ingredient.repository.DishRepository;
import com.ingredient.repository.IngredientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/dishes")
public class DishController {

    private final DishRepository dishRepository;
    private final IngredientRepository ingredientRepository;

    public DishController() {
        DataSource dataSource = new DataSource();
        this.ingredientRepository = new IngredientRepository(dataSource);
        this.dishRepository = new DishRepository(dataSource, ingredientRepository);
    }

    @GetMapping
    public ResponseEntity<List<DishDTO>> getAllDishes() {
        List<Dish> dishes = dishRepository.findAll(); // méthode à ajouter
        List<DishDTO> dtos = dishes.stream().map(this::convertToDTO).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}/ingredients")
    public ResponseEntity<?> updateDishIngredients(
            @PathVariable Integer id,
            @RequestBody(required = false) List<DishIngredientDTO> ingredientList) {

        if (ingredientList == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Request body is required and must contain the list of ingredients");
        }

        try {
            Dish dish = dishRepository.findById(id);

            List<DishIngredient> dishIngredients = new ArrayList<>();
            for (DishIngredientDTO dto : ingredientList) {
                try {
                    Ingredient ingredient = ingredientRepository.findById(dto.getIngredientId());
                    DishIngredient di = new DishIngredient();
                    di.setDish(dish);
                    di.setIngredient(ingredient);
                    di.setQuantity(dto.getQuantity());
                    di.setUnit(dto.getUnit());
                    dishIngredients.add(di);
                } catch (RuntimeException e) {
                    // Ignorer les ingrédients qui n'existent pas
                }
            }

            dish.setDishIngredients(dishIngredients);
            Dish savedDish = dishRepository.save(dish);
            return ResponseEntity.ok(convertToDTO(savedDish));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Dish.id=" + id + " is not found");
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/{id}/ingredients")
    public ResponseEntity<?> getDishIngredients(
            @PathVariable Integer id,
            @RequestParam(required = false) String ingredientName,
            @RequestParam(required = false) Integer ingredientPriceAround) {

        try {
            // Vérifier l'existence du plat
            dishRepository.findById(id);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Dish.id=" + id + " is not found");
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(e.getMessage());
        }

        List<Ingredient> ingredients = dishRepository.findIngredientsByDishIdWithFilters(
                id, ingredientName, ingredientPriceAround);


        List<IngredientDTO> dtos = ingredients.stream()
                .map(i -> new IngredientDTO(i.getId(), i.getName(), i.getCategory(), i.getPrice()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    private DishDTO convertToDTO(Dish dish) {
        List<DishIngredientDTO> ingredientDTOs = new ArrayList<>();
        if (dish.getDishIngredients() != null) {
            ingredientDTOs = dish.getDishIngredients().stream()
                    .map(di -> new DishIngredientDTO(di.getIngredient().getId(), di.getQuantity(), di.getUnit()))
                    .collect(Collectors.toList());
        }
        return new DishDTO(dish.getId(), ingredientDTOs, dish.getName(), dish.getPrice());
    }
}