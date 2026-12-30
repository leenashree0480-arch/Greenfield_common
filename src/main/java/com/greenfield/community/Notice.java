package com.greenfield.community;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity
public class Notice {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String title; @Column(length=3000) private String message; private String category;
 @Enumerated(EnumType.STRING) private Priority priority=Priority.MEDIUM; private LocalDateTime postedAt=LocalDateTime.now();
 @ManyToOne private User postedBy;
 public Notice(){} public Notice(String t,String m,String c,Priority p,User u){title=t;message=m;category=c;priority=p;postedBy=u;}
 public Long getId(){return id;} public String getTitle(){return title;} public String getMessage(){return message;} public String getCategory(){return category;}
 public Priority getPriority(){return priority;} public LocalDateTime getPostedAt(){return postedAt;} public User getPostedBy(){return postedBy;}
}