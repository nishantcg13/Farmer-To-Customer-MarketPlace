package com.cdac.cart.controller;

import com.cdac.cart.dto.AddToCartRequest;
import com.cdac.cart.dto.CartResponse;
import com.cdac.cart.dto.UpdateCartItemRequest;
import com.cdac.cart.service.CartService;
import com.cdac.entity.Product;
import com.cdac.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CartController {

    private final CartService cartService;
    private final ProductRepository productRepository;

    public CartController(CartService cartService, ProductRepository productRepository) {
        this.cartService = cartService;
        this.productRepository = productRepository;
    }

    @GetMapping("/consumer/cart")
    public String viewCartPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        CartResponse cart = cartService.getCart(userId);
        List<Map<String, Object>> items = cart.getItems().stream()
                .map(i -> {
                    Product p = productRepository.findById(i.getProductId()).orElse(null);
                    Map<String, Object> prodMap = new HashMap<>();
                    prodMap.put("id", i.getProductId());
                    prodMap.put("name", i.getProductName());
                    prodMap.put("price", i.getPrice());
                    prodMap.put("unit", p != null && p.getUnit() != null ? p.getUnit().name().toLowerCase() : "kg");
                    prodMap.put("stockQuantity", p != null && p.getAvailableQuantity() != null
                            ? p.getAvailableQuantity().intValue() : 99);

                    Map<String, Object> row = new HashMap<>();
                    row.put("id", i.getCartItemId());
                    row.put("product", prodMap);
                    row.put("quantity", i.getQuantity().intValue());
                    row.put("lineTotal", i.getSubtotal());
                    return row;
                })
                .toList();

        model.addAttribute("cartItems", items);
        model.addAttribute("grandTotal", cart.getTotalAmount());
        return "consumer/cart";
    }

    @PostMapping("/consumer/cart/add")
    public String addToCartPage(@RequestParam Long productId,
                                @RequestParam(defaultValue = "1") int quantity,
                                HttpSession session,
                                RedirectAttributes ra) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        try {
            AddToCartRequest req = new AddToCartRequest();
            req.setProductId(productId);
            req.setQuantity(BigDecimal.valueOf(quantity));
            cartService.addToCart(userId, req);
            ra.addFlashAttribute("successMessage", "Product added to cart.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/consumer/cart";
    }

    @PostMapping("/consumer/cart/update")
    public String updateCartPage(@RequestParam Long cartItemId,
                                 @RequestParam int quantity,
                                 HttpSession session,
                                 RedirectAttributes ra) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        try {
            UpdateCartItemRequest req = new UpdateCartItemRequest();
            req.setQuantity(BigDecimal.valueOf(Math.max(1, quantity)));
            cartService.updateCartItem(userId, cartItemId, req);
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/consumer/cart";
    }

    @PostMapping("/consumer/cart/remove")
    public String removeFromCartPage(@RequestParam Long cartItemId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        cartService.removeCartItem(userId, cartItemId);
        return "redirect:/consumer/cart";
    }
}
