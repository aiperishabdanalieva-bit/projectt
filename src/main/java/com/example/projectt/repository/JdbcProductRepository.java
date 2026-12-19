package com.example.projectt.repository;

import com.example.projectt.dto.CategoryStats;
import com.example.projectt.model.Laptop;
import com.example.projectt.model.Product;
import com.example.projectt.model.ProductCategory;
import com.example.projectt.model.ProductStatus;
import com.example.projectt.model.Smartphone;
import com.example.projectt.model.Television;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcProductRepository implements ProductRepository {

    private static final String SELECT_ALL =
            "SELECT p.*, s.storage_gb, s.color, l.ram_gb, l.has_gpu, t.diagonal_inch, t.panel_type "
            + "FROM products p "
            + "LEFT JOIN smartphones s ON s.product_id = p.id "
            + "LEFT JOIN laptops l ON l.product_id = p.id "
            + "LEFT JOIN televisions t ON t.product_id = p.id ";

    private final JdbcTemplate jdbc;
    private final RowMapper<Product> rowMapper = this::mapRow;

    public JdbcProductRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Product> findAll() {
        return jdbc.query(SELECT_ALL + "ORDER BY p.id", rowMapper);
    }

    @Override
    public Optional<Product> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        List<Product> found = jdbc.query(SELECT_ALL + "WHERE p.id = ?", rowMapper, id.trim().toUpperCase());
        return found.stream().findFirst();
    }

    @Override
    public boolean existsById(String id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public void insert(Product p) {
        jdbc.update("INSERT INTO products (id, category, name, brand, price, release_date, status, quantity, "
                        + "discount_percent, description, image_url) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                p.getId(), p.getCategory().name(), p.getName(), p.getBrand(), p.getPrice(),
                Date.valueOf(p.getReleaseDate()), p.getStatus().name(), p.getQuantity(),
                p.getDiscountPercent(), p.getDescription(), p.getImageUrl());

        if (p instanceof Smartphone s) {
            jdbc.update("INSERT INTO smartphones (product_id, storage_gb, color) VALUES (?,?,?)",
                    p.getId(), s.getStorageGb(), s.getColor());
        } else if (p instanceof Laptop l) {
            jdbc.update("INSERT INTO laptops (product_id, ram_gb, has_gpu) VALUES (?,?,?)",
                    p.getId(), l.getRamGb(), l.hasGpu());
        } else if (p instanceof Television t) {
            jdbc.update("INSERT INTO televisions (product_id, diagonal_inch, panel_type) VALUES (?,?,?)",
                    p.getId(), t.getDiagonalInch(), t.getPanelType());
        }
    }

    @Override
    public void update(Product p) {
        jdbc.update("UPDATE products SET name=?, brand=?, price=?, release_date=?, status=?, quantity=?, "
                        + "discount_percent=?, description=?, image_url=? WHERE id=?",
                p.getName(), p.getBrand(), p.getPrice(), Date.valueOf(p.getReleaseDate()), p.getStatus().name(),
                p.getQuantity(), p.getDiscountPercent(), p.getDescription(), p.getImageUrl(), p.getId());

        if (p instanceof Smartphone s) {
            jdbc.update("UPDATE smartphones SET storage_gb=?, color=? WHERE product_id=?",
                    s.getStorageGb(), s.getColor(), p.getId());
        } else if (p instanceof Laptop l) {
            jdbc.update("UPDATE laptops SET ram_gb=?, has_gpu=? WHERE product_id=?",
                    l.getRamGb(), l.hasGpu(), p.getId());
        } else if (p instanceof Television t) {
            jdbc.update("UPDATE televisions SET diagonal_inch=?, panel_type=? WHERE product_id=?",
                    t.getDiagonalInch(), t.getPanelType(), p.getId());
        }
    }

    @Override
    public boolean deleteById(String id) {
        // rows in smartphones / laptops / televisions are removed by ON DELETE CASCADE
        return jdbc.update("DELETE FROM products WHERE id = ?", id) > 0;
    }

    @Override
    public boolean isUsedInOrders(String id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM order_items WHERE product_id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    @Override
    public CategoryStats getPriceStats(ProductCategory category) {
        return jdbc.queryForObject(
                "SELECT COUNT(*), MIN(price), MAX(price), AVG(price) FROM products WHERE category = ?",
                (rs, n) -> new CategoryStats(category, rs.getInt(1), rs.getDouble(2), rs.getDouble(3),
                        Math.round(rs.getDouble(4) * 100.0) / 100.0),
                category.name());
    }

    private Product mapRow(ResultSet rs, int rowNum) throws SQLException {
        String id = rs.getString("id");
        String name = rs.getString("name");
        double price = rs.getDouble("price");
        LocalDate date = rs.getDate("release_date").toLocalDate();
        ProductStatus status = ProductStatus.valueOf(rs.getString("status"));
        String brand = rs.getString("brand");
        int quantity = rs.getInt("quantity");
        ProductCategory category = ProductCategory.valueOf(rs.getString("category"));

        Product p = switch (category) {
            case SMARTPHONE -> new Smartphone(id, name, price, date, status, brand, quantity,
                    rs.getInt("storage_gb"), rs.getString("color"));
            case LAPTOP -> new Laptop(id, name, price, date, status, brand, quantity,
                    rs.getInt("ram_gb"), rs.getBoolean("has_gpu"));
            case TELEVISION -> new Television(id, name, price, date, status, brand, quantity,
                    rs.getInt("diagonal_inch"), rs.getString("panel_type"));
        };
        p.applyDiscount(rs.getDouble("discount_percent"));
        p.setDescription(rs.getString("description"));
        p.setImageUrl(rs.getString("image_url"));
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            p.setCreatedAt(created.toLocalDateTime());
        }
        return p;
    }
}
