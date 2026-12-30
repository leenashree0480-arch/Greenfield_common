package com.greenfield.community;

import com.lowagie.text.Document;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class CommunityController {
 private static final double MAINTENANCE=2500.0;
 private final UserRepository users; private final ComplaintRepository complaints; private final VisitorPassRepository visitors;
 private final MaintenancePaymentRepository payments; private final NoticeRepository notices; private final AmenityBookingRepository bookings; private final GateLogRepository gateLogs; private final HouseholdWorkerPassRepository workerPasses; private final PasswordEncoder passwordEncoder;
 public CommunityController(UserRepository u,ComplaintRepository c,VisitorPassRepository v,MaintenancePaymentRepository p,NoticeRepository n,AmenityBookingRepository b,GateLogRepository g,HouseholdWorkerPassRepository w,PasswordEncoder pe){
  users=u;complaints=c;visitors=v;payments=p;notices=n;bookings=b;gateLogs=g;workerPasses=w;passwordEncoder=pe;
 }

 @GetMapping("/") public String home(){return "home";}
 @GetMapping("/login") public String login(@RequestParam(required=false) String error,Model m){if(error!=null)m.addAttribute("error","Invalid username or password.");return "login";}
 @GetMapping("/resident-login") public String residentLogin(){return "login";}
 @GetMapping("/admin-login") public String adminLogin(){return "login";}
 @GetMapping("/resident-signup") public String signup(){return "resident-signup";}

 @PostMapping("/resident-signup")
 public String signup(@RequestParam String name,@RequestParam String phone,@RequestParam String block,@RequestParam String homeNo,
                      @RequestParam String username,@RequestParam String password,Model m){
  String cleanUsername=username==null?"":username.trim().toLowerCase();
  String cleanName=name==null?"":name.trim();
  String cleanPhone=phone==null?"":phone.trim();
  String cleanBlock=block==null?"":block.trim();
  String cleanHomeNo=homeNo==null?"":homeNo.trim();
  if(cleanUsername.isBlank()){m.addAttribute("error","Username is required.");return "resident-signup";}
  if(users.findByUsernameIgnoreCase(cleanUsername).isPresent()){m.addAttribute("error","Username already exists.");return "resident-signup";}
  if(password==null || password.length()<8){m.addAttribute("error","Password must contain at least 8 characters.");return "resident-signup";}
  try {
   User saved=users.saveAndFlush(new User(cleanUsername,passwordEncoder.encode(password),cleanName,cleanPhone,cleanBlock,cleanHomeNo,Role.RESIDENT));
   if(saved.getId()==null || users.findByUsernameIgnoreCase(cleanUsername).isEmpty()){
    m.addAttribute("error","Account could not be saved to greenfield_common.");
    return "resident-signup";
   }
   m.addAttribute("success","Account created successfully in greenfield_common. Please sign in with username: "+cleanUsername);
   return "login";
  } catch (Exception ex) {
   m.addAttribute("error","Account could not be saved. Check that MySQL database greenfield_common is running and your DB credentials are correct.");
   return "resident-signup";
  }
 }

 @GetMapping("/dashboard") public String dashboard(Authentication auth){return "redirect:/"+switch(auth.getAuthorities().iterator().next().getAuthority()){
  case "ROLE_RESIDENT"->"resident/dashboard"; case "ROLE_SECURITY_GUARD"->"security/dashboard";
  case "ROLE_MAINTENANCE_STAFF"->"maintenance/dashboard"; default->"admin/dashboard";};}

 @GetMapping("/resident/dashboard") public String resident(Authentication a,Model m){
  User u=current(a); m.addAttribute("user",u); m.addAttribute("complaints",complaints.findByResidentOrderByCreatedAtDesc(u));
  m.addAttribute("visitors",visitors.findByResidentOrderByCreatedAtDesc(u));m.addAttribute("workerPasses",workerPasses.findByResidentOrderByCreatedAtDesc(u));m.addAttribute("payments",payments.findByResidentOrderByPaidDateDesc(u));
  m.addAttribute("bookings",bookings.findByResidentOrderByBookingDateDesc(u));m.addAttribute("notices",notices.findAllByOrderByPostedAtDesc());
  m.addAttribute("maintenance",MAINTENANCE);return "resident-dashboard";
 }

 @PostMapping("/resident/complaints")
 public String complaint(Authentication a,@RequestParam String category,@RequestParam String message,@RequestParam Priority priority){
  complaints.save(new Complaint(current(a),category,message,priority));return "redirect:/resident/dashboard#complaints";
 }
 @PostMapping("/resident/visitors")
 public String visitor(Authentication a,@RequestParam String visitorName,@RequestParam String mobile,@RequestParam String purpose,
                       @RequestParam String vehicleNumber,@RequestParam String validDate){
  String code="GF-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
  visitors.save(new VisitorPass(code,current(a),visitorName,mobile,purpose,vehicleNumber,LocalDate.parse(validDate)));return "redirect:/resident/dashboard#visitors";
 }
 @PostMapping("/resident/workers")
 public String createWorker(Authentication a,@RequestParam String workerName,@RequestParam String mobile,@RequestParam String workType,
                            @RequestParam(required=false,defaultValue="") String agencyName,@RequestParam String aadhaar,
                            @RequestParam String validFrom,@RequestParam String validUntil){
  if(!aadhaar.matches("\\d{12}")) return "redirect:/resident/dashboard#workers";
  LocalDate from=LocalDate.parse(validFrom), until=LocalDate.parse(validUntil);
  if(until.isBefore(from)) return "redirect:/resident/dashboard#workers";
  String last4=aadhaar.substring(8);
  String hash=sha256(aadhaar);
  String code="HW-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
  workerPasses.save(new HouseholdWorkerPass(code,current(a),workerName,mobile,workType,agencyName,last4,hash,from,until));
  return "redirect:/resident/dashboard#workers";
 }

 @PostMapping("/security/workers/{id}/approve") public String approveWorker(@PathVariable Long id){
  HouseholdWorkerPass w=workerPasses.findById(id).orElseThrow();w.setStatus(WorkerStatus.APPROVED);workerPasses.save(w);return "redirect:/security/dashboard#workers";
 }
 @PostMapping("/security/workers/{id}/decline") public String declineWorker(@PathVariable Long id){
  HouseholdWorkerPass w=workerPasses.findById(id).orElseThrow();w.setStatus(WorkerStatus.DECLINED);workerPasses.save(w);return "redirect:/security/dashboard#workers";
 }
 @PostMapping("/security/workers/{id}/checkin") public String workerCheckin(@PathVariable Long id,Authentication a){
  HouseholdWorkerPass w=workerPasses.findById(id).orElseThrow();
  if(w.getStatus()==WorkerStatus.APPROVED){w.setStatus(WorkerStatus.CHECKED_IN);w.setCheckedInAt(LocalDateTime.now());workerPasses.save(w);}
  return "redirect:/security/dashboard#workers";
 }
 @PostMapping("/security/workers/{id}/checkout") public String workerCheckout(@PathVariable Long id,Authentication a){
  HouseholdWorkerPass w=workerPasses.findById(id).orElseThrow();
  if(w.getStatus()==WorkerStatus.CHECKED_IN){w.setStatus(WorkerStatus.CHECKED_OUT);w.setCheckedOutAt(LocalDateTime.now());workerPasses.save(w);}
  return "redirect:/security/dashboard#workers";
 }

 @PostMapping("/security/direct-visitor")
 public String directVisitor(Authentication a, @RequestParam String visitorName, @RequestParam String mobile,
                             @RequestParam String block, @RequestParam String homeNo, @RequestParam String purpose,
                             @RequestParam(required=false,defaultValue="") String vehicleNumber, Model m){
  List<User> matches=users.findByBlockAndHomeNo(block.trim(),homeNo.trim());
  if(matches.isEmpty()){ m.addAttribute("error","No resident found for Block "+block+" / House "+homeNo+".");
   m.addAttribute("user",current(a)); m.addAttribute("visitors",visitors.findAll()); m.addAttribute("workerPasses",workerPasses.findAll()); m.addAttribute("logs",gateLogs.findAllByOrderByEventTimeDesc()); return "security-dashboard"; }
  User resident=matches.get(0);
  String code="DG-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
  VisitorPass v=new VisitorPass(code,resident,visitorName,mobile,purpose,vehicleNumber,LocalDate.now());
  v.setSource(VisitorSource.DIRECT_AT_GATE); v.setStatus(VisitorStatus.CHECKED_IN); v.setCheckedInAt(LocalDateTime.now()); visitors.save(v);
  gateLogs.save(new GateLog(v,"DIRECT_CHECKED_IN",current(a)));
  return "redirect:/security/dashboard#direct-visitor";
 }

 @PostMapping("/admin/visitors/{id}/approve") public String approveVisitor(@PathVariable Long id){
  VisitorPass v=visitors.findById(id).orElseThrow();v.setStatus(VisitorStatus.APPROVED);visitors.save(v);return "redirect:/admin/dashboard#visitors";
 }
 @PostMapping("/admin/visitors/{id}/decline") public String declineVisitor(@PathVariable Long id){
  VisitorPass v=visitors.findById(id).orElseThrow();v.setStatus(VisitorStatus.DECLINED);visitors.save(v);return "redirect:/admin/dashboard#visitors";
 }
 @GetMapping("/visitor/verify/{code}") public String verify(@PathVariable String code,Model m){
  VisitorPass v=visitors.findByPassCode(code).orElse(null);m.addAttribute("pass",v);return "visitor-verify";
 }

 @PostMapping("/security/checkin/{id}")
 public String checkin(@PathVariable Long id,Authentication a){
  VisitorPass v=visitors.findById(id).orElseThrow();
  if(v.getStatus()==VisitorStatus.APPROVED){v.setStatus(VisitorStatus.CHECKED_IN);v.setCheckedInAt(LocalDateTime.now());visitors.save(v);gateLogs.save(new GateLog(v,"CHECKED_IN",current(a)));}
  return "redirect:/security/dashboard#gate";
 }
 @PostMapping("/security/checkout/{id}")
 public String checkout(@PathVariable Long id,Authentication a){
  VisitorPass v=visitors.findById(id).orElseThrow();
  if(v.getStatus()==VisitorStatus.CHECKED_IN){v.setStatus(VisitorStatus.CHECKED_OUT);v.setCheckedOutAt(LocalDateTime.now());visitors.save(v);gateLogs.save(new GateLog(v,"CHECKED_OUT",current(a)));}
  return "redirect:/security/dashboard#gate";
 }

 @PostMapping("/resident/bookings")
 public String booking(Authentication a,@RequestParam String facility,@RequestParam String date){
  LocalDate d=LocalDate.parse(date);
  if(!bookings.existsByFacilityAndBookingDateAndStatus(facility,d,BookingStatus.APPROVED))
    bookings.save(new AmenityBooking(current(a),facility,d));
  return "redirect:/resident/dashboard#amenities";
 }
 @PostMapping("/admin/bookings/{id}/approve") public String approveBooking(@PathVariable Long id){
  AmenityBooking b=bookings.findById(id).orElseThrow();b.setStatus(BookingStatus.APPROVED);bookings.save(b);return "redirect:/admin/dashboard#amenities";
 }
 @PostMapping("/admin/bookings/{id}/reject") public String rejectBooking(@PathVariable Long id){
  AmenityBooking b=bookings.findById(id).orElseThrow();b.setStatus(BookingStatus.REJECTED);bookings.save(b);return "redirect:/admin/dashboard#amenities";
 }

 @PostMapping("/resident/payments")
 public String payment(Authentication a,@RequestParam String month){
  User u=current(a); if(payments.findByResidentAndMonth(u,month).isEmpty()){
   LocalDate due=LocalDate.parse(month+"-10");LocalDate paid=LocalDate.now();
   long days=Math.max(0,Duration.between(due.atStartOfDay(),paid.atStartOfDay()).toDays());
   double late=days>0?Math.ceil(days/30.0)*(MAINTENANCE*0.02):0;
   String receipt="GC-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();
   payments.save(new MaintenancePayment(u,month,MAINTENANCE,late,due,paid,receipt));
  } return "redirect:/resident/dashboard#payments";
 }
 @GetMapping("/resident/payments/{id}/receipt")
 public void receipt(@PathVariable Long id,HttpServletResponse response)throws Exception{
  MaintenancePayment p=payments.findById(id).orElseThrow();
  response.setContentType(MediaType.APPLICATION_PDF_VALUE);response.setHeader("Content-Disposition","attachment; filename="+p.getReceiptNo()+".pdf");
  Document doc=new Document(PageSize.A5);PdfWriter.getInstance(doc,response.getOutputStream());doc.open();
  doc.add(new Paragraph("GREENFIELD COMMON",FontFactory.getFont(FontFactory.HELVETICA_BOLD,18)));
  doc.add(new Paragraph("Maintenance Payment Receipt"));doc.add(new Paragraph("Receipt: "+p.getReceiptNo()));
  doc.add(new Paragraph("Resident: "+p.getResident().getName()+" ("+p.getResident().getBlock()+"-"+p.getResident().getHomeNo()+")"));
  doc.add(new Paragraph("Month: "+p.getMonth()));doc.add(new Paragraph("Due date: "+p.getDueDate()));doc.add(new Paragraph("Paid date: "+p.getPaidDate()));
  doc.add(new Paragraph("Base amount: Rs. "+String.format("%.2f",p.getBaseAmount())));
  doc.add(new Paragraph("Late fee: Rs. "+String.format("%.2f",p.getLateFee())));
  doc.add(new Paragraph("Total paid: Rs. "+String.format("%.2f",p.getTotalAmount())));
  doc.add(new Paragraph("Thank you for keeping the community running."));doc.close();
 }

 @PostMapping("/admin/notices")
 public String notice(Authentication a,@RequestParam String title,@RequestParam String category,@RequestParam Priority priority,@RequestParam String message){
  notices.save(new Notice(title,message,category,priority,current(a)));return "redirect:/admin/dashboard#notices";
 }

 @PostMapping("/admin/complaints/{id}/assign")
 public String assign(@PathVariable Long id,@RequestParam Long staffId){
  Complaint c=complaints.findById(id).orElseThrow();c.setAssignedStaff(users.findById(staffId).orElseThrow());c.setStatus(ComplaintStatus.ASSIGNED);complaints.save(c);return "redirect:/admin/dashboard#complaints";
 }
 @PostMapping("/maintenance/complaints/{id}/start")
 public String start(@PathVariable Long id,Authentication a){
  Complaint c=complaints.findById(id).orElseThrow(); if(c.getAssignedStaff()!=null&&c.getAssignedStaff().getId().equals(current(a).getId())){c.setStatus(ComplaintStatus.IN_PROGRESS);complaints.save(c);}return "redirect:/maintenance/dashboard#complaints";
 }
 @PostMapping("/maintenance/complaints/{id}/resolve")
 public String resolve(@PathVariable Long id,Authentication a){
  Complaint c=complaints.findById(id).orElseThrow(); if(c.getAssignedStaff()!=null&&c.getAssignedStaff().getId().equals(current(a).getId())){c.setStatus(ComplaintStatus.RESOLVED);c.setResolvedAt(LocalDateTime.now());complaints.save(c);}return "redirect:/maintenance/dashboard#complaints";
 }
 @PostMapping("/admin/complaints/{id}/close")
 public String close(@PathVariable Long id){Complaint c=complaints.findById(id).orElseThrow();c.setStatus(ComplaintStatus.CLOSED);complaints.save(c);return "redirect:/admin/dashboard#complaints";}

 @GetMapping("/admin/dashboard") public String admin(Authentication a,Model m){
  m.addAttribute("user",current(a));m.addAttribute("complaints",complaints.findAll());m.addAttribute("visitors",visitors.findAll());
  m.addAttribute("payments",payments.findAll());m.addAttribute("bookings",bookings.findAllByOrderByRequestedAtDesc());m.addAttribute("notices",notices.findAllByOrderByPostedAtDesc());
  m.addAttribute("staff",users.findByRole(Role.MAINTENANCE_STAFF));m.addAttribute("guards",users.findByRole(Role.SECURITY_GUARD));
  m.addAttribute("residents",users.findByRole(Role.RESIDENT));m.addAttribute("gateLogs",gateLogs.findAllByOrderByEventTimeDesc());
  m.addAttribute("totalResidents",users.findByRole(Role.RESIDENT).size());m.addAttribute("openComplaints",complaints.countByStatus(ComplaintStatus.OPEN)+complaints.countByStatus(ComplaintStatus.ASSIGNED)+complaints.countByStatus(ComplaintStatus.IN_PROGRESS));
  m.addAttribute("resolvedComplaints",complaints.countByStatus(ComplaintStatus.RESOLVED)+complaints.countByStatus(ComplaintStatus.CLOSED));m.addAttribute("pendingBookings",bookings.findAllByOrderByRequestedAtDesc().stream().filter(x->x.getStatus()==BookingStatus.PENDING).count());
  m.addAttribute("paidRevenue",payments.findAll().stream().mapToDouble(MaintenancePayment::getTotalAmount).sum());
  m.addAttribute("chartStatus",chartStatus());m.addAttribute("chartPayments",chartPayments());return "admin-dashboard";
 }
 @GetMapping("/security/dashboard") public String security(Authentication a,Model m){m.addAttribute("user",current(a));m.addAttribute("visitors",visitors.findAll());m.addAttribute("workerPasses",workerPasses.findAll());m.addAttribute("logs",gateLogs.findAllByOrderByEventTimeDesc());return "security-dashboard";}
 @GetMapping("/maintenance/dashboard") public String maintenance(Authentication a,Model m){User u=current(a);m.addAttribute("user",u);m.addAttribute("complaints",complaints.findByAssignedStaffOrderByCreatedAtDesc(u));return "maintenance-dashboard";}

 private String chartStatus(){return "["+Arrays.stream(ComplaintStatus.values()).map(s->"{\"label\":\""+s+"\",\"value\":"+complaints.countByStatus(s)+"}").collect(Collectors.joining(","))+"]";}
 private String chartPayments(){
  Map<String,Double> map=new TreeMap<>(); for(MaintenancePayment p:payments.findAll())map.merge(p.getMonth(),p.getTotalAmount(),Double::sum);
  return "["+map.entrySet().stream().map(e->"{\"label\":\""+e.getKey()+"\",\"value\":"+e.getValue()+"}").collect(Collectors.joining(","))+"]";
 }
 @GetMapping("/worker-pass/{code}") public String workerPass(@PathVariable String code,Model m){
  m.addAttribute("pass",workerPasses.findByPassCode(code).orElse(null));
  return "worker-pass";
 }

 private String sha256(String value){
  try{byte[] hash=java.security.MessageDigest.getInstance("SHA-256").digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));StringBuilder sb=new StringBuilder();for(byte b:hash)sb.append(String.format("%02x",b));return sb.toString();}
  catch(Exception e){throw new IllegalStateException("Unable to protect Aadhaar data",e);}
 }
 private User current(Authentication a){return users.findByUsername(a.getName()).orElseThrow();}
}