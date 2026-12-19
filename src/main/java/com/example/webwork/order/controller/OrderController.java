package com.example.webwork.order.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.webwork.customer.entity.Customer;
import com.example.webwork.customer.service.CustomerService;
import com.example.webwork.order.entity.OrderStatus;
import com.example.webwork.order.entity.WorkOrder;
import com.example.webwork.order.service.OrderService;
import com.example.webwork.station.service.StationService;
import com.example.webwork.technician.service.TechnicianService;
import com.example.webwork.user.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CustomerService customerService;
    private final StationService stationService;
    private final TechnicianService technicianService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") long page,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String status,
                       Model model) {
        IPage<WorkOrder> result = orderService.page(page, 10, keyword, status);
        model.addAttribute("orders", result.getRecords());
        model.addAttribute("currentPage", result.getCurrent());
        model.addAttribute("totalPages", result.getPages());
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("statusOptions", OrderStatus.values());
        return "order/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER')")
    public String createPage(Model model) {
        model.addAttribute("order", new WorkOrder());
        fillFormData(model);
        return "order/form";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER')")
    public String editPage(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.getDetail(id));
        fillFormData(model);
        return "order/form";
    }

    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER')")
    public String save(@Valid @ModelAttribute("order") WorkOrder order,
                       BindingResult bindingResult,
                       Model model) {
        if (bindingResult.hasErrors()) {
            fillFormData(model);
            return "order/form";
        }
        orderService.save(order, SecurityUtils.currentUserId());
        return "redirect:/orders";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        WorkOrder order = orderService.getDetail(id);
        model.addAttribute("order", order);
        model.addAttribute("logs", orderService.findLogs(id));
        model.addAttribute("nextStatuses", orderService.allowedNextStatuses(id));
        model.addAttribute("technicians", technicianService.findAll());
        return "order/detail";
    }

    @PostMapping("/{id}/transition")
    @PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER', 'TECHNICIAN', 'FINANCE')")
    public String transition(@PathVariable Long id,
                             @RequestParam String targetStatus,
                             @RequestParam(required = false) Long technicianId,
                             @RequestParam(required = false) String content) {
        orderService.transition(id, targetStatus, technicianId, content, SecurityUtils.currentUserId());
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER')")
    public String delete(@PathVariable Long id) {
        orderService.delete(id);
        return "redirect:/orders";
    }

    private void fillFormData(Model model) {
        model.addAttribute("customers", customerService.findAll());
        model.addAttribute("stations", stationService.findAll());
        model.addAttribute("technicians", technicianService.findAll());
        model.addAttribute("warrantyOptions", java.util.List.of(
                new Option("OUT_OF_WARRANTY", "保外"),
                new Option("IN_WARRANTY", "保内")
        ));
    }

    public record Option(String value, String label) {
        public String getValue() {
            return value;
        }

        public String getLabel() {
            return label;
        }
    }
}
