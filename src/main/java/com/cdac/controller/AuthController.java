package com.cdac.controller;

import com.cdac.dto.RegisterRequest;
import com.cdac.entity.Product;
import com.cdac.entity.ProductImage;
import com.cdac.entity.User;
import com.cdac.repository.ProductImageRepository;
import com.cdac.repository.ProductRepository;
import com.cdac.repository.UserRepository;
import com.cdac.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(
            AuthService authService,
            UserRepository userRepository,
            ProductRepository productRepository,
            ProductImageRepository productImageRepository) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Map<String, Object>> recent = productRepository.findAll().stream()
                .limit(4)
                .map(this::toProductMap)
                .toList();
        model.addAttribute("recentProducts", recent);
        return "public/home";
    }

    @GetMapping("/about")
    public String about() {
        return "public/about";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "public/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          HttpSession session) {
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return "redirect:/login?error";
        }
        session.setAttribute("userId", user.getId());
        session.setAttribute("userEmail", user.getEmail());
        session.setAttribute("userName", user.getName());
        session.setAttribute("userMobile", user.getMobileNumber());
        session.setAttribute("userRole", user.getRole().name());

        if ("ADMIN".equals(user.getRole().name())) {
            return "redirect:/admin/farmers/pending";
        }
        if ("FARMER".equals(user.getRole().name())) {
            return "redirect:/farmer/dashboard";
        }
        return "redirect:/consumer/dashboard";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "public/register";
    }

    @PostMapping("/register")
    public String doRegister(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            return "public/register";
        }
        try {
            authService.register(request);
            return "redirect:/login?registered";
        } catch (RuntimeException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "public/register";
        }
    }

    @PostMapping("/logout")
    public String doLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "errors/access-denied";
    }

    @GetMapping("/error-page")
    public String errorPage() {
        return "errors/error";
    }

    private Map<String, Object> toProductMap(Product p) {
        List<ProductImage> images = productImageRepository.findByProductId(p.getId());
        String imgUrl = images.isEmpty()
                ? "/images/products/placeholder.svg"
                : images.get(images.size() - 1).getImageUrl();
        Map<String, Object> map = new HashMap<>();
        map.put("id", p.getId());
        map.put("name", p.getName());
        map.put("price", p.getPrice() != null ? p.getPrice().doubleValue() : 0.0);
        map.put("unit", p.getUnit() != null ? p.getUnit().name().toLowerCase() : "kg");
        map.put("farmerName", p.getLocation() != null ? p.getLocation() : "Local Farm");
        map.put("imageUrl", imgUrl);
        return map;
    }
}
