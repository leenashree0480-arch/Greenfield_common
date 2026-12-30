package com.greenfield.community;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity
public class GateLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne private VisitorPass pass; private String event; private LocalDateTime eventTime; @ManyToOne private User recordedBy;
 public GateLog(){} public GateLog(VisitorPass p,String e,User u){pass=p;event=e;recordedBy=u;eventTime=LocalDateTime.now();}
 public Long getId(){return id;} public VisitorPass getPass(){return pass;} public String getEvent(){return event;} public LocalDateTime getEventTime(){return eventTime;} public User getRecordedBy(){return recordedBy;}
}