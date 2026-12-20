package com.example.projectt.service;

import com.example.projectt.exception.BusinessRuleException;
import com.example.projectt.exception.InsufficientStockException;
import com.example.projectt.exception.OrderNotFoundException;
import com.example.projectt.model.CardPayment;
import com.example.projectt.model.Customer;
import com.example.projectt.model.DeliveryOption;
import com.example.projectt.model.DeliveryRegion;
import com.example.projectt.model.Order;
import com.example.projectt.model.OrderItem;
import com.example.projectt.model.OrderStatus;
import com.example.projectt.model.Product;
import com.example.projectt.model.ProductStatus;
import com.example.projectt.repository.OrderRepository;
import com.example.projectt.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Order workflow: the customer pays by card -> the order waits in a queue -> the manager approves or rejects it.
 * Rejecting or cancelling returns the goods to stock (and the payment is refunded).
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final CustomerService customerService;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
                        ProductService productService, CustomerService customerService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.productService = productService;
        this.customerService = customerService;
    }

    @Transactional
    public Order createOrder(Long customerId, Map<String, Integer> wantedById, DeliveryOption deliveryOption,
                             DeliveryRegion region, String deliveryAddress,
                             String cardNumber, String cardHolder, String expiryDate) {
        Customer customer = customerService.getById(customerId);
        if (wantedById == null || wantedById.isEmpty()) {
            throw new BusinessRuleException("Your cart is empty");
        }
        if (deliveryOption == null) {
            deliveryOption = DeliveryOption.PICKUP;
        }
        boolean homeDelivery = deliveryOption == DeliveryOption.HOME_DELIVERY;
        if (homeDelivery && region == null) {
            throw new IllegalArgumentException("Choose the region for home delivery");
        }
        if (homeDelivery && (deliveryAddress == null || deliveryAddress.isBlank())) {
            throw new IllegalArgumentException("Delivery address is required for home delivery");
        }

        // 1. check every product and its stock
        Map<Product, Integer> wanted = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : wantedById.entrySet()) {
            Product p = productService.getById(e.getKey());
            int count = e.getValue() == null ? 0 : e.getValue();
            if (count <= 0) {
                throw new IllegalArgumentException("Quantity of " + p.getName() + " must be positive");
            }
            if (p.getStatus() != ProductStatus.IN_STOCK) {
                throw new InsufficientStockException(p.getName() + " is not in stock (" + p.getStatus() + ")");
            }
            if (p.getQuantity() < count) {
                throw new InsufficientStockException(p.getName(), count, p.getQuantity());
            }
            wanted.merge(p, count, Integer::sum);
        }

        // 2. prices and shipping
        List<OrderItem> items = new ArrayList<>();
        double shippingFee = 0.0;
        for (Map.Entry<Product, Integer> e : wanted.entrySet()) {
            Product p = e.getKey();
            items.add(new OrderItem(p, e.getValue(), p.getDiscountedPrice())); // shipping is added once, below
            if (homeDelivery) {
                shippingFee += p.calculateShippingCost() * e.getValue();
            }
        }
        if (homeDelivery) {
            shippingFee = shippingFee * region.getCoefficient(); // far regions cost more
        }
        double productsTotal = items.stream().mapToDouble(OrderItem::getLineTotal).sum();
        double grandTotal = Math.round((productsTotal + shippingFee) * 100.0) / 100.0;

        // 3. card payment (validated before any stock is changed)
        CardPayment payment = new CardPayment(cardNumber, cardHolder, expiryDate, grandTotal);
        if (payment.isExpired(YearMonth.now())) {
            throw new BusinessRuleException("The card has expired");
        }

        // 4. take the goods from stock
        for (Map.Entry<Product, Integer> e : wanted.entrySet()) {
            Product p = e.getKey();
            p.setQuantity(p.getQuantity() - e.getValue());
            if (p.getQuantity() == 0) {
                p.setStatus(ProductStatus.OUT_OF_STOCK);
            }
            productRepository.update(p);
        }

        String address = homeDelivery ? region.getLabel() + ", " + deliveryAddress.trim() : "";
        Order order = Order.place(customer, items, deliveryOption, address,
                Math.round(shippingFee * 100.0) / 100.0, payment);
        return orderRepository.insert(order);
    }

    public Order getById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    /** An order of this customer only: other customers' orders look like they do not exist. */
    public Order getCustomerOrder(Long customerId, Long orderId) {
        Order order = getById(orderId);
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new OrderNotFoundException(orderId);
        }
        return order;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return status == null ? getAllOrders() : orderRepository.findByStatus(status);
    }

    public List<Order> getOrdersOf(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    /** Orders waiting for the manager, oldest first. */
    public List<Order> getApprovalQueue() {
        return orderRepository.findByStatus(OrderStatus.PAID_WAITING_APPROVAL);
    }

    public Order peekNextOrder() {
        List<Order> queue = getApprovalQueue();
        return queue.isEmpty() ? null : queue.get(0);
    }

    @Transactional
    public Order processNextOrder(boolean accept) {
        Order next = peekNextOrder();
        if (next == null) {
            throw new BusinessRuleException("No orders are waiting for approval");
        }
        return accept ? approveOrder(next.getId()) : rejectOrder(next.getId());
    }

    @Transactional
    public Order approveOrder(Long orderId) {
        Order order = getById(orderId);
        order.approve();
        orderRepository.updateStatus(order.getId(), order.getStatus());
        return order;
    }

    @Transactional
    public Order rejectOrder(Long orderId) {
        Order order = getById(orderId);
        order.reject();
        returnItemsToStock(order);
        orderRepository.updateStatus(order.getId(), order.getStatus());
        return order;
    }

    @Transactional
    public Order cancelOrder(Long customerId, Long orderId) {
        Order order = getCustomerOrder(customerId, orderId);
        order.cancel();
        returnItemsToStock(order);
        orderRepository.updateStatus(order.getId(), order.getStatus());
        return order;
    }

    private void returnItemsToStock(Order order) {
        for (OrderItem item : order.getItems()) {
            productRepository.findById(item.getProduct().getId()).ifPresent(p -> {
                p.setQuantity(p.getQuantity() + item.getQuantity());
                if (p.getStatus() == ProductStatus.OUT_OF_STOCK) {
                    p.setStatus(ProductStatus.IN_STOCK);
                }
                productRepository.update(p);
            });
        }
    }

    public double getRevenue() {
        double sum = orderRepository.findByStatus(OrderStatus.COMPLETED).stream()
                .mapToDouble(Order::getGrandTotal).sum();
        return Math.round(sum * 100.0) / 100.0;
    }

    public Map<OrderStatus, Long> countByStatus() {
        Map<OrderStatus, Long> counts = new EnumMap<>(OrderStatus.class);
        for (OrderStatus s : OrderStatus.values()) {
            counts.put(s, 0L);
        }
        for (Order o : getAllOrders()) {
            counts.merge(o.getStatus(), 1L, Long::sum);
        }
        return counts;
    }
}
