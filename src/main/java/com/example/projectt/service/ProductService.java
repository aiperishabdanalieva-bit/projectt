package com.example.projectt.service;

import com.example.projectt.dto.CategoryStats;
import com.example.projectt.dto.ImportResult;
import com.example.projectt.dto.ProductFilter;
import com.example.projectt.dto.ProductForm;
import com.example.projectt.exception.BusinessRuleException;
import com.example.projectt.exception.DuplicateProductException;
import com.example.projectt.exception.ProductNotFoundException;
import com.example.projectt.model.Product;
import com.example.projectt.model.ProductCategory;
import com.example.projectt.model.ProductStatus;
import com.example.projectt.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Business logic for the product catalog, stock, deliveries and discounts. */
@Service
public class ProductService {

    private final ProductRepository repository;
    private final ProductFactory factory;
    private final FileService fileService;

    public ProductService(ProductRepository repository, ProductFactory factory, FileService fileService) {
        this.repository = repository;
        this.factory = factory;
        this.fileService = fileService;
    }

    // ---------- reading ----------

    public List<Product> getAll() {
        return repository.findAll();
    }

    public Product getById(String id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    /** Products a customer may see in the shop (everything except DISCONTINUED). */
    public List<Product> getVisibleProducts() {
        return getAll().stream().filter(p -> p.getStatus() != ProductStatus.DISCONTINUED).collect(Collectors.toList());
    }

    public List<Product> search(ProductFilter f) {
        List<Product> result = new ArrayList<>(getVisibleProducts());
        if (f.category() != null) {
            result.removeIf(p -> p.getCategory() != f.category());
        }
        if (f.brand() != null && !f.brand().isBlank()) {
            result.removeIf(p -> !p.getBrand().equalsIgnoreCase(f.brand().trim()));
        }
        if (f.query() != null && !f.query().isBlank()) {
            String q = f.query().trim().toLowerCase();
            result.removeIf(p -> !(p.getName().toLowerCase().contains(q)
                    || p.getBrand().toLowerCase().contains(q)
                    || p.getId().toLowerCase().contains(q)
                    || p.getKeySpecs().toLowerCase().contains(q)));
        }
        if (f.minPrice() != null) {
            result.removeIf(p -> p.calculateTotalCost() < f.minPrice());
        }
        if (f.maxPrice() != null) {
            result.removeIf(p -> p.calculateTotalCost() > f.maxPrice());
        }
        if (f.inStockOnly()) {
            result.removeIf(p -> !p.isAvailable());
        }
        if (f.dealsOnly()) {
            result.removeIf(p -> p.getDiscountPercent() <= 0);
        }
        sort(result, f.sort());
        return result;
    }

    public List<String> getBrands() {
        TreeSet<String> brands = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Product p : getVisibleProducts()) {
            brands.add(p.getBrand());
        }
        return new ArrayList<>(brands);
    }

    public List<Product> filterByBrand(String brand) {
        return search(new ProductFilter(null, brand, null, null, null, false, null));
    }

    public List<Product> filterByMaxPrice(double maxPrice) {
        return search(new ProductFilter(null, null, null, null, maxPrice, false, null));
    }

    public List<Product> filterInStock() {
        return getAll().stream().filter(Product::isAvailable).collect(Collectors.toList());
    }

    public List<Product> getDeals(int limit) {
        return filterInStock().stream()
                .filter(p -> p.getDiscountPercent() > 0)
                .sorted(Comparator.comparingDouble(Product::getDiscountPercent).reversed())
                .limit(limit).collect(Collectors.toList());
    }

    public List<Product> getNewArrivals(int limit) {
        return sortByNewest().stream().filter(Product::isAvailable).limit(limit).collect(Collectors.toList());
    }

    public List<Product> getRelated(Product product, int limit) {
        return filterInStock().stream()
                .filter(p -> p.getCategory() == product.getCategory() && !p.equals(product))
                .limit(limit).collect(Collectors.toList());
    }

    public List<Product> getLowStock(int threshold) {
        return getAll().stream()
                .filter(p -> p.getStatus() == ProductStatus.IN_STOCK && p.getQuantity() <= threshold)
                .collect(Collectors.toList());
    }

    // ---------- sorting (same options as the console version) ----------

    public List<Product> sortNatural() { return sorted("id"); }
    public List<Product> sortByPrice() { return sorted("price_asc"); }
    public List<Product> sortByName() { return sorted("name"); }
    public List<Product> sortByNewest() { return sorted("newest"); }

    private List<Product> sorted(String key) {
        List<Product> copy = getAll();
        sort(copy, key);
        return copy;
    }

    private void sort(List<Product> list, String key) {
        if (key == null) {
            key = "id";
        }
        switch (key) {
            case "price_asc" -> list.sort(Comparator.comparingDouble(Product::calculateTotalCost));
            case "price_desc" -> list.sort(Comparator.comparingDouble(Product::calculateTotalCost).reversed());
            case "name" -> list.sort(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
            case "newest" -> list.sort(Comparator.comparing(Product::getReleaseDate).reversed());
            case "discount" -> list.sort(Comparator.comparingDouble(Product::getDiscountPercent).reversed());
            default -> Collections.sort(list); // Comparable<Product>: by ID
        }
    }

    // ---------- managing products ----------

    @Transactional
    public Product addProduct(ProductForm form) {
        return addProduct(factory.create(form));
    }

    @Transactional
    public Product addProduct(Product p) {
        if (repository.existsById(p.getId())) {
            throw new DuplicateProductException(p.getId());
        }
        normalizeStatus(p);
        repository.insert(p);
        return p;
    }

    @Transactional
    public Product updateProduct(String id, ProductForm form) {
        Product p = getById(id);
        if (form.getCategory() != null && form.getCategory() != p.getCategory()) {
            throw new BusinessRuleException("The category of an existing product cannot be changed");
        }
        factory.update(p, form);
        normalizeStatus(p);
        repository.update(p);
        return p;
    }

    @Transactional
    public void removeProduct(String id) {
        Product p = getById(id);
        if (repository.isUsedInOrders(p.getId())) {
            throw new BusinessRuleException(p.getName() + " already appears in customer orders and cannot be deleted. "
                    + "Set its status to DISCONTINUED instead.");
        }
        repository.deleteById(p.getId());
    }

    @Transactional
    public Product changeStatus(String id, ProductStatus newStatus) {
        Product p = getById(id);
        if (newStatus == ProductStatus.IN_STOCK && p.getQuantity() == 0) {
            throw new BusinessRuleException("Cannot put " + p.getName() + " on sale: quantity is 0. Add stock first.");
        }
        p.setStatus(newStatus);
        repository.update(p);
        return p;
    }

    @Transactional
    public Product applyDiscount(String id, double percent) {
        Product p = getById(id);
        p.applyDiscount(percent);
        repository.update(p);
        return p;
    }

    @Transactional
    public Product addStock(String id, int amount) {
        Product p = getById(id);
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (p.getStatus() == ProductStatus.DISCONTINUED) {
            throw new BusinessRuleException("Product is discontinued, cannot add stock");
        }
        p.setQuantity(p.getQuantity() + amount);
        if (p.getStatus() == ProductStatus.OUT_OF_STOCK) {
            p.setStatus(ProductStatus.IN_STOCK);
        }
        repository.update(p);
        return p;
    }

    /** A sold-out product cannot stay IN_STOCK. */
    private void normalizeStatus(Product p) {
        if (p.getStatus() == ProductStatus.IN_STOCK && p.getQuantity() == 0) {
            p.setStatus(ProductStatus.OUT_OF_STOCK);
        }
    }

    // ---------- delivery queue (products with status ACCEPTANCE, first come first served) ----------

    public List<Product> getDeliveryQueue() {
        return getAll().stream()
                .filter(p -> p.getStatus() == ProductStatus.ACCEPTANCE)
                .sorted(Comparator.comparing(Product::getCreatedAt, Comparator.nullsFirst(Comparator.<LocalDateTime>naturalOrder()))
                        .thenComparing(Product::getId))
                .collect(Collectors.toList());
    }

    @Transactional
    public Product receiveNextDelivery() {
        List<Product> queue = getDeliveryQueue();
        if (queue.isEmpty()) {
            throw new BusinessRuleException("The delivery queue is empty");
        }
        return acceptDelivery(queue.get(0).getId());
    }

    @Transactional
    public Product acceptDelivery(String id) {
        Product p = getById(id);
        if (p.getStatus() != ProductStatus.ACCEPTANCE) {
            throw new BusinessRuleException(p.getName() + " is not waiting for acceptance (status " + p.getStatus() + ")");
        }
        p.setStatus(p.getQuantity() > 0 ? ProductStatus.IN_STOCK : ProductStatus.OUT_OF_STOCK);
        repository.update(p);
        return p;
    }

    // ---------- statistics ----------

    public CategoryStats getCategoryStats(ProductCategory category) {
        return repository.getPriceStats(Objects.requireNonNull(category));
    }

    public List<CategoryStats> getAllCategoryStats() {
        List<CategoryStats> stats = new ArrayList<>();
        for (ProductCategory c : ProductCategory.values()) {
            stats.add(getCategoryStats(c));
        }
        return stats;
    }

    public Map<ProductStatus, Long> countByStatus() {
        Map<ProductStatus, Long> counts = new EnumMap<>(ProductStatus.class);
        for (ProductStatus s : ProductStatus.values()) {
            counts.put(s, 0L);
        }
        for (Product p : getAll()) {
            counts.merge(p.getStatus(), 1L, Long::sum);
        }
        return counts;
    }

    // ---------- file import / export ----------

    @Transactional
    public ImportResult importProducts(InputStream input) {
        FileService.ParseResult parsed = fileService.loadProducts(input);
        List<String> messages = new ArrayList<>(parsed.errors());
        int added = 0;
        for (Product p : parsed.products()) {
            if (repository.existsById(p.getId())) {
                messages.add("Duplicate ID ignored: " + p.getId());
            } else {
                addProduct(p);
                added++;
            }
        }
        return new ImportResult(added, messages);
    }

    public String exportProducts(String sort) {
        List<Product> list = getAll();
        sort(list, sort);
        return fileService.toText(list);
    }
}
