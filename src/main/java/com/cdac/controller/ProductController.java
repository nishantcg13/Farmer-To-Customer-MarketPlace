package com.cdac.controller;

import com.cdac.common.enums.ProductStatus;
import com.cdac.common.enums.ProductUnit;
import com.cdac.entity.Category;
import com.cdac.entity.Product;
import com.cdac.entity.ProductImage;
import com.cdac.repository.CategoryRepository;
import com.cdac.repository.ProductImageRepository;
import com.cdac.repository.ProductRepository;
import com.cdac.serviceImpl.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
public class ProductController {

    private final ProductService productService;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductImageRepository productImageRepository;

    public ProductController(
            ProductService productService,
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            ProductImageRepository productImageRepository) {
        this.productService = productService;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productImageRepository = productImageRepository;
    }

    // ==================== THYMELEAF PUBLIC & FARMER PRODUCT PAGES ====================

    @GetMapping("/products")
    @Transactional(readOnly = true)
    public String listProductsPage(@RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) String category,
                                   Model model) {
        List<Product> all = (keyword != null && !keyword.isBlank())
                ? productService.searchProductsByName(keyword)
                : productService.getAllProducts();

        List<Map<String, Object>> filtered = all.stream()
                .filter(p -> category == null || category.isBlank()
                        || (p.getCategory() != null && p.getCategory().getName().equalsIgnoreCase(category)))
                .map(this::toProductMap)
                .toList();

        model.addAttribute("products", filtered);
        model.addAttribute("categories", getCategoryNames());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        return "public/products";
    }

    @GetMapping("/products/{id}")
    @Transactional(readOnly = true)
    public String productDetailsPage(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
        model.addAttribute("product", toProductMap(product));
        return "public/product-details";
    }

    @GetMapping("/farmer/products")
    @Transactional(readOnly = true)
    public String manageProductsPage(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        List<Map<String, Object>> list = productService.getAllProducts().stream()
                .map(this::toProductMap)
                .toList();
        model.addAttribute("products", list);
        return "farmer/manage-products";
    }

    @GetMapping("/farmer/products/add")
    public String addProductPage(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Map<String, Object> form = new HashMap<>();
        form.put("name", "");
        form.put("category", "");
        form.put("price", "");
        form.put("stockQuantity", "");
        form.put("unit", "");
        form.put("description", "");
        model.addAttribute("productRequest", form);
        model.addAttribute("categories", getCategoryNames());
        return "farmer/add-product";
    }

    @PostMapping("/farmer/products/add")
    public String addProductForm(@RequestParam String name,
                                 @RequestParam String category,
                                 @RequestParam BigDecimal price,
                                 @RequestParam BigDecimal stockQuantity,
                                 @RequestParam String unit,
                                 @RequestParam(required = false) String description,
                                 @RequestParam(required = false) MultipartFile imageFile,
                                 HttpSession session,
                                 RedirectAttributes ra) {
        if (session.getAttribute("userId") == null) return "redirect:/login";

        Category cat = categoryRepository.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(category))
                .findFirst()
                .orElseGet(() -> {
                    Category newCat = new Category();
                    newCat.setName(category.isBlank() ? "Vegetables" : category);
                    newCat.setActive(true);
                    return categoryRepository.save(newCat);
                });

        Product product = new Product();
        product.setName(name);
        product.setCategory(cat);
        product.setPrice(price);
        product.setAvailableQuantity(stockQuantity);
        product.setMinimumOrderQuantity(BigDecimal.ONE);
        product.setUnit(parseUnit(unit));
        product.setDescription(description);
        product.setLocation("Local Farm");
        product.setStatus(stockQuantity.compareTo(BigDecimal.ZERO) > 0
                ? ProductStatus.AVAILABLE : ProductStatus.OUT_OF_STOCK);
        Product saved = productService.addProduct(product);
        saveProductImage(saved, imageFile);

        ra.addFlashAttribute("successMessage", "Product added successfully.");
        return "redirect:/farmer/products";
    }

    @GetMapping("/farmer/products/edit/{id}")
    @Transactional(readOnly = true)
    public String editProductPage(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Product p = productService.getProductById(id).orElseThrow();
        Map<String, Object> form = new HashMap<>();
        form.put("name", p.getName());
        form.put("category", p.getCategory() != null ? p.getCategory().getName() : "");
        form.put("price", p.getPrice());
        form.put("stockQuantity", p.getAvailableQuantity() != null ? p.getAvailableQuantity().intValue() : 0);
        form.put("unit", p.getUnit() != null ? p.getUnit().name() : "KG");
        form.put("description", p.getDescription());
        model.addAttribute("productRequest", form);
        model.addAttribute("productId", id);
        model.addAttribute("categories", getCategoryNames());
        return "farmer/edit-product";
    }

    @PostMapping("/farmer/products/edit/{id}")
    public String editProductForm(@PathVariable Long id,
                                  @RequestParam String name,
                                  @RequestParam BigDecimal price,
                                  @RequestParam BigDecimal stockQuantity,
                                  @RequestParam String unit,
                                  @RequestParam(required = false) String description,
                                  @RequestParam(required = false) MultipartFile imageFile,
                                  HttpSession session,
                                  RedirectAttributes ra) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Product p = productRepository.findById(id).orElseThrow();
        p.setName(name);
        p.setPrice(price);
        p.setAvailableQuantity(stockQuantity);
        p.setUnit(parseUnit(unit));
        p.setDescription(description);
        p.setStatus(stockQuantity.compareTo(BigDecimal.ZERO) > 0
                ? ProductStatus.AVAILABLE : ProductStatus.OUT_OF_STOCK);
        Product saved = productRepository.save(p);
        saveProductImage(saved, imageFile);

        ra.addFlashAttribute("successMessage", "Product updated successfully.");
        return "redirect:/farmer/products";
    }

    @PostMapping("/farmer/products/delete/{id}")
    public String deleteProductForm(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        productService.deleteProduct(id);
        ra.addFlashAttribute("successMessage", "Product deleted.");
        return "redirect:/farmer/products";
    }

    private void saveProductImage(Product product, MultipartFile imageFile) {
        if (imageFile == null || imageFile.isEmpty()) {
            return;
        }
        try {
            Path uploadDir = Paths.get("uploads", "products");
            Files.createDirectories(uploadDir);
            String original = imageFile.getOriginalFilename() != null
                    ? Paths.get(imageFile.getOriginalFilename()).getFileName().toString()
                    : "image.png";
            String filename = UUID.randomUUID() + "_" + original.replaceAll("[^a-zA-Z0-9._-]", "_");
            Files.copy(imageFile.getInputStream(), uploadDir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);

            ProductImage img = new ProductImage();
            img.setProduct(product);
            img.setImageUrl("/uploads/products/" + filename);
            img.setPrimaryImage(true);
            productImageRepository.save(img);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save product image", e);
        }
    }

    private List<String> getCategoryNames() {
        List<String> names = categoryRepository.findAll().stream()
                .map(Category::getName)
                .toList();
        return names.isEmpty() ? List.of("Vegetables", "Fruits", "Dairy", "Grains") : names;
    }

    private ProductUnit parseUnit(String unit) {
        if (unit == null || unit.isBlank()) return ProductUnit.KG;
        try {
            return ProductUnit.valueOf(unit.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ProductUnit.KG;
        }
    }

    private Map<String, Object> toProductMap(Product p) {
        List<ProductImage> images = productImageRepository.findByProductId(p.getId());
        String imgUrl = images.isEmpty()
                ? "/images/products/placeholder.svg"
                : images.get(images.size() - 1).getImageUrl();
        String categoryName = "";
        if (p.getCategory() != null) {
            categoryName = categoryRepository.findById(p.getCategory().getId())
                    .map(Category::getName)
                    .orElse("");
        }
        Map<String, Object> map = new HashMap<>();
        map.put("id", p.getId());
        map.put("name", p.getName());
        map.put("category", categoryName);
        map.put("price", p.getPrice() != null ? p.getPrice().doubleValue() : 0.0);
        map.put("stockQuantity", p.getAvailableQuantity() != null ? p.getAvailableQuantity().intValue() : 0);
        map.put("unit", p.getUnit() != null ? p.getUnit().name().toLowerCase() : "kg");
        map.put("farmerName", p.getLocation() != null ? p.getLocation() : "Local Farm");
        map.put("imageUrl", imgUrl);
        map.put("description", p.getDescription());
        return map;
    }
}
