package com.example.webwork.technician.controller;

import com.example.webwork.station.service.StationService;
import com.example.webwork.technician.entity.Technician;
import com.example.webwork.technician.service.TechnicianService;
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
@RequestMapping("/technicians")
@RequiredArgsConstructor
public class TechnicianController {

    private final TechnicianService technicianService;
    private final StationService stationService;

    @GetMapping
    public String list(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("technicians", technicianService.findAll());
        model.addAttribute("technician", editId == null ? new Technician() : technicianService.getById(editId));
        model.addAttribute("stations", stationService.findAll());
        return "technician/list";
    }

    @PostMapping("/save")
    @PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER')")
    public String save(@Valid @ModelAttribute("technician") Technician technician,
                       BindingResult bindingResult,
                       Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("technicians", technicianService.findAll());
            model.addAttribute("stations", stationService.findAll());
            return "technician/list";
        }
        technicianService.save(technician);
        return "redirect:/technicians";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'DISPATCHER')")
    public String delete(@PathVariable Long id) {
        technicianService.delete(id);
        return "redirect:/technicians";
    }
}
