
package com.cdac.order.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class OrderPageController {

    @GetMapping("/orders/dashboard")
    public String showDashboard() {
        return "order/dashboard";
    }
}
