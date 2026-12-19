package com.example.projectt.controller.web;

import com.example.projectt.exception.StoreException;
import com.example.projectt.service.Cart;
import com.example.projectt.service.CartService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final Cart cart;
    private final CartService cartService;

    public CartController(Cart cart, CartService cartService) {
        this.cart = cart;
        this.cartService = cartService;
    }

    @GetMapping
    public String view(Model model) {
        model.addAttribute("cart", cartService.view(cart));
        return "cart";
    }

    @PostMapping("/add")
    public String add(@RequestParam String productId, @RequestParam(defaultValue = "1") int quantity,
                      @RequestParam(required = false) String back, RedirectAttributes ra) {
        try {
            cartService.add(cart, productId, quantity);
            ra.addFlashAttribute("success", "Added to cart");
        } catch (StoreException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + (isLocalPath(back) ? back : "/cart");
    }

    @PostMapping("/update")
    public String update(@RequestParam String productId, @RequestParam int quantity, RedirectAttributes ra) {
        try {
            cartService.update(cart, productId, quantity);
        } catch (StoreException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/remove/{productId}")
    public String remove(@PathVariable String productId) {
        cart.remove(productId);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clear() {
        cart.clear();
        return "redirect:/cart";
    }

    /** Only redirect inside this site (protects against open redirects). */
    static boolean isLocalPath(String path) {
        return path != null && path.startsWith("/") && !path.startsWith("//");
    }
}
