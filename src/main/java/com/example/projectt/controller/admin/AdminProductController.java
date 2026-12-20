package com.example.projectt.controller.admin;

import com.example.projectt.dto.ImportResult;
import com.example.projectt.dto.ProductFilter;
import com.example.projectt.dto.ProductForm;
import com.example.projectt.exception.StoreException;
import com.example.projectt.model.Product;
import com.example.projectt.model.ProductCategory;
import com.example.projectt.model.ProductStatus;
import com.example.projectt.service.ImageStorageService;
import com.example.projectt.service.ProductService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminProductController {

    private final ProductService productService;
    private final ImageStorageService imageStorage;

    public AdminProductController(ProductService productService, ImageStorageService imageStorage) {
        this.productService = productService;
        this.imageStorage = imageStorage;
    }

    // ---------- list ----------

    @GetMapping("/products")
    public String list(@RequestParam(required = false) String category,
                       @RequestParam(required = false) ProductStatus status,
                       @RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "id") String sort,
                       Model model) {
        ProductCategory cat = ProductCategory.fromString(category);
        List<Product> products = productService.getAll();
        products.removeIf(p -> (cat != null && p.getCategory() != cat) || (status != null && p.getStatus() != status));
        if (q != null && !q.isBlank()) {
            List<Product> found = productService.search(new ProductFilter(cat, null, q, null, null, false, sort));
            products.removeIf(p -> !found.contains(p) && !p.getId().equalsIgnoreCase(q.trim()));
        }
        sortList(products, sort);
        model.addAttribute("products", products);
        model.addAttribute("statuses", ProductStatus.values());
        model.addAttribute("selectedCategory", cat);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("q", q);
        model.addAttribute("sort", sort);
        model.addAttribute("activePage", "products");
        return "admin/products";
    }

    private void sortList(List<Product> list, String sort) {
        switch (sort) {
            case "price_asc" -> list.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
            case "price_desc" -> list.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
            case "name" -> list.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
            case "newest" -> list.sort((a, b) -> b.getReleaseDate().compareTo(a.getReleaseDate()));
            case "quantity" -> list.sort((a, b) -> Integer.compare(a.getQuantity(), b.getQuantity()));
            default -> list.sort(null);
        }
    }

    // ---------- create / edit ----------

    @GetMapping("/products/new")
    public String newForm(@RequestParam(required = false) String category, Model model) {
        ProductForm form = new ProductForm();
        ProductCategory cat = ProductCategory.fromString(category);
        if (cat != null) {
            form.setCategory(cat);
        }
        return showForm(model, form, false);
    }

    @PostMapping("/products")
    public String create(@ModelAttribute("form") ProductForm form,
                         @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                         Model model, RedirectAttributes ra) {
        String uploaded = null;
        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                uploaded = imageStorage.storeProductImage(form.getId(), imageFile);
                form.setImageUrl(uploaded);
            }
            Product p = productService.addProduct(form);
            ra.addFlashAttribute("success", "Product " + p.getId() + " created");
            return "redirect:/admin/products/" + p.getId() + "/edit";
        } catch (StoreException | IllegalArgumentException e) {
            String message = e.getMessage();
            if (uploaded != null) {               // the product was not saved, so drop its photo too
                imageStorage.deleteIfUploaded(uploaded);
                form.setImageUrl(null);
                message += " (choose the photo again)";
            }
            model.addAttribute("error", message);
            return showForm(model, form, false);
        }
    }

    @GetMapping("/products/{id}/edit")
    public String editForm(@PathVariable String id, Model model) {
        Product p = productService.getById(id);
        model.addAttribute("product", p);
        return showForm(model, ProductForm.from(p), true);
    }

    @PostMapping("/products/{id}")
    public String update(@PathVariable String id, @ModelAttribute("form") ProductForm form,
                         @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                         @RequestParam(value = "removeImage", defaultValue = "false") boolean removeImage,
                         Model model, RedirectAttributes ra) {
        String oldImage = productService.getById(id).getImageUrl();
        String uploaded = null;
        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                uploaded = imageStorage.storeProductImage(id, imageFile);
                form.setImageUrl(uploaded);
            } else if (removeImage) {
                form.setImageUrl(null);
            }
            Product saved = productService.updateProduct(id, form);
            if (oldImage != null && !oldImage.equals(saved.getImageUrl())) {
                imageStorage.deleteIfUploaded(oldImage);   // the old photo is not used any more
            }
            ra.addFlashAttribute("success", uploaded != null ? "Photo uploaded, changes saved" : "Changes saved");
            return "redirect:/admin/products/" + id + "/edit";
        } catch (StoreException | IllegalArgumentException e) {
            if (uploaded != null) {
                imageStorage.deleteIfUploaded(uploaded);
            }
            form.setImageUrl(oldImage);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("product", productService.getById(id));
            form.setId(id);
            return showForm(model, form, true);
        }
    }

    private String showForm(Model model, ProductForm form, boolean editing) {
        model.addAttribute("form", form);
        model.addAttribute("editing", editing);
        model.addAttribute("statuses", ProductStatus.values());
        model.addAttribute("activePage", "products");
        return "admin/product-form";
    }

    // ---------- quick actions ----------

    @PostMapping("/products/{id}/delete")
    public String delete(@PathVariable String id, RedirectAttributes ra) {
        try {
            String image = productService.getById(id).getImageUrl();
            productService.removeProduct(id);
            imageStorage.deleteIfUploaded(image);
            ra.addFlashAttribute("success", "Product " + id + " deleted");
            return "redirect:/admin/products";
        } catch (StoreException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/products/" + id + "/edit";
        }
    }

    @PostMapping("/products/{id}/discount")
    public String discount(@PathVariable String id, @RequestParam double percent, RedirectAttributes ra) {
        return action(ra, id, () -> {
            Product p = productService.applyDiscount(id, percent);
            return "Discount " + percent + "% applied. New price: $" + p.getDiscountedPrice();
        });
    }

    @PostMapping("/products/{id}/restock")
    public String restock(@PathVariable String id, @RequestParam int amount, RedirectAttributes ra) {
        return action(ra, id, () -> {
            Product p = productService.addStock(id, amount);
            return "Now in store: " + p.getQuantity() + " pcs, status " + p.getStatus();
        });
    }

    @PostMapping("/products/{id}/status")
    public String status(@PathVariable String id, @RequestParam ProductStatus status, RedirectAttributes ra) {
        return action(ra, id, () -> "Status changed to " + productService.changeStatus(id, status).getStatus());
    }

    private String action(RedirectAttributes ra, String id, java.util.function.Supplier<String> work) {
        try {
            ra.addFlashAttribute("success", work.get());
        } catch (StoreException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/products/" + id + "/edit";
    }

    // ---------- delivery queue ----------

    @GetMapping("/deliveries")
    public String deliveries(Model model) {
        model.addAttribute("queue", productService.getDeliveryQueue());
        model.addAttribute("activePage", "deliveries");
        return "admin/deliveries";
    }

    @PostMapping("/deliveries/next")
    public String receiveNext(RedirectAttributes ra) {
        try {
            Product p = productService.receiveNextDelivery();
            ra.addFlashAttribute("success", "Accepted: " + p.getFullName() + " -> " + p.getStatus());
        } catch (StoreException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/deliveries";
    }

    @PostMapping("/deliveries/{id}/accept")
    public String accept(@PathVariable String id, RedirectAttributes ra) {
        try {
            Product p = productService.acceptDelivery(id);
            ra.addFlashAttribute("success", "Accepted: " + p.getFullName() + " -> " + p.getStatus());
        } catch (StoreException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/deliveries";
    }

    // ---------- import / export (products.txt format) ----------

    @PostMapping("/products/import")
    public String importFile(@RequestParam("file") MultipartFile file, RedirectAttributes ra) {
        if (file.isEmpty()) {
            ra.addFlashAttribute("error", "Choose a file first");
            return "redirect:/admin/products";
        }
        try (InputStream in = file.getInputStream()) {
            ImportResult result = productService.importProducts(in);
            ra.addFlashAttribute("success", "Imported " + result.added() + " product(s)");
            ra.addFlashAttribute("importMessages", result.messages());
        } catch (IOException | StoreException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", "Import failed: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }

    @GetMapping("/products/export")
    public ResponseEntity<byte[]> export(@RequestParam(defaultValue = "id") String sort) {
        byte[] body = productService.exportProducts(sort).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"sorted_products.txt\"")
                .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                .body(body);
    }
}
