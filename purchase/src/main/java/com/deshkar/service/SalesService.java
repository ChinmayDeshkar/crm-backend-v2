package com.deshkar.service;

import com.deshkar.dto.AddSaleDto;
import com.deshkar.dto.SaleDetailsDTO;
import com.deshkar.dto.SaleUpdateRequest;
import com.deshkar.dto.TaskDTO;
import com.deshkar.model.Sales;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;

public interface SalesService {

    ResponseEntity<?> addSale(AddSaleDto purchase);

    SaleDetailsDTO getSaleById(long id);

    List<TaskDTO> getSaleByCustId(long id);

    List<TaskDTO> getSaleByCustName(String name);

    List<TaskDTO> getSaleByPhoneNumber(String phoneNumber);

    List<TaskDTO> getTodaySales() ;

    List<TaskDTO> getSalesThisMonth() ;

    List<TaskDTO> getSalesByRange(LocalDateTime start, LocalDateTime end) ;

    List<TaskDTO> getPendingTasks();

    List<TaskDTO> getRecentTasks();

    Sales updateSale(long saleId, SaleUpdateRequest sale);

    List<TaskDTO> getAllTasks();
}
