package com.ingredient.dto;

import java.util.List;

public class DishDTO {
    private Integer id;
    private String name;
    private Double sellingPrice;
    private List<DishIngredientDTO> ingredients;

    public DishDTO(Integer id, List<DishIngredientDTO> ingredients, String name, Double sellingPrice) {
        this.id = id;
        this.ingredients = ingredients;
        this.name = name;
        this.sellingPrice = sellingPrice;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public List<DishIngredientDTO> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<DishIngredientDTO> ingredients) {
        this.ingredients = ingredients;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(Double sellingPrice) {
        this.sellingPrice = sellingPrice;
    }
}