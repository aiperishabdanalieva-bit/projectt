package com.example.projectt.controller.web;

import com.example.projectt.dto.ProductFilter;
import com.example.projectt.exception.ProductNotFoundException;
import com.example.projectt.model.Product;
import com.example.projectt.model.ProductCategory;
import com.example.projectt.model.ProductStatus;
import com.example.projectt.service.ProductService;
import com.example.projectt.util.PriceTagPrinter;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class CatalogController {

    private final ProductService productService;

    public CatalogController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/catalog")
    public String catalog(@RequestParam(required = false) String category,
                          @RequestParam(required = false) String brand,
                          @RequestParam(required = false) String q,
                          @RequestParam(required = false) Double minPrice,
                          @RequestParam(required = false) Double maxPrice,
                          @RequestParam(defaultValue = "false") boolean inStock,
                          @RequestParam(defaultValue = "false") boolean deals,
                          @RequestParam(required = false) String sort,
                          Model model) {
        ProductCategory cat = ProductCategory.fromString(category);
        if (sort == null || sort.isBlank()) {
            sort = deals ? "discount" : "id";      // deals: the biggest discount first
        }
        List<Product> products = productService.search(
                new ProductFilter(cat, brand, q, minPrice, maxPrice, inStock, sort, deals));
        model.addAttribute("products", products);
        model.addAttribute("brands", productService.getBrands());
        model.addAttribute("selectedCategory", cat);
        model.addAttribute("brand", brand);
        model.addAttribute("q", q);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("inStock", inStock);
        model.addAttribute("deals", deals);
        model.addAttribute("sort", sort);
        return "catalog";
    }

    @GetMapping("/product/{id}")
    public String product(@PathVariable String id, Model model) {
        Product product = productService.getById(id);
        if (product.getStatus() == ProductStatus.DISCONTINUED) {
            throw new ProductNotFoundException(id);
        }
        model.addAttribute("product", product);
        model.addAttribute("selectedCategory", product.getCategory());
        model.addAttribute("priceTag", PriceTagPrinter.makeTag(product));
        model.addAttribute("related", productService.getRelated(product, 4));
        return "product";
    }
}
