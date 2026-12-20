package com.cdac.controller;

import com.cdac.dto.OrderDtos.CreateRecurringRequest;
import com.cdac.dto.OrderDtos.RecurringOrderResponse;
import com.cdac.dto.OrderDtos.UpdateRecurringRequest;
import com.cdac.entity.Order;
import com.cdac.entity.Product;
import com.cdac.entity.RecurringOrder;
import com.cdac.entity.User;
import com.cdac.repository.ProductRepository;
import com.cdac.repository.RecurringOrderRepository;
import com.cdac.repository.UserRepository;
import com.cdac.serviceImpl.RecurringOrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class RecurringOrderController {

    private final RecurringOrderService service;
    private final RecurringOrderRepository recurringOrderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public RecurringOrderController(
            RecurringOrderService service,
            RecurringOrderRepository recurringOrderRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {
        this.service = service;
        this.recurringOrderRepository = recurringOrderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // ==================== THYMELEAF RECURRING ORDER PAGES ====================

    @GetMapping("/consumer/recurring-orders")
    public String consumerRecurringPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        List<Map<String, Object>> recs = recurringOrderRepository.findByConsumerIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toRecurringMap)
                .toList();
        List<Map<String, Object>> products = productRepository.findAll().stream()
                .map(p -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", p.getId());
                    m.put("name", p.getName());
                    return m;
                })
                .toList();

        model.addAttribute("recurringOrders", recs);
        model.addAttribute("products", products);
        model.addAttribute("hasNextDeliveryDate", true);
        return "consumer/recurring-orders";
    }

    @PostMapping("/consumer/recurring-orders/add")
    public String addRecurringPage(@RequestParam Long productId,
                                   @RequestParam int quantity,
                                   @RequestParam String frequency,
                                   HttpSession session,
                                   RedirectAttributes ra) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        RecurringOrder.Frequency freq = RecurringOrder.Frequency.valueOf(frequency.toUpperCase());
        RecurringOrder rec = new RecurringOrder();
        rec.setConsumerId(userId);
        rec.setProductId(productId);
        rec.setFarmerId(1L);
        rec.setQuantity(BigDecimal.valueOf(quantity));
        rec.setFrequency(freq);
        rec.setIntervalDays(freq == RecurringOrder.Frequency.EVERY_N_DAYS ? 2 : null);
        rec.setStartDate(LocalDate.now());
        rec.setNextOrderDate(LocalDate.now().plusDays(1));
        rec.setDeliveryType(Order.DeliveryType.HOME_DELIVERY);
        rec.setPaymentMethod(Order.PaymentMethod.COD);
        rec.setAddressSnapshot("Default Delivery Address");
        rec.setStatus(RecurringOrder.RecurringStatus.ACTIVE);
        recurringOrderRepository.save(rec);

        ra.addFlashAttribute("successMessage", "Recurring order scheduled.");
        return "redirect:/consumer/recurring-orders";
    }

    @PostMapping("/consumer/recurring-orders/edit")
    public String editRecurringPage(@RequestParam Long recurringOrderId,
                                    @RequestParam int quantity,
                                    HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        recurringOrderRepository.findById(recurringOrderId).ifPresent(r -> {
            r.setQuantity(BigDecimal.valueOf(Math.max(1, quantity)));
            recurringOrderRepository.save(r);
        });
        return "redirect:/consumer/recurring-orders";
    }

    @PostMapping("/consumer/recurring-orders/stop")
    public String stopRecurringPage(@RequestParam Long recurringOrderId, HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        recurringOrderRepository.findById(recurringOrderId).ifPresent(r -> {
            r.setStatus(RecurringOrder.RecurringStatus.CANCELLED);
            recurringOrderRepository.save(r);
        });
        return "redirect:/consumer/recurring-orders";
    }

    @GetMapping("/farmer/recurring-orders")
    public String farmerRecurringPage(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        List<Map<String, Object>> recs = recurringOrderRepository.findAll().stream()
                .map(this::toRecurringMap)
                .toList();
        model.addAttribute("recurringOrders", recs);
        return "farmer/recurring-orders";
    }

    @PostMapping("/farmer/recurring-orders/{id}/stop")
    public String farmerStopRecurringPage(@PathVariable Long id, HttpSession session) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        recurringOrderRepository.findById(id).ifPresent(r -> {
            r.setStatus(RecurringOrder.RecurringStatus.CANCELLED);
            recurringOrderRepository.save(r);
        });
        return "redirect:/farmer/recurring-orders";
    }

    private Map<String, Object> toRecurringMap(RecurringOrder r) {
        String consumerName = userRepository.findById(r.getConsumerId()).map(User::getName).orElse("Customer");
        Product p = productRepository.findById(r.getProductId()).orElse(null);
        String productName = p != null ? p.getName() : "Product";
        String unit = p != null && p.getUnit() != null ? p.getUnit().name().toLowerCase() : "";

        Map<String, Object> map = new HashMap<>();
        map.put("id", r.getId());
        map.put("consumer", Map.of("name", consumerName));
        map.put("product", Map.of("name", productName, "unit", unit));
        map.put("quantity", r.getQuantity() != null ? r.getQuantity().intValue() : 1);
        map.put("frequency", r.getFrequency() != null ? r.getFrequency().name() : "DAILY");
        map.put("nextDeliveryDate", r.getNextOrderDate());
        map.put("status", r.getStatus() != null ? r.getStatus().name() : "ACTIVE");
        return map;
    }
}
