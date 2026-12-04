package com.deshkar.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Table(name = "tb_sales")
public class Sales {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "num_sales")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "num_customer", nullable = false)
    @JsonBackReference
    private Customer customer;
    @OneToMany(mappedBy = "sales", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseItems> items;
    @Column(name = "amt_price")
    private Double price;
    @Column(name = "num_payment_method")
    private Long paymentMethod;
    @Column(name = "num_payment_status")
    private Long paymentStatus;
    @Column(name = "num_order_status")
    private Long orderStatus;
    @Column(name = "amt_advance")
    private Double advancePaid;
    @Column(name = "amt_balance")
    private Double balance;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    @Column(name = "dte_created")
    private LocalDateTime createdDate = LocalDateTime.now(ZoneId.of("Asia/Kolkata"));
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
    @Column(name = "dte_updated")
    private LocalDateTime updatedDate;
    private String updatedBy;
    @Column(name = "txt_remarks")
    private String remarks;

    @PostPersist
    protected void onUpdated(){ updatedDate = LocalDateTime.now(ZoneId.of("Asia/Kolkata"));}
}