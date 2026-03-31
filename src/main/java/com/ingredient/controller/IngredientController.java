package com.ingredient.controller;

import com.ingredient.datasource.DataSource;
import com.ingredient.dto.IngredientDTO;
import com.ingredient.dto.StockValueDTO;
import com.ingredient.entity.Ingredient;
import com.ingredient.entity.StockValue;
import com.ingredient.entity.Unit;
import com.ingredient.repository.IngredientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/ingredients")
public class IngredientController {

    private final IngredientRepository ingredientRepository;

    public IngredientController() {
        DataSource dataSource = new DataSource();
        this.ingredientRepository = new IngredientRepository(dataSource);
    }

    @GetMapping
    public ResponseEntity<List<IngredientDTO>> getAllIngredients() {
        List<Ingredient> ingredients = ingredientRepository.findAll(); // méthode à ajouter
        List<IngredientDTO> dtos = ingredients.stream()
                .map(i -> new IngredientDTO(i.getId(), i.getName(), i.getCategory(), i.getPrice()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getIngredientById(@PathVariable Integer id) {
        try {
            Ingredient ingredient = ingredientRepository.findById(id);
            IngredientDTO dto = new IngredientDTO(ingredient.getId(), ingredient.getName(),
                    ingredient.getCategory(), ingredient.getPrice());
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Ingredient.id=" + id + " is not found");
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/{id}/stock")
    public ResponseEntity<?> getIngredientStock(
            @PathVariable Integer id,
            @RequestParam String at,
            @RequestParam String unit) {


        if (at == null || at.isEmpty() || unit == null || unit.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Either mandatory query parameter `at` or `unit` is not provided.");
        }

        try {

            ingredientRepository.findById(id);


            Instant instant;
            try {
                instant = Instant.parse(at);
            } catch (DateTimeParseException e) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Invalid date format. Use ISO-8601 (e.g., 2024-01-01T00:00:00Z)");
            }


            Unit requestedUnit;
            try {
                requestedUnit = Unit.valueOf(unit.toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Invalid unit. Allowed: PCS, KG, L");
            }


            StockValue stockValue = ingredientRepository.getStockValueAt(instant, id);


            StockValueDTO dto;
            if (stockValue == null) {

                dto = new StockValueDTO(0.0, requestedUnit);
            } else {
                dto = new StockValueDTO(stockValue.getQuantity(), stockValue.getUnit());
            }
            return ResponseEntity.ok(dto);

        } catch (RuntimeException e) {

            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body("Ingredient.id=" + id + " is not found");
            }
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error: " + e.getMessage());
        }
    }
}