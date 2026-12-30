package com.greenfield.community;
import jakarta.persistence.*; import java.time.LocalDate; import java.time.LocalDateTime;
@Entity
public class VisitorPass {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(unique=true,nullable=false) private String passCode;
 @ManyToOne(optional=false) private User resident;
 private String visitorName; private String mobile; private String purpose; private String vehicleNumber;
 private LocalDate validDate; @Enumerated(EnumType.STRING) private VisitorStatus status=VisitorStatus.PENDING;
 @Enumerated(EnumType.STRING) private VisitorSource source=VisitorSource.RESIDENT_PREBOOKED;
 private LocalDateTime createdAt=LocalDateTime.now(), checkedInAt, checkedOutAt;
 public VisitorPass(){}
 public VisitorPass(String code,User r,String n,String m,String p,String v,LocalDate d){passCode=code;resident=r;visitorName=n;mobile=m;purpose=p;vehicleNumber=v;validDate=d;}
 public Long getId(){return id;} public String getPassCode(){return passCode;} public User getResident(){return resident;}
 public String getVisitorName(){return visitorName;} public String getMobile(){return mobile;} public String getPurpose(){return purpose;} public String getVehicleNumber(){return vehicleNumber;}
 public LocalDate getValidDate(){return validDate;} public VisitorSource getSource(){return source;} public void setSource(VisitorSource s){source=s;} public VisitorStatus getStatus(){return status;} public void setStatus(VisitorStatus s){status=s;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getCheckedInAt(){return checkedInAt;} public void setCheckedInAt(LocalDateTime t){checkedInAt=t;}
 public LocalDateTime getCheckedOutAt(){return checkedOutAt;} public void setCheckedOutAt(LocalDateTime t){checkedOutAt=t;}
}