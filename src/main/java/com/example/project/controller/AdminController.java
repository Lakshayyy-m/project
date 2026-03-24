package com.example.project.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.project.entity.OrderEntity;
import com.example.project.entity.OrderItemEntity;
import com.example.project.entity.OrderStatus;
import com.example.project.entity.ProductEntity;
import com.example.project.service.CategoryService;
import com.example.project.service.OrderService;
import com.example.project.service.ProductService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CategoryService categoryService;
    private final ProductService productService;
    private final OrderService orderService;

    public AdminController(CategoryService categoryService, ProductService productService,
                           OrderService orderService) {
        this.categoryService = categoryService;
        this.productService = productService;
        this.orderService = orderService;
    }

    // ---- Dashboard ----
    @GetMapping("")
    public String dashboard(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("products", productService.findAll());
        return "admin-dashboard";
    }

    // ---- Category management ----
    @PostMapping("/categories")
    public String createCategory(@RequestParam String name, RedirectAttributes redirectAttributes) {
        categoryService.create(name);
        redirectAttributes.addFlashAttribute("success", "Category created");
        return "redirect:/admin";
    }

    // ---- Product management ----
    @GetMapping("/products/create")
    public String createProductForm(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin-product-form";
    }

    @PostMapping("/products/create")
    public String createProduct(@RequestParam String name,
                                @RequestParam String description,
                                @RequestParam BigDecimal price,
                                @RequestParam int stockQty,
                                @RequestParam Long categoryId,
                                RedirectAttributes redirectAttributes) {
        try {
            productService.create(name, description, price, stockQty, categoryId);
            redirectAttributes.addFlashAttribute("success", "Product created");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @GetMapping("/products/{id}/edit")
    public String editProductForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        ProductEntity product = productService.findById(id);
        if (product == null) {
            redirectAttributes.addFlashAttribute("error", "Product not found");
            return "redirect:/admin";
        }
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.findAll());
        return "admin-product-form";
    }

    @PostMapping("/products/{id}/edit")
    public String editProduct(@PathVariable Long id,
                              @RequestParam String name,
                              @RequestParam String description,
                              @RequestParam BigDecimal price,
                              @RequestParam int stockQty,
                              @RequestParam Long categoryId,
                              RedirectAttributes redirectAttributes) {
        try {
            productService.update(id, name, description, price, stockQty, categoryId);
            redirectAttributes.addFlashAttribute("success", "Product updated");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/products/{id}/deactivate")
    public String deactivateProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deactivate(id);
            redirectAttributes.addFlashAttribute("success", "Product deactivated");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin";
    }

    // ---- Order management ----
    @GetMapping("/orders")
    public String allOrders(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "5") int size,
                            Model model) {
        List<OrderEntity> orders = orderService.findAllPaged(page, size);
        long totalItems = orderService.countAll();
        int totalPages = (int) Math.ceil((double) totalItems / size);

        model.addAttribute("orders", orders);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("size", size);
        model.addAttribute("statuses", OrderStatus.values());

        return "admin-orders";
    }

    @GetMapping("/orders/{id}")
    public String adminOrderDetails(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        OrderEntity order = orderService.findById(id);
        if (order == null) {
            redirectAttributes.addFlashAttribute("error", "Order not found");
            return "redirect:/admin/orders";
        }
        List<OrderItemEntity> items = orderService.findItemsByOrderId(id);
        model.addAttribute("order", order);
        model.addAttribute("items", items);
        model.addAttribute("statuses", OrderStatus.values());
        return "admin-order-details";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam String status,
                                    RedirectAttributes redirectAttributes) {
        try {
            orderService.updateStatus(id, OrderStatus.valueOf(status));
            redirectAttributes.addFlashAttribute("success", "Order status updated");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders/" + id;
    }
}
