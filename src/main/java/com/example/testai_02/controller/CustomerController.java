package com.example.testai_02.controller;

import com.example.testai_02.entity.Customer;
import com.example.testai_02.entity.Gender;
import com.example.testai_02.service.CustomerService;
import com.example.testai_02.service.DuplicateContactException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("customers", customerService.findAll());
        return "customers/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("customer", new Customer());
        model.addAttribute("genders", Gender.values());
        model.addAttribute("isEdit", false);
        return "customers/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("customer") Customer customer,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            try {
                customerService.save(customer);
                redirectAttributes.addFlashAttribute("successMessage", "Thêm khách hàng thành công!");
                return "redirect:/customers";
            } catch (DuplicateContactException ex) {
                bindingResult.rejectValue(ex.getField(), "duplicate", ex.getMessage());
            }
        }
        model.addAttribute("genders", Gender.values());
        model.addAttribute("isEdit", false);
        return "customers/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return customerService.findById(id)
                .map(customer -> {
                    model.addAttribute("customer", customer);
                    model.addAttribute("genders", Gender.values());
                    model.addAttribute("isEdit", true);
                    return "customers/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy khách hàng");
                    return "redirect:/customers";
                });
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("customer") Customer customer,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        customer.setId(id);

        if (!bindingResult.hasErrors()) {
            try {
                customerService.save(customer);
                redirectAttributes.addFlashAttribute("successMessage", "Cập nhật khách hàng thành công!");
                return "redirect:/customers";
            } catch (DuplicateContactException ex) {
                bindingResult.rejectValue(ex.getField(), "duplicate", ex.getMessage());
            }
        }
        model.addAttribute("genders", Gender.values());
        model.addAttribute("isEdit", true);
        return "customers/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (customerService.findById(id).isPresent()) {
            customerService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa khách hàng thành công!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy khách hàng");
        }
        return "redirect:/customers";
    }
}
