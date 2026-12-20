package com.cdac.controller;

import com.cdac.cart.service.CartService;
import com.cdac.dto.UpdateUserRequest;
import com.cdac.entity.User;
import com.cdac.repository.OrderRepository;
import com.cdac.repository.UserRepository;
import com.cdac.service.UserService;
import com.cdac.wishlist.service.WishlistService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final WishlistService wishlistService;
    private final OrderRepository orderRepository;

    public UserController(
            UserService userService,
            UserRepository userRepository,
            CartService cartService,
            WishlistService wishlistService,
            OrderRepository orderRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.cartService = cartService;
        this.wishlistService = wishlistService;
        this.orderRepository = orderRepository;
    }

    @GetMapping("/consumer/dashboard")
    public String consumerDashboard(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        int cartCount = 0;
        int wishlistCount = 0;
        try { cartCount = cartService.getCart(userId).getTotalItems(); } catch (Exception ignored) {}
        try { wishlistCount = wishlistService.getWishlist(userId).getTotalItems(); } catch (Exception ignored) {}
        int orderCount = orderRepository.findByConsumerIdOrderByCreatedAtDesc(userId).size();

        model.addAttribute("cartCount", cartCount);
        model.addAttribute("orderCount", orderCount);
        model.addAttribute("wishlistCount", wishlistCount);
        return "consumer/dashboard";
    }

    @GetMapping("/consumer/profile")
    public String consumerProfile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        User user = userRepository.findById(userId).orElseThrow();
        model.addAttribute("userProfile", new UpdateUserRequest(user.getName(), user.getMobileNumber()));
        model.addAttribute("userEmail", user.getEmail());
        model.addAttribute("userRole", user.getRole().name());
        model.addAttribute("userAddress", "");
        return "consumer/profile";
    }

    @PostMapping("/consumer/profile")
    public String updateConsumerProfile(@Valid @ModelAttribute("userProfile") UpdateUserRequest req,
                                        BindingResult bindingResult,
                                        HttpSession session,
                                        Model model,
                                        RedirectAttributes ra) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) return "redirect:/login";
        if (bindingResult.hasErrors()) {
            model.addAttribute("userEmail", email);
            model.addAttribute("userRole", session.getAttribute("userRole"));
            model.addAttribute("userAddress", "");
            return "consumer/profile";
        }

        userService.updateOwnProfile(email, req);
        session.setAttribute("userName", req.getName());
        session.setAttribute("userMobile", req.getMobileNumber());
        ra.addFlashAttribute("successMessage", "Profile updated successfully.");
        return "redirect:/consumer/profile";
    }
}
