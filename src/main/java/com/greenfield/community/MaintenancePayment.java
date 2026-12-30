package com.greenfield.community;
import jakarta.persistence.*; import java.time.LocalDate;
@Entity
public class MaintenancePayment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private User resident;
 private String month; private double baseAmount, lateFee, totalAmount;
 private LocalDate dueDate, paidDate; @Column(unique=true) private String receiptNo;
 @Enumerated(EnumType.STRING) private PaymentStatus status;
 public MaintenancePayment(){}
 public MaintenancePayment(User u,String m,double base,double late,LocalDate due,LocalDate paid,String receipt){resident=u;month=m;baseAmount=base;lateFee=late;totalAmount=base+late;dueDate=due;paidDate=paid;receiptNo=receipt;status=PaymentStatus.PAID;}
 public Long getId(){return id;} public User getResident(){return resident;} public String getMonth(){return month;} public double getBaseAmount(){return baseAmount;}
 public double getLateFee(){return lateFee;} public double getTotalAmount(){return totalAmount;} public LocalDate getDueDate(){return dueDate;} public LocalDate getPaidDate(){return paidDate;}
 public String getReceiptNo(){return receiptNo;} public PaymentStatus getStatus(){return status;}
}