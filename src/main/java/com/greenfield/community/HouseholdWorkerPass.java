package com.greenfield.community;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name="household_worker_passes")
public class HouseholdWorkerPass {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(unique=true, nullable=false) private String passCode;
 @ManyToOne(optional=false) private User resident;
 @Column(nullable=false) private String workerName;
 @Column(nullable=false) private String mobile;
 @Column(nullable=false) private String workType;
 private String agencyName;
 private String aadhaarLast4;
 @Column(length=64) private String aadhaarHash;
 private LocalDate validFrom;
 private LocalDate validUntil;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private WorkerStatus status=WorkerStatus.PENDING;
 private LocalDateTime createdAt=LocalDateTime.now();
 private LocalDateTime checkedInAt;
 private LocalDateTime checkedOutAt;

 public HouseholdWorkerPass() {}
 public HouseholdWorkerPass(String code,User resident,String name,String mobile,String workType,String agency,String last4,String hash,LocalDate from,LocalDate until){
  this.passCode=code;this.resident=resident;this.workerName=name;this.mobile=mobile;this.workType=workType;this.agencyName=agency;this.aadhaarLast4=last4;this.aadhaarHash=hash;this.validFrom=from;this.validUntil=until;this.createdAt=LocalDateTime.now();
 }
 public Long getId(){return id;} public String getPassCode(){return passCode;} public User getResident(){return resident;}
 public String getWorkerName(){return workerName;} public String getMobile(){return mobile;} public String getWorkType(){return workType;} public String getAgencyName(){return agencyName;}
 public String getAadhaarLast4(){return aadhaarLast4;} public LocalDate getValidFrom(){return validFrom;} public LocalDate getValidUntil(){return validUntil;}
 public WorkerStatus getStatus(){return status;} public void setStatus(WorkerStatus v){status=v;} public LocalDateTime getCreatedAt(){return createdAt;}
 public LocalDateTime getCheckedInAt(){return checkedInAt;} public void setCheckedInAt(LocalDateTime v){checkedInAt=v;}
 public LocalDateTime getCheckedOutAt(){return checkedOutAt;} public void setCheckedOutAt(LocalDateTime v){checkedOutAt=v;}
}
