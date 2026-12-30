package com.greenfield.community;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AppUserDetailsService implements UserDetailsService {
 private final UserRepository users;
 public AppUserDetailsService(UserRepository users){this.users=users;}
 @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
  String normalized=username==null?"":username.trim().toLowerCase();
  User u=users.findByUsernameIgnoreCase(normalized)
    .orElseThrow(()->new UsernameNotFoundException("User not found: "+normalized));
  return new org.springframework.security.core.userdetails.User(
    u.getUsername(),u.getPassword(),u.isEnabled(),true,true,true,
    List.of(new SimpleGrantedAuthority("ROLE_"+u.getRole().name())));
 }
}
