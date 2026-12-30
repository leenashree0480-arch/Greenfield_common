package com.greenfield.community;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDate;
@Configuration
public class DataInitializer {
 @Bean CommandLineRunner seed(UserRepository users, NoticeRepository notices, PasswordEncoder encoder) {
  return args -> {
   create(users,encoder,"resident","resident123","Resident User","9876543210","A","101",Role.RESIDENT);
   create(users,encoder,"leena","leena123","Leena Shree","9876501234","B","204",Role.RESIDENT);
   create(users,encoder,"admin","admin123","Community Admin","9000000001","Office","ADMIN",Role.ADMIN);
   create(users,encoder,"guard","guard123","Security Guard","9000000002","Gate","1",Role.SECURITY_GUARD);
   create(users,encoder,"maintenance","maintenance123","Maintenance Staff","9000000003","Office","2",Role.MAINTENANCE_STAFF);
   create(users,encoder,"superadmin","superadmin123","Super Administrator","9000000004","HQ","1",Role.SUPER_ADMIN);
   if(notices.count()==0){
    User a=users.findByUsername("admin").orElseThrow();
    notices.save(new Notice("Water Tank Cleaning","Overhead tanks will be cleaned on Sunday from 8:00 AM.","Maintenance",Priority.HIGH,a));
    notices.save(new Notice("Pool Timings","Swimming pool is open from 6:00 AM to 9:00 PM.","Amenities",Priority.MEDIUM,a));
   }
  };
 }
 private void create(UserRepository r,PasswordEncoder e,String u,String p,String n,String ph,String b,String h,Role role){
  if(r.findByUsername(u).isEmpty()) r.save(new User(u,e.encode(p),n,ph,b,h,role));
 }
}