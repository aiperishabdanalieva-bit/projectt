package com.example.projectt.dto;

import com.example.projectt.model.Laptop;
import com.example.projectt.model.Product;
import com.example.projectt.model.ProductCategory;
import com.example.projectt.model.ProductStatus;
import com.example.projectt.model.Smartphone;
import com.example.projectt.model.Television;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Data of the "add / edit product" form (admin panel) and of the JSON body of POST/PUT /api/products.
 * Fields of all three categories live here; only the ones of the chosen category are used.
 */
public class ProductForm {
    private ProductCategory category = ProductCategory.SMARTPHONE;
    private String id;
    private String name;
    private String brand;
    private Double price;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate releaseDate = LocalDate.now();
    private ProductStatus status = ProductStatus.ACCEPTANCE;
    private Integer quantity = 0;
    private Double discountPercent = 0.0;
    private String description;
    private String imageUrl;
    // Smartphone
    private Integer storageGb;
    private String color;
    // Laptop
    private Integer ramGb;
    private boolean hasGpu;
    // Television
    private Integer diagonalInch;
    private String panelType;

    public static ProductForm from(Product p) {
        ProductForm f = new ProductForm();
        f.category = p.getCategory();
        f.id = p.getId();
        f.name = p.getName();
        f.brand = p.getBrand();
        f.price = p.getPrice();
        f.releaseDate = p.getReleaseDate();
        f.status = p.getStatus();
        f.quantity = p.getQuantity();
        f.discountPercent = p.getDiscountPercent();
        f.description = p.getDescription();
        f.imageUrl = p.getImageUrl();
        if (p instanceof Smartphone s) {
            f.storageGb = s.getStorageGb();
            f.color = s.getColor();
        } else if (p instanceof Laptop l) {
            f.ramGb = l.getRamGb();
            f.hasGpu = l.hasGpu();
        } else if (p instanceof Television t) {
            f.diagonalInch = t.getDiagonalInch();
            f.panelType = t.getPanelType();
        }
        return f;
    }

    public ProductCategory getCategory() { return category; }
    public void setCategory(ProductCategory category) { this.category = category; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
    public ProductStatus getStatus() { return status; }
    public void setStatus(ProductStatus status) { this.status = status; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Double getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(Double discountPercent) { this.discountPercent = discountPercent; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Integer getStorageGb() { return storageGb; }
    public void setStorageGb(Integer storageGb) { this.storageGb = storageGb; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public Integer getRamGb() { return ramGb; }
    public void setRamGb(Integer ramGb) { this.ramGb = ramGb; }
    public boolean isHasGpu() { return hasGpu; }
    public void setHasGpu(boolean hasGpu) { this.hasGpu = hasGpu; }
    public Integer getDiagonalInch() { return diagonalInch; }
    public void setDiagonalInch(Integer diagonalInch) { this.diagonalInch = diagonalInch; }
    public String getPanelType() { return panelType; }
    public void setPanelType(String panelType) { this.panelType = panelType; }
}
