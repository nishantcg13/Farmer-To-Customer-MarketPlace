package com.cdac.controller;

import com.cdac.cart.dto.CartItemResponse;
import com.cdac.cart.dto.CartResponse;
import com.cdac.cart.service.CartService;
import com.cdac.dto.OrderDtos.FarmerOrderResponse;
import com.cdac.dto.OrderDtos.OrderResponse;
import com.cdac.dto.OrderDtos.PlaceOrderRequest;
import com.cdac.dto.OrderDtos.TrackingResponse;
import com.cdac.dto.OrderDtos.UpdateStatusRequest;
import com.cdac.entity.Order;
import com.cdac.entity.User;
import com.cdac.repository.OrderRepository;
import com.cdac.repository.UserRepository;
import com.cdac.serviceImpl.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CartService cartService;

    public OrderController(
            OrderService orderService,
            OrderRepository orderRepository,
            UserRepository userRepository,
            CartService cartService) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.cartService = cartService;
    }

    // ==================== THYMELEAF ORDER & CHECKOUT PAGES ====================

    @GetMapping("/consumer/orders")
    @Transactional(readOnly = true)
    public String consumerOrdersPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        List<Map<String, Object>> list = orderRepository.findByConsumerIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toOrderMap)
                .toList();
        model.addAttribute("orders", list);
        return "consumer/orders";
    }

    @GetMapping("/consumer/orders/{id}")
    @Transactional(readOnly = true)
    public String consumerOrderDetailsPage(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Order order = orderRepository.findById(id).orElseThrow();
        model.addAttribute("order", toOrderMap(order));
        return "consumer/order-details";
    }

    @GetMapping("/farmer/orders")
    @Transactional(readOnly = true)
    public String farmerOrdersPage(HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        List<Map<String, Object>> list = orderRepository.findAll().stream()
                .map(this::toOrderMap)
                .toList();
        model.addAttribute("orders", list);
        return "farmer/manage-orders";
    }

    @GetMapping("/farmer/orders/{id}")
    @Transactional(readOnly = true)
    public String farmerOrderDetailsPage(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Order order = orderRepository.findById(id).orElseThrow();
        model.addAttribute("order", toOrderMap(order));
        return "consumer/order-details";
    }

    @PostMapping("/farmer/orders/{id}/status")
    public String updateOrderStatusPage(@PathVariable Long id,
                                        @RequestParam Order.OrderStatus status,
                                        HttpSession session,
                                        RedirectAttributes ra) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Order order = orderRepository.findById(id).orElseThrow();
        order.setOrderStatus(status);
        orderRepository.save(order);
        ra.addFlashAttribute("successMessage", "Order #" + id + " status updated to " + status);
        return "redirect:/farmer/orders";
    }

    @GetMapping("/orders/checkout")
    public String checkoutPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        CartResponse cart = cartService.getCart(userId);
        List<Map<String, Object>> items = cart.getItems().stream()
                .map(i -> {
                    Map<String, Object> prodMap = Map.of("name", i.getProductName());
                    Map<String, Object> row = new HashMap<>();
                    row.put("product", prodMap);
                    row.put("quantity", i.getQuantity().intValue());
                    row.put("lineTotal", i.getSubtotal());
                    return row;
                })
                .toList();

        User user = userRepository.findById(userId).orElseThrow();
        Map<String, Object> form = new HashMap<>();
        form.put("fullName", user.getName());
        form.put("phone", user.getMobileNumber());
        form.put("address", "");
        form.put("city", "");
        form.put("state", "");
        form.put("pincode", "");

        model.addAttribute("checkoutRequest", form);
        model.addAttribute("cartItems", items);
        model.addAttribute("cartCount", cart.getTotalItems());
        model.addAttribute("itemsTotal", cart.getTotalAmount());
        model.addAttribute("deliveryCharge", BigDecimal.ZERO);
        model.addAttribute("grandTotal", cart.getTotalAmount());
        return "orders/checkout";
    }

    @PostMapping("/orders/checkout")
    @Transactional
    public String placeCheckout(@RequestParam String fullName,
                                @RequestParam String phone,
                                @RequestParam String address,
                                @RequestParam String city,
                                @RequestParam String state,
                                @RequestParam String pincode,
                                HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        CartResponse cart = cartService.getCart(userId);
        String addressSnapshot = fullName + ", " + address + ", " + city + ", " + state + " - " + pincode + " (" + phone + ")";

        Order order = Order.create(userId, Order.DeliveryType.HOME_DELIVERY, Order.PaymentMethod.COD, addressSnapshot);
        for (CartItemResponse item : cart.getItems()) {
            order.addItem(item.getProductId(), 1L, item.getProductName(), item.getQuantity(), item.getPrice());
        }
        order.applyTotals(BigDecimal.ZERO);
        Order saved = orderRepository.save(order);
        return "redirect:/orders/payment/" + saved.getId();
    }

    @GetMapping("/orders/payment/{id}")
    @Transactional(readOnly = true)
    public String paymentPage(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Order order = orderRepository.findById(id).orElseThrow();
        model.addAttribute("order", toOrderMap(order));
        return "orders/payment";
    }

    @PostMapping("/orders/payment/{id}/confirm")
    @Transactional
    public String confirmPayment(@PathVariable Long id,
                                 @RequestParam String paymentMethod,
                                 HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        Order order = orderRepository.findById(id).orElseThrow();
        order.setPaymentStatus("COD".equalsIgnoreCase(paymentMethod)
                ? Order.PaymentStatus.PENDING
                : Order.PaymentStatus.SUCCESS);
        order.setOrderStatus(Order.OrderStatus.CONFIRMED);
        orderRepository.save(order);
        cartService.clearCart(userId);
        return "redirect:/orders/payment-success/" + id;
    }

    @GetMapping("/orders/payment-success/{id}")
    @Transactional(readOnly = true)
    public String paymentSuccess(@PathVariable Long id, HttpSession session, Model model) {
        if (session.getAttribute("userId") == null) return "redirect:/login";
        Order order = orderRepository.findById(id).orElseThrow();
        model.addAttribute("order", toOrderMap(order));
        return "orders/payment-success";
    }

    private Map<String, Object> toOrderMap(Order o) {
        String customerName = userRepository.findById(o.getConsumerId()).map(User::getName).orElse("Customer");
        List<Map<String, Object>> items = o.getItems().stream()
                .map(i -> {
                    Map<String, Object> row = new HashMap<>();
                    row.put("product", Map.of("name", i.getProductName()));
                    row.put("priceAtPurchase", i.getPriceAtPurchase());
                    row.put("quantity", i.getQuantity().intValue());
                    row.put("lineTotal", i.getSubtotal());
                    return row;
                })
                .toList();

        Map<String, Object> map = new HashMap<>();
        map.put("id", o.getId());
        map.put("fullName", customerName);
        map.put("customerName", customerName);
        map.put("orderDate", o.getCreatedAt());
        map.put("totalAmount", o.getFinalAmount() != null ? o.getFinalAmount() : BigDecimal.ZERO);
        map.put("orderStatus", o.getOrderStatus());
        map.put("paymentStatus", o.getPaymentStatus() != null ? o.getPaymentStatus().name() : "PENDING");
        map.put("address", o.getDeliveryAddressSnapshot());
        map.put("city", "");
        map.put("state", "");
        map.put("pincode", "");
        map.put("phone", "");
        map.put("items", items);
        return map;
    }
}
