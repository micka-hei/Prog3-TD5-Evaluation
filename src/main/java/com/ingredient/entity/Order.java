package com.ingredient.entity;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

public class Order {
    private Integer id;
    private String reference;
    private Instant creationDatetime;
    private List<DishOrder> dishOrderList;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public Instant getCreationDatetime() {
        return creationDatetime;
    }

    public void setCreationDatetime(Instant creationDatetime) {
        this.creationDatetime = creationDatetime;
    }

    public List<DishOrder> getDishOrderList() {
        return dishOrderList;
    }

    public void setDishOrderList(List<DishOrder> dishOrderList) {
        this.dishOrderList = dishOrderList;
    }

    public Double getTotalAmountWithoutVat() {
        if (dishOrderList == null) return null;
        double amount = 0.0;
        for (DishOrder dishOrder : dishOrderList) {
            amount = amount + dishOrder.getQuantity() * dishOrder.getDish().getPrice();
        }
        return amount;
    }

    public Double getTotalAmountWithVat() {
        return getTotalAmountWithoutVat() == null ? null : getTotalAmountWithoutVat() * 1.2;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Order order)) return false;
        return Objects.equals(id, order.id) &&
                Objects.equals(reference, order.reference) &&
                Objects.equals(creationDatetime, order.creationDatetime) &&
                Objects.equals(dishOrderList, order.dishOrderList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, reference, creationDatetime, dishOrderList);
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", totalAmountWithoutVat=" + getTotalAmountWithoutVat() +
                ", totalAmountWithVat=" + getTotalAmountWithVat() +
                ", reference='" + reference + '\'' +
                ", creationDatetime=" + creationDatetime +
                ", dishOrderList=" + dishOrderList +
                '}';
    }
}