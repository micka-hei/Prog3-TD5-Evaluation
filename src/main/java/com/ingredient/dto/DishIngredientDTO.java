package com.ingredient.dto;

import com.ingredient.entity.Unit;

public class DishIngredientDTO {
    private Integer ingredientId;
    private Double quantity;
    private Unit unit;

    // Constructeurs, getters et setters
    public DishIngredientDTO() {}
    public DishIngredientDTO(Integer ingredientId, Double quantity, Unit unit) {
        this.ingredientId = ingredientId;
        this.quantity = quantity;
        this.unit = unit;
    }

    public Integer getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(Integer ingredientId) {
        this.ingredientId = ingredientId;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public Unit getUnit() {
        return unit;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }
}