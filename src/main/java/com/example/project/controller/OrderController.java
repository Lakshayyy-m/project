package com.example.project.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.project.PageResult;
import com.example.project.entity.OrderEntity;
import com.example.project.entity.OrderItemEntity;
import com.example.project.entity.ProductEntity;
import com.example.project.entity.UserEntity;
import com.example.project.service.OrderService;
import com.example.project.service.ProductService;
import com.example.project.service.UserService;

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

        try {
            OrderEntity order = orderService.placeOrderFromParams(customer, allParams);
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
        PageResult<OrderEntity> result = orderService.findByCustomer(customer.getId(), page, size);

        model.addAttribute("orders", result.getItems());
        model.addAttribute("currentPage", result.getCurrentPage());
        model.addAttribute("totalPages", result.getTotalPages());
        model.addAttribute("size", size);

        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetails(@PathVariable Long id, Principal principal, Model model,
                               RedirectAttributes redirectAttributes) {
        UserEntity customer = userService.findByEmail(principal.getName());
        OrderEntity order = orderService.findByIdForUser(id, customer);

        if (order == null) {
            redirectAttributes.addFlashAttribute("error", "Order not found");
            return "redirect:/orders";
        }

        List<OrderItemEntity> items = orderService.findItemsByOrderId(id);
        model.addAttribute("order", order);
        model.addAttribute("items", items);
        return "order-details";
    }
}
