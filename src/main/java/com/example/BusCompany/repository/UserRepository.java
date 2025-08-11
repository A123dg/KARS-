package com.example.BusCompany.repository;

import com.example.BusCompany.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    User findByPhone(String phone);

    boolean existsByPhone(String phone); // sửa đúng chính tả

    @Query(value = "SELECT * FROM User WHERE RIGHT(phone, 4) = :last4DigitsOfPhone", nativeQuery = true)
    List<User> findByPhone4(@Param("last4DigitsOfPhone") String last4DigitsOfPhone);
    List<User> findByRole(User.Role role);

    void deleteByPhone(String phone);
}
