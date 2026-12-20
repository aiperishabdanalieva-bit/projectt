package com.example.projectt.repository;

import com.example.projectt.model.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcCustomerRepository implements CustomerRepository {

    private final JdbcTemplate jdbc;
    private final RowMapper<Customer> rowMapper = (rs, n) -> {
        Timestamp created = rs.getTimestamp("created_at");
        Customer c = new Customer(rs.getLong("id"), rs.getString("name"), rs.getString("phone"),
                created == null ? null : created.toLocalDateTime());
        String password = rs.getString("password");
        if (password != null) {
            c.setPassword(password);
        }
        return c;
    };

    public JdbcCustomerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Customer> findAll() {
        return jdbc.query("SELECT * FROM customers ORDER BY id", rowMapper);
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return jdbc.query("SELECT * FROM customers WHERE id = ?", rowMapper, id).stream().findFirst();
    }

    @Override
    public Optional<Customer> findByPhone(String phone) {
        return jdbc.query("SELECT * FROM customers WHERE phone = ?", rowMapper, phone.trim()).stream().findFirst();
    }

    @Override
    public Customer insert(Customer customer) {
        LocalDateTime now = LocalDateTime.now();
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO customers (name, phone, password, created_at) VALUES (?,?,?,?)", new String[]{"id"});
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getPassword());
            ps.setTimestamp(4, Timestamp.valueOf(now));
            return ps;
        }, keys);
        customer.setId(keys.getKey().longValue());
        customer.setCreatedAt(now);
        return customer;
    }

    @Override
    public Map<Long, Integer> countOrdersPerCustomer() {
        Map<Long, Integer> result = new HashMap<>();
        jdbc.query("SELECT customer_id, COUNT(*) AS cnt FROM orders GROUP BY customer_id",
                rs -> { result.put(rs.getLong("customer_id"), rs.getInt("cnt")); });
        return result;
    }
}
