package com.example.projectt.controller.web;

import com.example.projectt.model.Product;
import com.example.projectt.model.ProductCategory;
import com.example.projectt.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.EnumMap;
import java.util.Map;

@Controller
public class HomeController {

    private final ProductService productService;

    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/")
    public String home(Model model) {
        Map<ProductCategory, Long> counts = new EnumMap<>(ProductCategory.class);
        for (ProductCategory c : ProductCategory.values()) {
            counts.put(c, 0L);
        }
        for (Product p : productService.filterInStock()) {
            counts.merge(p.getCategory(), 1L, Long::sum);
        }
        model.addAttribute("deals", productService.getDeals(4));
        model.addAttribute("newArrivals", productService.getNewArrivals(8));
        model.addAttribute("brands", productService.getBrands());
        model.addAttribute("categoryCounts", counts);
        return "index";
    }
}
