package com.greenfield.community;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity
public class Complaint {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private User resident;
 @ManyToOne private User assignedStaff;
 private String category;
 @Column(length=2000) private String message;
 @Enumerated(EnumType.STRING) private ComplaintStatus status=ComplaintStatus.OPEN;
 @Enumerated(EnumType.STRING) private Priority priority=Priority.MEDIUM;
 private LocalDateTime createdAt=LocalDateTime.now();
 private LocalDateTime resolvedAt;
 public Complaint() {}
 public Complaint(User r,String c,String m,Priority p){resident=r;category=c;message=m;priority=p;}
 public Long getId(){return id;} public User getResident(){return resident;} public User getAssignedStaff(){return assignedStaff;} public void setAssignedStaff(User u){assignedStaff=u;}
 public String getCategory(){return category;} public String getMessage(){return message;} public ComplaintStatus getStatus(){return status;} public void setStatus(ComplaintStatus s){status=s;}
 public Priority getPriority(){return priority;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getResolvedAt(){return resolvedAt;} public void setResolvedAt(LocalDateTime t){resolvedAt=t;}
}