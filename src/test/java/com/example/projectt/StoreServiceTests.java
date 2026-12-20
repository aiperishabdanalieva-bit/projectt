package com.example.projectt;

import com.example.projectt.exception.BusinessRuleException;
import com.example.projectt.exception.DuplicateCustomerException;
import com.example.projectt.exception.InsufficientStockException;
import com.example.projectt.exception.InvalidCredentialsException;
import com.example.projectt.exception.InvalidOrderStateException;
import com.example.projectt.model.Customer;
import com.example.projectt.model.DeliveryOption;
import com.example.projectt.model.DeliveryRegion;
import com.example.projectt.model.Order;
import com.example.projectt.model.OrderStatus;
import com.example.projectt.model.ProductStatus;
import com.example.projectt.service.CustomerService;
import com.example.projectt.service.OrderService;
import com.example.projectt.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Business rules of the service layer, run against the seeded H2 database. Each test is rolled back. */
@SpringBootTest
@Transactional
class StoreServiceTests {

    private static final String CARD = "4111 1111 1111 1111";

    @Autowired ProductService productService;
    @Autowired OrderService orderService;
    @Autowired CustomerService customerService;

    private Customer newCustomer() {
        return customerService.register("Test Customer", "+996 500 000001", "secret123");
    }

    @Test
    void placingAnOrderTakesGoodsFromStockAndAddsShipping() {
        Customer c = newCustomer();
        int before = productService.getById("SKU-1003").getQuantity();

        Order order = orderService.createOrder(c.getId(), Map.of("SKU-1003", 2), DeliveryOption.HOME_DELIVERY,
                DeliveryRegion.BISHKEK, "Chui ave 1", CARD, "Test", "12/30");

        assertEquals(OrderStatus.PAID_WAITING_APPROVAL, order.getStatus());
        assertEquals(before - 2, productService.getById("SKU-1003").getQuantity());
        assertEquals(10.0, order.getShippingFee());           // 2 smartphones x $5
        assertEquals("**** **** **** 1111", order.getCardMasked());
    }

    @Test
    void rejectingAnOrderReturnsGoodsToStock() {
        Customer c = newCustomer();
        int qty = productService.getById("SKU-2002").getQuantity();
        Order order = orderService.createOrder(c.getId(), Map.of("SKU-2002", qty), DeliveryOption.PICKUP,
                null, null, CARD, "Test", "12/30");
        assertEquals(ProductStatus.OUT_OF_STOCK, productService.getById("SKU-2002").getStatus());

        orderService.rejectOrder(order.getId());

        assertEquals(qty, productService.getById("SKU-2002").getQuantity());
        assertEquals(ProductStatus.IN_STOCK, productService.getById("SKU-2002").getStatus());
        assertThrows(InvalidOrderStateException.class, () -> orderService.approveOrder(order.getId()));
    }

    @Test
    void cannotBuyMoreThanInStockOrProductsNotOnSale() {
        Customer c = newCustomer();
        assertThrows(InsufficientStockException.class, () -> orderService.createOrder(c.getId(),
                Map.of("SKU-2002", 999), DeliveryOption.PICKUP, null, null, CARD, "Test", "12/30"));
        assertThrows(InsufficientStockException.class, () -> orderService.createOrder(c.getId(),
                Map.of("SKU-1004", 1), DeliveryOption.PICKUP, null, null, CARD, "Test", "12/30")); // ACCEPTANCE
    }

    @Test
    void invalidCardOrMissingAddressIsRejected() {
        Customer c = newCustomer();
        assertThrows(IllegalArgumentException.class, () -> orderService.createOrder(c.getId(),
                Map.of("SKU-1001", 1), DeliveryOption.PICKUP, null, null, "1234", "Test", "12/30"));
        assertThrows(BusinessRuleException.class, () -> orderService.createOrder(c.getId(),
                Map.of("SKU-1001", 1), DeliveryOption.PICKUP, null, null, CARD, "Test", "01/20")); // expired
        assertThrows(IllegalArgumentException.class, () -> orderService.createOrder(c.getId(),
                Map.of("SKU-1001", 1), DeliveryOption.HOME_DELIVERY, DeliveryRegion.OSH, " ", CARD, "Test", "12/30"));
    }

    @Test
    void discountIsLimitedPerCategory() {
        assertThrows(IllegalArgumentException.class, () -> productService.applyDiscount("SKU-1002", 11)); // phone max 10%
        assertEquals(15.0, productService.applyDiscount("SKU-2001", 15).getDiscountPercent());           // laptop max 15%
    }

    @Test
    void orderedProductCannotBeDeleted() {
        Customer c = newCustomer();
        orderService.createOrder(c.getId(), Map.of("SKU-1001", 1), DeliveryOption.PICKUP, null, null, CARD, "Test", "12/30");
        assertThrows(BusinessRuleException.class, () -> productService.removeProduct("SKU-1001"));
    }

    @Test
    void phoneNumberIsUniqueAndLoginNeedsTheRightPassword() {
        Customer c = newCustomer();
        assertThrows(DuplicateCustomerException.class, () -> newCustomer());
        assertEquals(c.getId(), customerService.login("+996 500 000001", "secret123").getId());
        assertEquals(c.getId(), customerService.login(c.getCode(), "secret123").getId());
        // wrong password and unknown phone give the same error
        assertThrows(InvalidCredentialsException.class, () -> customerService.login("+996 500 000001", "wrong-pass"));
        assertThrows(InvalidCredentialsException.class, () -> customerService.login("+996 999 999999", "secret123"));
    }

    @Test
    void passwordMustBeAtLeastSixCharacters() {
        assertThrows(IllegalArgumentException.class,
                () -> customerService.register("Short", "+996 500 000002", "12345"));
    }

    @Test
    void demoCustomerCanLogInWithDemoPassword() {
        assertEquals("Aigerim Demo", customerService.login("+996 555 111222", "demo123").getName());
    }

    @Test
    void deliveryToFarRegionCostsMore() {
        Customer c = newCustomer();
        // ThinkPad: base shipping $10 per laptop (Laptop.calculateShippingCost), Osh region x1.8
        Order osh = orderService.createOrder(c.getId(), Map.of("SKU-2001", 1), DeliveryOption.HOME_DELIVERY,
                DeliveryRegion.OSH, "Lenin st 5", CARD, "Test", "12/30");
        assertEquals(18.0, osh.getShippingFee());
        assertEquals("Osh region, Lenin st 5", osh.getDeliveryAddress());
        assertThrows(IllegalArgumentException.class, () -> orderService.createOrder(c.getId(),
                Map.of("SKU-2001", 1), DeliveryOption.HOME_DELIVERY, null, "Lenin st 5", CARD, "Test", "12/30"));
    }

    @Test
    void televisionShippingIsChargedOnlyOnce() {
        Customer c = newCustomer();
        // Q60C: $650 - 20% = $520; 43" TV ships for $15 in Bishkek
        Order pickup = orderService.createOrder(c.getId(), Map.of("SKU-3003", 1), DeliveryOption.PICKUP,
                null, null, CARD, "Test", "12/30");
        assertEquals(520.0, pickup.getGrandTotal());
        Order home = orderService.createOrder(c.getId(), Map.of("SKU-3003", 1), DeliveryOption.HOME_DELIVERY,
                DeliveryRegion.BISHKEK, "Chui ave 1", CARD, "Test", "12/30");
        assertEquals(535.0, home.getGrandTotal());
    }

    @Test
    void dealsFilterShowsOnlyDiscountedProductsBiggestFirst() {
        var deals = productService.search(new com.example.projectt.dto.ProductFilter(
                null, null, null, null, null, false, "discount", true));
        assertFalse(deals.isEmpty());
        assertTrue(deals.stream().allMatch(p -> p.getDiscountPercent() > 0));
        for (int i = 1; i < deals.size(); i++) {
            assertTrue(deals.get(i - 1).getDiscountPercent() >= deals.get(i).getDiscountPercent());
        }
        int all = productService.search(com.example.projectt.dto.ProductFilter.all()).size();
        assertTrue(deals.size() < all);
    }

    @Test
    void deliveryQueueAcceptsProductsInOrder() {
        int waiting = productService.getDeliveryQueue().size();
        var accepted = productService.receiveNextDelivery();
        assertEquals(ProductStatus.IN_STOCK, accepted.getStatus());
        assertEquals(waiting - 1, productService.getDeliveryQueue().size());
    }
}
