package com.example.projectt.controller.api;

import com.example.projectt.dto.CategoryStats;
import com.example.projectt.dto.ProductFilter;
import com.example.projectt.dto.ProductForm;
import com.example.projectt.dto.api.DiscountRequest;
import com.example.projectt.dto.api.ProductResponse;
import com.example.projectt.dto.api.StatusRequest;
import com.example.projectt.dto.api.StockRequest;
import com.example.projectt.model.ProductCategory;
import com.example.projectt.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductApiController {

    private final ProductService productService;

    public ProductApiController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> list(@RequestParam(required = false) String category,
                                      @RequestParam(required = false) String brand,
                                      @RequestParam(required = false) String q,
                                      @RequestParam(required = false) Double minPrice,
                                      @RequestParam(required = false) Double maxPrice,
                                      @RequestParam(defaultValue = "false") boolean inStock,
                                      @RequestParam(defaultValue = "false") boolean deals,
                                      @RequestParam(required = false) String sort) {
        ProductFilter filter = new ProductFilter(ProductCategory.fromString(category), brand, q,
                minPrice, maxPrice, inStock, sort, deals);
        return productService.search(filter).stream().map(ProductResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable String id) {
        return ProductResponse.from(productService.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@RequestBody ProductForm form) {
        return ProductResponse.from(productService.addProduct(form));
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable String id, @RequestBody ProductForm form) {
        return ProductResponse.from(productService.updateProduct(id, form));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        productService.removeProduct(id);
    }

    @PatchMapping("/{id}/discount")
    public ProductResponse discount(@PathVariable String id, @RequestBody DiscountRequest request) {
        return ProductResponse.from(productService.applyDiscount(id, request.percent()));
    }

    @PostMapping("/{id}/restock")
    public ProductResponse restock(@PathVariable String id, @RequestBody StockRequest request) {
        return ProductResponse.from(productService.addStock(id, request.amount()));
    }

    @PatchMapping("/{id}/status")
    public ProductResponse status(@PathVariable String id, @RequestBody StatusRequest request) {
        return ProductResponse.from(productService.changeStatus(id, request.status()));
    }

    @GetMapping("/deliveries")
    public List<ProductResponse> deliveryQueue() {
        return productService.getDeliveryQueue().stream().map(ProductResponse::from).toList();
    }

    @PostMapping("/deliveries/next")
    public ProductResponse receiveNextDelivery() {
        return ProductResponse.from(productService.receiveNextDelivery());
    }

    @PostMapping("/{id}/accept")
    public ProductResponse acceptDelivery(@PathVariable String id) {
        return ProductResponse.from(productService.acceptDelivery(id));
    }

    @GetMapping("/brands")
    public List<String> brands() {
        return productService.getBrands();
    }

    @GetMapping("/stats")
    public List<CategoryStats> stats() {
        return productService.getAllCategoryStats();
    }
}
