package com.deshkar.controller;

import com.deshkar.dto.AddSaleDto;
import com.deshkar.model.Sales;
import com.deshkar.service.CustomerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Slf4j
//@RestController
@Controller
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public String customers(Model model) {
        model.addAttribute("pageTitle", "Customers");
        return "customers";
    }

    @GetMapping("/check")
    public String checkCustomer(@RequestParam String phoneNumber, RedirectAttributes redirectAttributes) {
        log.debug("Checking customer details for number: " + phoneNumber);
        boolean exists = customerService.customerExists(phoneNumber);

        if (exists) {
            redirectAttributes.addFlashAttribute("customer", customerService.customerDetails(phoneNumber));

            return "redirect:/app/customers";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Customer not found with phone number: " + phoneNumber);
            return "redirect:/app/customers";
        }
    }

    @GetMapping("/test")
    public ResponseEntity<?> test(){
        return ResponseEntity.ok(Map.of("test", "Success"));
    }

    @PostMapping("/purchase")
    public ResponseEntity<Sales> addPurchase(@RequestBody AddSaleDto payload) {
        return ResponseEntity.ok(customerService.addPurchase(payload));
    }
}
