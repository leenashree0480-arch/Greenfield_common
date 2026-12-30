package com.greenfield.community;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface UserRepository extends JpaRepository<User,Long>{
 Optional<User> findByUsername(String username);
 Optional<User> findByUsernameIgnoreCase(String username);
 List<User> findByRole(Role role);
 List<User> findByBlockAndHomeNo(String block,String homeNo);
}
