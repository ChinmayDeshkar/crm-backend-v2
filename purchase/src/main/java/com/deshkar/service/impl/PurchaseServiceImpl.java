package com.deshkar.service.impl;

import com.deshkar.code.dto.OrderStatusCode;
import com.deshkar.code.dto.PaymentCodes;
import com.deshkar.code.entity.CodeType;
import com.deshkar.code.service.CodeService;
import com.deshkar.dto.*;
import com.deshkar.exceptions.PaymentException;
import com.deshkar.exceptions.ResourceNotFoundException;
import com.deshkar.model.*;
import com.deshkar.repo.SalesRepo;
import com.deshkar.repo.CustomerRepo;
import com.deshkar.service.InvoiceService;
import com.deshkar.service.NoteService;
import com.deshkar.service.PaymentService;
import com.deshkar.service.PurchaseService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {

    private final CustomerRepo customerRepo;
    private final SalesRepo purchaseRepo;
    private final NoteService noteService;
    private final InvoiceService invoiceService;
    private final PaymentService paymentService;
    private final CodeService codeService;


    @Override
    public ResponseEntity<?> addPurchase(AddPurchaseDto dto) {

        Sales purchase = new Sales();
        log.info(String.valueOf(purchase));
        Customer customer = customerRepo.findByPhoneNumber(dto.getPhoneNumber())
                .orElseGet(() ->{
                    Customer newCustomer = new Customer();
                    newCustomer.setCustomerName(dto.getCustomerName());
                    newCustomer.setEmail(dto.getEmail());
                    newCustomer.setPhoneNumber(dto.getPhoneNumber());
                    newCustomer.setAddress(dto.getAddress());
                    newCustomer.setCreatedDate(LocalDateTime.now(ZoneId.of("Asia/Kolkata")));
                    newCustomer.setPurchaseCount(1L);
                    return customerRepo.save(newCustomer);
                });
        purchase.setCustomer(customer);
        // 2. Calculate balance & payment status
        if(dto.getAdvancePaid() < 0 || dto.getAdvancePaid() > dto.getPrice())
            throw new PaymentException("Advance amount is invalid");

        if(dto.getAdvancePaid() < dto.getPrice()){
            Double balance = dto.getPrice() - dto.getAdvancePaid();
            purchase.setBalance(balance);
            purchase.setAdvancePaid(dto.getAdvancePaid());
            if(balance > 0)
                purchase.setPaymentStatus(codeService.getCode(PaymentCodes.PENDING, CodeType.PAYMENT_STATUS).getId());
        } else {
            purchase.setBalance(0d);
            purchase.setAdvancePaid(dto.getAdvancePaid());
            purchase.setPaymentStatus(codeService.getCode(PaymentCodes.PAID, CodeType.PAYMENT_STATUS).getId());
        }

        purchase.setOrderStatus(codeService.getCode(OrderStatusCode.CREATED, CodeType.ORDER_STATUS).getId());

        // 3. Process items (IMPORTANT)
        if(dto.getItems() != null){
            Double total = 0D;
            List<PurchaseItems> add = new ArrayList<>();
            for (PurchaseItemDto purchaseItem: dto.getItems()){
                log.info("Processing item: " + purchaseItem);
                PurchaseItems items = new PurchaseItems();
                items.setProduct(purchaseItem.getProduct());
                items.setItemPrice(purchaseItem.getItemPrice());
                items.setQuantity(purchaseItem.getQuantity());
                items.setTotal(items.getItemPrice() * items.getQuantity());
                items.setSales(purchase);

                add.add(items);
                total += items.getTotal();
            }
            purchase.setItems(add);
            purchase.setPrice(total);
        }
        purchase.setPaymentMethod(codeService.getCode(dto.getPaymentMethod(), CodeType.PAYMENT_METHOD).getId());
        purchase.setRemarks(dto.getRemarks());
        log.info("Purchase to be added: " + purchase);
        purchase.setCreatedDate(LocalDateTime.now());
        Sales savedPurchase = purchaseRepo.save(purchase);
        customer.setPurchaseCount(customer.getPurchaseCount() + 1);
        customerRepo.save(customer);
        log.info("Purchased added. Now adding in history");
        noteService.addUpdateNote(savedPurchase, "Job created");

        paymentService.addPayment(purchase.getId(), purchase.getAdvancePaid(), purchase.getPaymentMethod());
        return ResponseEntity.ok(
                Map.of("message", "Purchase added successfully",
                        "customerId", customer.getId(),
                        "purchaseId", savedPurchase.getId())
        );

    }

    @Override
    public PurchaseDetailsDTO getPurchaseById(long id) {

        log.debug("Getting Purchase details for id = " + id);
        Sales purchase = purchaseRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Error while getting purchase with id, " + id));

        PurchaseDetailsDTO purchaseDetailsDTO = new PurchaseDetailsDTO(
                purchase.getId(),
                purchase.getCustomer(),
                purchase.getPrice(),
                codeService.getCode(purchase.getPaymentMethod()).getCode(),
                codeService.getCode(purchase.getPaymentStatus()).getCode(),
                codeService.getCode(purchase.getOrderStatus()).getCode(),
                purchase.getAdvancePaid(),
                purchase.getBalance(),
                purchase.getCreatedDate(),
                purchase.getUpdatedDate(),
                purchase.getUpdatedBy(),
                purchase.getRemarks(),
                purchase.getItems()
        );

        return purchaseDetailsDTO;
    }

    @Override
    public List<TaskDTO> getPurchaseByCustId(long id) {

        List<Sales> purchases = purchaseRepo.findByCustomerId(id);
        if(purchases.isEmpty())
            throw new ResourceNotFoundException("No purchase with customer id: "+ id);

        List<TaskDTO> tasks = new ArrayList<>(List.of());
        for(Sales purchase: purchases){
            TaskDTO task = new TaskDTO();
            task.setPurchaseId(purchase.getId());
            task.setCustomerName(purchase.getCustomer().getCustomerName());
            task.setPhoneNumber(purchase.getCustomer().getPhoneNumber());
            task.setPrice(purchase.getPrice());
            task.setBalance(purchase.getBalance());
            task.setPaymentStatus(purchase.getPaymentStatus());
            task.setOrderStatus(purchase.getOrderStatus());
            task.setRemark(purchase.getRemarks());
            task.setDte_created(purchase.getCreatedDate());
            tasks.add(task);
        }

        return tasks;
    }

    @Override
    public List<TaskDTO> getPurchaseByCustName(String name) {
        log.info("Customer name: " + name);
        List<Sales> purchases = purchaseRepo.findByCustomerName(name);
        if(purchases.isEmpty())
            throw new ResourceNotFoundException("No purchase with customer name: "+ name);

        List<TaskDTO> tasks = new ArrayList<>(List.of());
        for(Sales purchase: purchases){
            TaskDTO task = new TaskDTO();
            task.setPurchaseId(purchase.getId());
            task.setCustomerName(purchase.getCustomer().getCustomerName());
            task.setPhoneNumber(purchase.getCustomer().getPhoneNumber());
            task.setPrice(purchase.getPrice());
            task.setBalance(purchase.getBalance());
            task.setPaymentStatus(purchase.getPaymentStatus());
            task.setOrderStatus(purchase.getOrderStatus());
            task.setRemark(purchase.getRemarks());
            task.setDte_created(purchase.getCreatedDate());
            tasks.add(task);
        }

        return tasks;
    }

    @Override
    public List<TaskDTO> getPurchaseByPhoneNumber(String phoneNumber) {
        Customer customer = customerRepo.findByPhoneNumber(phoneNumber).orElseThrow(() -> new ResourceNotFoundException("Purchase not found with phone number " + phoneNumber));
        return getPurchaseByCustId(customer.getId());
    }

    private List<TaskDTO> mapToDTO(List<Sales> purchases) {
        List<TaskDTO> tasks = new ArrayList<>(List.of());
        for(Sales purchase: purchases){
            TaskDTO task = new TaskDTO();
            task.setPurchaseId(purchase.getId());
            task.setCustomerName(purchase.getCustomer().getCustomerName());
            task.setPhoneNumber(purchase.getCustomer().getPhoneNumber());
            task.setPrice(purchase.getPrice());
            task.setBalance(purchase.getBalance());
            task.setPaymentStatus(purchase.getPaymentStatus());
            task.setOrderStatus(purchase.getOrderStatus());
            task.setRemark(purchase.getRemarks());
            task.setDte_created(purchase.getCreatedDate());
            tasks.add(task);
        }
        return tasks;
    }

    @Override
    public List<TaskDTO> getTodayPurchases() {

        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

        log.info("Fetching purchases between {} and {}", startOfDay, endOfDay);
        List<Sales> purchases = purchaseRepo.findByCreatedDateBetween(startOfDay, endOfDay);

        return mapToDTO(purchases);
    }

    @Override
    public List<TaskDTO> getPurchasesThisMonth() {
        List<Sales> purchases = purchaseRepo.findPurchasesThisMonth();
        return mapToDTO(purchases);
    }

    @Override
    public List<TaskDTO> getPurchasesByRange(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Fetching purchases from {} to {}", startDate, endDate);
        List<Sales> purchases = purchaseRepo.findByCreatedDateBetween(startDate, endDate);
        return mapToDTO(purchases);
    }


    @Override
    public List<TaskDTO> getPendingTasks() {
        List<Sales> purchases = purchaseRepo.findPendingTasks(getClosedStatus());
        List<TaskDTO> tasks = new ArrayList<>(List.of());
        for(Sales purchase: purchases){
            TaskDTO task = new TaskDTO();
            task.setPurchaseId(purchase.getId());
            task.setCustomerName(purchase.getCustomer().getCustomerName());
            task.setPhoneNumber(purchase.getCustomer().getPhoneNumber());
            task.setPrice(purchase.getPrice());
            task.setBalance(purchase.getBalance());
            task.setPaymentStatus(purchase.getPaymentStatus());
            task.setOrderStatus(purchase.getOrderStatus());
            task.setRemark(purchase.getRemarks());
            task.setDte_created(purchase.getCreatedDate());
            task.setDte_updated(purchase.getUpdatedDate());
            tasks.add(task);
        }
        return tasks;
    }

    @Override
    public List<TaskDTO> getRecentTasks() {

        List<Long> statuses = getClosedStatus();

        LocalDateTime fromDate = LocalDateTime.now(ZoneId.of("Asia/Kolkata")).minusDays(2);

        List<Sales> purchases = purchaseRepo.findRecentCompletedOrders(statuses, fromDate);
        List<TaskDTO> tasks = new ArrayList<>(List.of());
        for(Sales purchase: purchases){
            TaskDTO task = new TaskDTO();
            task.setPurchaseId(purchase.getId());
            task.setCustomerName(purchase.getCustomer().getCustomerName());
            task.setPhoneNumber(purchase.getCustomer().getPhoneNumber());
            task.setPrice(purchase.getPrice());
            task.setBalance(purchase.getBalance());
            task.setPaymentStatus(purchase.getPaymentStatus());
            task.setOrderStatus(purchase.getOrderStatus());
            task.setRemark(purchase.getRemarks());
            task.setDte_created(purchase.getCreatedDate());
            task.setDte_updated(purchase.getUpdatedDate());
            tasks.add(task);
        }
        return tasks;
//        return purchaseRepo.findRecentCompletedOrders(statuses, fromDate);
    }

    @Override
    public Sales updatePurchase(long purchaseId, PurchaseUpdateRequest newPurchase) {

        log.info("Updating Purchase for id = " + purchaseId + ", Purchase = " + newPurchase);
        Sales oldPurchase = purchaseRepo.findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("PurchaseId not found: " + purchaseId));

        List<String> notes = addNotes(newPurchase, oldPurchase);

        if (newPurchase.getCustomerUpdated() != null && newPurchase.getCustomerUpdated()) {
            Customer existingCustomer = oldPurchase.getCustomer();
            Customer updatedData = newPurchase.getCustomer();
            if (updatedData != null && existingCustomer != null) {
                existingCustomer.setCustomerName(updatedData.getCustomerName());
                existingCustomer.setPhoneNumber(updatedData.getPhoneNumber());
                existingCustomer.setAddress(updatedData.getAddress());
                existingCustomer.setEmail(updatedData.getEmail());
            }
        }

        double newAdvancePaid = newPurchase.getAdvancePaid() == null ? oldPurchase.getAdvancePaid() : newPurchase.getAdvancePaid();
        if (newAdvancePaid < 0) {
            throw new PaymentException("Advance amount cannot be negative");
        }

        List<PurchaseItems> incomingItems = newPurchase.getItems() == null ? new ArrayList<>() : newPurchase.getItems();
        if (oldPurchase.getItems() == null) {
            oldPurchase.setItems(new ArrayList<>());
        }
        oldPurchase.getItems().clear();

        double computedTotal = 0D;
        for (PurchaseItems item : incomingItems) {
            if (item == null) continue;
            item.setItemId(null);
            item.setSales(oldPurchase);
            if (item.getQuantity() == null) item.setQuantity(0);
            if (item.getItemPrice() == null) item.setItemPrice(0D);
            if (item.getTotal() == null) {
                item.setTotal(item.getItemPrice() * item.getQuantity());
            }
            computedTotal += item.getTotal();
            oldPurchase.getItems().add(item);
        }

        oldPurchase.setPrice(computedTotal);
        oldPurchase.setPaymentMethod(codeService.getCode(newPurchase.getPaymentMethod(), CodeType.PAYMENT_METHOD).getId());
        oldPurchase.setAdvancePaid(newAdvancePaid);
        oldPurchase.setBalance(Math.max(0D, computedTotal - newAdvancePaid));

        if (newPurchase.getPaymentStatus() != null && !newPurchase.getPaymentStatus().isBlank()) {
            oldPurchase.setPaymentStatus(codeService.getCode(newPurchase.getPaymentStatus(), CodeType.PAYMENT_STATUS).getId());
        } else {
            oldPurchase.setPaymentStatus(codeService.getCode(oldPurchase.getBalance() > 0 ? PaymentCodes.PENDING : PaymentCodes.PAID, CodeType.PAYMENT_STATUS).getId());
        }

        if (newPurchase.getOrderStatus() != null && !newPurchase.getOrderStatus().isBlank()) {
            oldPurchase.setOrderStatus(codeService.getCode(newPurchase.getOrderStatus(), CodeType.ORDER_STATUS).getId());
        }
        oldPurchase.setRemarks(newPurchase.getRemarks());
        oldPurchase.setUpdatedBy(newPurchase.getUpdatedBy());
        oldPurchase.setUpdatedDate(LocalDateTime.now(ZoneId.of("Asia/Kolkata")));

        double amountDelta = newAdvancePaid - oldPurchase.getAdvancePaid();
        Sales saved = purchaseRepo.save(oldPurchase);
        if (amountDelta > 0) {
            paymentService.addPayment(saved.getId(), amountDelta, saved.getPaymentMethod());
        }

        for (String n : notes) {
            noteService.addUpdateNote(saved, n);
        }

        return saved;
    }

    @Override
    public List<TaskDTO> getAllTasks() {
        List<Sales> sales = purchaseRepo.findRecentTasksByOrderByCreatedDateDesc();
        return sales.stream().map(this::convertToTaskDTO).collect(Collectors.toList());
    }

    private TaskDTO convertToTaskDTO(Sales purchase) {

            TaskDTO task = new TaskDTO();
            task.setPurchaseId(purchase.getId());
            task.setCustomerName(purchase.getCustomer().getCustomerName());
            task.setPhoneNumber(purchase.getCustomer().getPhoneNumber());
            task.setPrice(purchase.getPrice());
            task.setBalance(purchase.getBalance());
            task.setPaymentStatus(purchase.getPaymentStatus());
            task.setOrderStatus(purchase.getOrderStatus());
            task.setRemark(purchase.getRemarks());
            task.setDte_created(purchase.getCreatedDate());
            task.setDte_updated(purchase.getUpdatedDate());

        return task;
    }

    List<String> addNotes(PurchaseUpdateRequest newPurchase, Sales oldPurchase){
        List<String> notes = new ArrayList<>();

        // --- CHECK CHANGES ---
        if (!Objects.equals(oldPurchase.getOrderStatus(), newPurchase.getOrderStatus())) {

            notes.add("Order status updated | "
                    + oldPurchase.getOrderStatus() + " → " + newPurchase.getOrderStatus());
        }

        if (!Objects.equals(oldPurchase.getPaymentStatus(), newPurchase.getPaymentStatus())) {
            notes.add("Payment status updated | "
                    + oldPurchase.getPaymentStatus() + " → " + newPurchase.getPaymentStatus());
        }

        if (!Objects.equals(oldPurchase.getAdvancePaid(), newPurchase.getAdvancePaid())) {
            notes.add("Advance updated | "
                    + oldPurchase.getAdvancePaid() + " → " + newPurchase.getAdvancePaid());
        }

        if (!Objects.equals(oldPurchase.getRemarks(), newPurchase.getRemarks())) {
            notes.add("Remarks updated");
        }

        return notes;
    }

    Payment addPayment(long purchaseId, double amount, String paymentType){
        return null;
    }


    // ---------- Private Helper Methods ------------ //
//    private Sales createPurchaseModel(PurchaseDetailsDTO dto){
//        Sales purchase = new Sales();
//        purchase.setId(dto.getPurchaseId());
//        purchase.setCustomer(dto.getCustomer());
//        purchase.setPrice(dto.getPrice());
//        purchase.setPaymentMethod(dto.getPaymentMethod());
//        purchase.setPaymentStatus(dto.getPaymentStatus());
//        purchase.setOrderStatus(dto.getOrderStatus());
//        purchase.setAdvancePaid(dto.getAdvancePaid());
//        purchase.setBalance(dto.getBalance());
//        purchase.setCreatedDate(dto.getCreatedDate());
//        purchase.setUpdatedDate(dto.getUpdatedDate());
//        purchase.setUpdatedBy(dto.getUpdatedBy());
//        purchase.setRemarks(dto.getRemarks());
//        purchase.setItems(dto.getItems());
//
//        return purchase;
//    }

    private Long updatePaymentStatusIfRequired(Sales oldPurchase, PurchaseUpdateRequest newPurchase){
        if(newPurchase.getBalance() < 0)
            throw new PaymentException("Issue with Payment Status update, balance is less than 0");
        if(newPurchase.getBalance() != 0)
            return codeService.getCode(PaymentCodes.PENDING, CodeType.PAYMENT_STATUS).getId();
        if(Objects.equals(newPurchase.getAdvancePaid(), newPurchase.getPrice()))
            return codeService.getCode(PaymentCodes.PAID, CodeType.PAYMENT_STATUS).getId();

        throw new PaymentException("Error while updating payment status");
    }

    List <Long> getClosedStatus(){
        return List.of(codeService.getCode(OrderStatusCode.CANCELLED, CodeType.ORDER_STATUS).getId(),
                codeService.getCode(OrderStatusCode.CANCELLED, CodeType.ORDER_STATUS).getId(),
                codeService.getCode(OrderStatusCode.CANCELLED, CodeType.ORDER_STATUS).getId());
    }
}
