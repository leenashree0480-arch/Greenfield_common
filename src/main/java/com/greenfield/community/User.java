package com.greenfield.community;
import jakarta.persistence.*;

@Entity @Table(name="users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(unique=true, nullable=false) private String username;
 @Column(nullable=false) private String password;
 @Column(nullable=false) private String name;
 private String phone;
 private String block;
 private String homeNo;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
 private boolean enabled=true;
 public User() {}
 public User(String username,String password,String name,String phone,String block,String homeNo,Role role){this.username=username;this.password=password;this.name=name;this.phone=phone;this.block=block;this.homeNo=homeNo;this.role=role;}
 public Long getId(){return id;} public String getUsername(){return username;} public void setUsername(String v){username=v;}
 public String getPassword(){return password;} public void setPassword(String v){password=v;}
 public String getName(){return name;} public void setName(String v){name=v;} public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getBlock(){return block;} public void setBlock(String v){block=v;} public String getHomeNo(){return homeNo;} public void setHomeNo(String v){homeNo=v;}
 public Role getRole(){return role;} public void setRole(Role v){role=v;} public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;}
}