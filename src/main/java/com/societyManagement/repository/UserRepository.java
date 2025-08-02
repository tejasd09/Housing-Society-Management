package com.societyManagement.repository;

import com.societyManagement.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity,Long> {
    long countByRole(String role);



    List<UserEntity> findByRole(String roleResident);

    Optional<UserEntity> findByUserName(String username);

    Optional<UserEntity> findAllByRole(String roleResident);
}
