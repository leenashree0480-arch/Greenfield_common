package com.greenfield.community;
import jakarta.persistence.*; import java.time.LocalDate; import java.time.LocalDateTime;
@Entity
public class AmenityBooking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private User resident; private String facility; private LocalDate bookingDate;
 @Enumerated(EnumType.STRING) private BookingStatus status=BookingStatus.PENDING; private LocalDateTime requestedAt=LocalDateTime.now(); private String adminNote;
 public AmenityBooking(){} public AmenityBooking(User u,String f,LocalDate d){resident=u;facility=f;bookingDate=d;}
 public Long getId(){return id;} public User getResident(){return resident;} public String getFacility(){return facility;} public LocalDate getBookingDate(){return bookingDate;}
 public BookingStatus getStatus(){return status;} public void setStatus(BookingStatus s){status=s;} public LocalDateTime getRequestedAt(){return requestedAt;}
 public String getAdminNote(){return adminNote;} public void setAdminNote(String n){adminNote=n;}
}