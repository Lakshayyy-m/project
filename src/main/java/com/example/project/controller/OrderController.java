package com.example.project.controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.project.entity.OrderEntity;
import com.example.project.entity.OrderItemEntity;
import com.example.project.entity.ProductEntity;
import com.example.project.entity.UserEntity;
import com.example.project.service.OrderService;
import com.example.project.service.ProductService;
import com.example.project.service.UserService;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class OrderController {

    private final OrderService orderService;
    private final ProductService productService;
    private final UserService userService;

    public OrderController(OrderService orderService, ProductService productService, UserService userService) {
        this.orderService = orderService;
        this.productService = productService;
        this.userService = userService;
    }

    @GetMapping("/order/create")
    public String createOrderForm(Model model) {
        List<ProductEntity> products = productService.findFiltered(null, null, true, "name", "asc", 0, 1000);
        model.addAttribute("products", products);
        return "order-create";
    }

    @PostMapping("/order/create")
    public String placeOrder(@RequestParam Map<String, String> allParams,
                             Principal principal,
                             RedirectAttributes redirectAttributes) {
        UserEntity customer = userService.findByEmail(principal.getName());

        Map<Long, Integer> quantities = new HashMap<>();
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("qty_")) {
                try {
                    long productId = Long.parseLong(entry.getKey().substring(4));
                    int qty = Integer.parseInt(entry.getValue());
                    if (qty > 0) {
                        quantities.put(productId, qty);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }

        try {
            OrderEntity order = orderService.placeOrder(customer, quantities);
            redirectAttributes.addFlashAttribute("success",
                    "Order placed! Order ID: " + order.getId() + ", Total: $" + order.getTotal());
            return "redirect:/orders";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/order/create";
        }
    }

    @GetMapping("/orders")
    public String myOrders(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "5") int size,
                           Principal principal,
                           Model model) {
        UserEntity customer = userService.findByEmail(principal.getName());
        List<OrderEntity> orders = orderService.findByCustomer(customer.getId(), page, size);
        long totalItems = orderService.countByCustomer(customer.getId());
        int totalPages = (int) Math.ceil((double) totalItems / size);

        model.addAttribute("orders", orders);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("size", size);

        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetails(@PathVariable Long id, Principal principal, Model model,
                               RedirectAttributes redirectAttributes, HttpServletResponse response) {
        UserEntity customer = userService.findByEmail(principal.getName());
        OrderEntity order = orderService.findById(id);

        if (order == null) {
            redirectAttributes.addFlashAttribute("error", "Order not found");
            return "redirect:/orders";
        }

        // Customers can only see their own orders
        if (customer.getRole() == com.example.project.entity.Role.CUSTOMER
                && !order.getCustomer().getId().equals(customer.getId())) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return "forbidden";
        }

        List<OrderItemEntity> items = orderService.findItemsByOrderId(id);
        model.addAttribute("order", order);
        model.addAttribute("items", items);
        return "order-details";
    }
}
