package com.example.projectt.repository;

import com.example.projectt.exception.CustomerNotFoundException;
import com.example.projectt.exception.ProductNotFoundException;
import com.example.projectt.model.Customer;
import com.example.projectt.model.DeliveryOption;
import com.example.projectt.model.Order;
import com.example.projectt.model.OrderItem;
import com.example.projectt.model.OrderStatus;
import com.example.projectt.model.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcOrderRepository implements OrderRepository {

    private final JdbcTemplate jdbc;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public JdbcOrderRepository(JdbcTemplate jdbc, ProductRepository productRepository,
                               CustomerRepository customerRepository) {
        this.jdbc = jdbc;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public Order insert(Order order) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (customer_id, status, delivery_option, delivery_address, shipping_fee, "
                            + "card_masked, card_holder, paid_amount, created_at) VALUES (?,?,?,?,?,?,?,?,?)",
                    new String[]{"id"});
            ps.setLong(1, order.getCustomer().getId());
            ps.setString(2, order.getStatus().name());
            ps.setString(3, order.getDeliveryOption().name());
            ps.setString(4, order.getDeliveryAddress());
            ps.setDouble(5, order.getShippingFee());
            ps.setString(6, order.getCardMasked());
            ps.setString(7, order.getCardHolder());
            ps.setDouble(8, order.getGrandTotal());
            ps.setTimestamp(9, Timestamp.valueOf(order.getCreatedAt()));
            return ps;
        }, keys);
        order.setId(keys.getKey().longValue());

        for (OrderItem item : order.getItems()) {
            jdbc.update("INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?,?,?,?)",
                    order.getId(), item.getProduct().getId(), item.getQuantity(), item.getUnitPrice());
        }
        return order;
    }

    @Override
    public Optional<Order> findById(Long id) {
        return query("SELECT * FROM orders WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public List<Order> findAll() {
        return query("SELECT * FROM orders ORDER BY id DESC");
    }

    @Override
    public List<Order> findByCustomerId(Long customerId) {
        return query("SELECT * FROM orders WHERE customer_id = ? ORDER BY id DESC", customerId);
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        return query("SELECT * FROM orders WHERE status = ? ORDER BY id", status.name());
    }

    @Override
    public void updateStatus(Long id, OrderStatus status) {
        jdbc.update("UPDATE orders SET status = ? WHERE id = ?", status.name(), id);
    }

    /** Loads order rows, then their customer and items (products are cached for the duration of one call). */
    private List<Order> query(String sql, Object... args) {
        List<OrderRow> rows = jdbc.query(sql, (rs, n) -> OrderRow.from(rs), args);
        Map<Long, Customer> customers = new HashMap<>();
        Map<String, Product> products = new HashMap<>();
        List<Order> result = new ArrayList<>();
        for (OrderRow row : rows) {
            Customer customer = customers.computeIfAbsent(row.customerId, cid ->
                    customerRepository.findById(cid).orElseThrow(() -> new CustomerNotFoundException("" + cid)));
            List<OrderItem> items = jdbc.query(
                    "SELECT product_id, quantity, unit_price FROM order_items WHERE order_id = ? ORDER BY product_id",
                    (rs, n) -> {
                        String productId = rs.getString("product_id");
                        Product product = products.computeIfAbsent(productId, pid ->
                                productRepository.findById(pid).orElseThrow(() -> new ProductNotFoundException(pid)));
                        return new OrderItem(product, rs.getInt("quantity"), rs.getDouble("unit_price"));
                    }, row.id);
            result.add(new Order(row.id, customer, items, row.deliveryOption, row.deliveryAddress,
                    row.shippingFee, row.cardMasked, row.cardHolder, row.status, row.createdAt.toLocalDateTime()));
        }
        return result;
    }

    private record OrderRow(Long id, Long customerId, OrderStatus status, DeliveryOption deliveryOption,
                            String deliveryAddress, double shippingFee, String cardMasked, String cardHolder,
                            Timestamp createdAt) {
        static OrderRow from(ResultSet rs) throws SQLException {
            return new OrderRow(rs.getLong("id"), rs.getLong("customer_id"),
                    OrderStatus.valueOf(rs.getString("status")),
                    DeliveryOption.valueOf(rs.getString("delivery_option")),
                    rs.getString("delivery_address"), rs.getDouble("shipping_fee"),
                    rs.getString("card_masked"), rs.getString("card_holder"), rs.getTimestamp("created_at"));
        }
    }
}
