package com.cdac.wishlist.controller;

import com.cdac.entity.Product;
import com.cdac.repository.ProductRepository;
import com.cdac.wishlist.dto.WishlistResponse;
import com.cdac.wishlist.entity.Wishlist;
import com.cdac.wishlist.repository.WishlistItemRepository;
import com.cdac.wishlist.repository.WishlistRepository;
import com.cdac.wishlist.service.WishlistService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class WishlistController {

    private final WishlistService wishlistService;
    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final ProductRepository productRepository;

    public WishlistController(
            WishlistService wishlistService,
            WishlistRepository wishlistRepository,
            WishlistItemRepository wishlistItemRepository,
            ProductRepository productRepository) {
        this.wishlistService = wishlistService;
        this.wishlistRepository = wishlistRepository;
        this.wishlistItemRepository = wishlistItemRepository;
        this.productRepository = productRepository;
    }

    @GetMapping("/consumer/wishlist")
    public String viewWishlistPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        List<Map<String, Object>> items = Collections.emptyList();
        try {
            WishlistResponse wishlist = wishlistService.getWishlist(userId);
            items = wishlist.getItems().stream()
                    .map(i -> {
                        Product p = productRepository.findById(i.getProductId()).orElse(null);
                        Map<String, Object> prodMap = new HashMap<>();
                        prodMap.put("id", i.getProductId());
                        prodMap.put("name", i.getProductName());
                        prodMap.put("price", i.getPrice());
                        prodMap.put("unit", p != null && p.getUnit() != null ? p.getUnit().name().toLowerCase() : "kg");
                        prodMap.put("farmerName", p != null && p.getLocation() != null ? p.getLocation() : "Local Farm");

                        Map<String, Object> row = new HashMap<>();
                        row.put("id", i.getWishlistItemId());
                        row.put("product", prodMap);
                        return row;
                    })
                    .toList();
        } catch (Exception ignored) {
        }
        model.addAttribute("wishlistItems", items);
        return "consumer/wishlist";
    }

    @PostMapping("/consumer/wishlist/add")
    public String addToWishlistPage(@RequestParam Long productId,
                                    HttpSession session,
                                    RedirectAttributes ra) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        wishlistService.addToWishlist(userId, productId);
        ra.addFlashAttribute("successMessage", "Product added to wishlist.");
        return "redirect:/consumer/wishlist";
    }

    @PostMapping("/consumer/wishlist/remove")
    @Transactional
    public String removeFromWishlistPage(@RequestParam Long wishlistItemId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        Wishlist wishlist = wishlistRepository.findByUser_Id(userId).orElse(null);
        if (wishlist != null) {
            wishlistItemRepository.findById(wishlistItemId).ifPresent(item -> {
                if (item.getWishlist().getId().equals(wishlist.getId())) {
                    wishlistItemRepository.delete(item);
                }
            });
        }
        return "redirect:/consumer/wishlist";
    }
}
