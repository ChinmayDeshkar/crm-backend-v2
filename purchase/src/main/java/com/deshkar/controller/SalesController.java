package com.deshkar.controller;

import com.deshkar.code.dto.OrderStatusCode;
import com.deshkar.code.dto.PaymentCodes;
import com.deshkar.code.dto.PaymentMethods;
import com.deshkar.dto.AddSaleDto;
import com.deshkar.dto.SaleDetailsDTO;
import com.deshkar.dto.SaleUpdateRequest;
import com.deshkar.dto.TaskDTO;
import com.deshkar.model.Sales;
import com.deshkar.service.NoteService;
import com.deshkar.service.ProductService;
import com.deshkar.service.SalesService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.thymeleaf.model.IModel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Slf4j
//@RestController
@Controller
@RequestMapping("/app/sales")
@AllArgsConstructor
public class SalesController {

    private final SalesService salesService;
    private final NoteService noteService;
    private final ProductService productService;

    @PostMapping("/new")
    public String addPurchase(@ModelAttribute AddSaleDto purchase) {
        log.info(purchase.toString());
        salesService.addSale(purchase);
        return "redirect:/app/sales"; // Redirect to the sales list page
    }

    @GetMapping("/{id}")
    public String getPurchaseById(@PathVariable long id, Model model) {
        SaleDetailsDTO dto = salesService.getSaleById(id);
        log.info("Retrieved sale details for ID {}: {}", id, dto);
        model.addAttribute("sale", dto);
        return "sales/sale-detail"; // Return the view name
//        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public String getAllTasks(@RequestParam(required = false) String searchString, Model model) {
        List<TaskDTO> tasks = salesService.getAllTasks();
        log.info("Retrieved all tasks: {}", tasks.size());
        log.info("Tasks: {}", tasks);
        model.addAttribute("saleForm", new AddSaleDto()); // Add an empty form object for the form
        model.addAttribute("sales", tasks);
        model.addAttribute("products", productService.getActiveProducts());
        model.addAttribute("searchString", searchString);
        model.addAttribute("paymentMethods", PaymentMethods.values());
        model.addAttribute("orderStatus", OrderStatusCode.values());
        return "sales/sales"; // Return the view name
    }

    @GetMapping("/cust-id/{id}")
    public ResponseEntity<List<TaskDTO>> getPurchaseByCustId(@PathVariable long id) {
        List<TaskDTO> dto = salesService.getSaleByCustId(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/cust-name/{name}")
    public ResponseEntity<List<TaskDTO>> getPurchaseByCustName ( @PathVariable String name){
        List<TaskDTO> dto = salesService.getSaleByCustName(name);

        return ResponseEntity.ok(dto);
    }

    @GetMapping("/phone-number/{phoneNumber}")
    public ResponseEntity<List<TaskDTO>> getPurchaseByPhoneNumber(@PathVariable String phoneNumber) {
        List<TaskDTO> dto = salesService.getSaleByPhoneNumber(phoneNumber);
        return ResponseEntity.ok(dto);
    }


    @GetMapping("/today")
    public ResponseEntity<List<TaskDTO>> getTodayPurchases() {
        return ResponseEntity.ok(salesService.getTodaySales());
    }

    @GetMapping("/month")
    public ResponseEntity<List<TaskDTO>> getThisMonthPurchases() {
        return ResponseEntity.ok(salesService.getSalesThisMonth());
    }

    @GetMapping("/range")
    public ResponseEntity<List<TaskDTO>> getPurchasesByRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        return ResponseEntity.ok(salesService.getSalesByRange(start, end));
    }

    @GetMapping("/pending-tasks")
    public ResponseEntity<?> getPendingTasks() {
        List<TaskDTO> pendingTasks = salesService.getPendingTasks();
        return ResponseEntity.ok(pendingTasks);
    }

    @GetMapping("/recent-tasks")
    public List<TaskDTO> getRecentTasks() {
        return salesService.getRecentTasks();
    }

    @PostMapping("/{id}/edit")
    public String updatePurchase(@PathVariable long id, @ModelAttribute SaleUpdateRequest purchase){
        log.info(String.valueOf(purchase));
        salesService.updateSale(id, purchase);

        return "redirect:/app/sales/sale-detail"; // Return the view name after updating
//        return null;
    }

    @GetMapping("/{id}/edit")
    public String editPurchaseUI(@PathVariable long id, Model model){
        SaleDetailsDTO sale = salesService.getSaleById(id);

        model.addAttribute("saleForm", sale);
        model.addAttribute("products", productService.getActiveProducts());
        model.addAttribute("paymentMethods", PaymentMethods.values());
        model.addAttribute("orderStatuses", OrderStatusCode.values());
        return "/sales/sale-edit"; // Return the view name after updating
//        return null;
    }

    @GetMapping("/notes/{id}")
    public ResponseEntity<?> getNotes(@PathVariable long id){
        noteService.getNotes(id);
        return ResponseEntity.ok(noteService.getNotes(id));
    }
}
