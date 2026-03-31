package com.ingredient.repository;

import com.ingredient.datasource.DataSource;
import com.ingredient.entity.*;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {

    private final DataSource dataSource;
    private final DishRepository dishRepository;

    public OrderRepository(DataSource dataSource, DishRepository dishRepository) {
        this.dataSource = dataSource;
        this.dishRepository = dishRepository;
    }

    public Order findByReference(String reference) {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "SELECT id, reference, creation_datetime FROM \"order\" WHERE reference LIKE ?");
            preparedStatement.setString(1, reference);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                Order order = new Order();
                Integer idOrder = resultSet.getInt("id");
                order.setId(idOrder);
                order.setReference(resultSet.getString("reference"));
                order.setCreationDatetime(resultSet.getTimestamp("creation_datetime").toInstant());
                order.setDishOrderList(findDishOrdersByIdOrder(idOrder));
                return order;
            }
            throw new RuntimeException("Order not found with reference " + reference);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Order save(Order order) {
        String upsertOrderSql = """
            INSERT INTO "order" (id, reference, creation_datetime)
            VALUES (?, ?, ?)
            ON CONFLICT (id) DO NOTHING
            RETURNING id
        """;

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            Integer orderId;

            try (PreparedStatement ps = conn.prepareStatement(upsertOrderSql)) {
                int nextSerialValue = getNextSerialValue(conn, "\"order\"", "id");
                if (order.getId() != null) {
                    ps.setInt(1, order.getId());
                } else {
                    ps.setInt(1, nextSerialValue);
                }
                ps.setString(2, order.getReference());
                ps.setTimestamp(3, Timestamp.from(order.getCreationDatetime()));

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        orderId = rs.getInt(1);
                    } else {
                        orderId = order.getId() != null ? order.getId() : nextSerialValue;
                    }
                }
            }

            List<DishOrder> dishOrderList = order.getDishOrderList();
            detachOrders(conn, orderId);
            attachOrders(conn, orderId, dishOrderList);

            conn.commit();
            return findByReference(order.getReference());
        } catch (SQLException e) {
            if (e.getMessage().contains("duplicate key value violates unique constraint \"order_reference_unique\"")) {
                throw new RuntimeException("Order already exists with reference " + order.getReference());
            } else {
                throw new RuntimeException(e);
            }
        }
    }

    private List<DishOrder> findDishOrdersByIdOrder(Integer idOrder) {
        try (Connection connection = dataSource.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "SELECT id, id_dish, quantity FROM dish_order WHERE dish_order.id_order = ?");
            preparedStatement.setInt(1, idOrder);
            ResultSet resultSet = preparedStatement.executeQuery();

            List<DishOrder> dishOrders = new ArrayList<>();
            while (resultSet.next()) {
                Dish dish = dishRepository.findById(resultSet.getInt("id_dish"));
                DishOrder dishOrder = new DishOrder();
                dishOrder.setId(resultSet.getInt("id"));
                dishOrder.setQuantity(resultSet.getInt("quantity"));
                dishOrder.setDish(dish);
                dishOrders.add(dishOrder);
            }
            return dishOrders;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void detachOrders(Connection conn, Integer idOrder) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM dish_order WHERE id_order = ?")) {
            ps.setInt(1, idOrder);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void attachOrders(Connection conn, Integer orderId, List<DishOrder> dishOrders) throws SQLException {
        if (dishOrders == null || dishOrders.isEmpty()) {
            return;
        }

        String attachSql = """
            INSERT INTO dish_order (id, id_order, id_dish, quantity)
            VALUES (?, ?, ?, ?)
        """;

        try (PreparedStatement ps = conn.prepareStatement(attachSql)) {
            int nextSerialValue = getNextSerialValue(conn, "dish_order", "id");
            for (DishOrder dishOrder : dishOrders) {
                ps.setInt(1, nextSerialValue);
                ps.setInt(2, orderId);
                ps.setInt(3, dishOrder.getDish().getId());
                ps.setDouble(4, dishOrder.getQuantity());
                ps.addBatch();
                nextSerialValue++;
            }
            ps.executeBatch();
        }
    }

    private int getNextSerialValue(Connection conn, String tableName, String columnName) throws SQLException {
        String sequenceName = getSerialSequenceName(conn, tableName, columnName);
        if (sequenceName == null) {
            throw new IllegalArgumentException("No sequence found for " + tableName + "." + columnName);
        }
        updateSequenceNextValue(conn, tableName, columnName, sequenceName);

        String nextValSql = "SELECT nextval(?)";
        try (PreparedStatement ps = conn.prepareStatement(nextValSql)) {
            ps.setString(1, sequenceName);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private String getSerialSequenceName(Connection conn, String tableName, String columnName) throws SQLException {
        String sql = "SELECT pg_get_serial_sequence(?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableName);
            ps.setString(2, columnName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(1);
                }
            }
        }
        return null;
    }

    private void updateSequenceNextValue(Connection conn, String tableName, String columnName, String sequenceName) throws SQLException {
        String setValSql = String.format(
                "SELECT setval('%s', (SELECT COALESCE(MAX(%s), 0) FROM %s))",
                sequenceName, columnName, tableName
        );
        try (PreparedStatement ps = conn.prepareStatement(setValSql)) {
            ps.executeQuery();
        }
    }
}