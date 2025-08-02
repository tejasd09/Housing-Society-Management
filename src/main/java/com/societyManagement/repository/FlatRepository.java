package com.societyManagement.repository;

import com.societyManagement.model.Flat;
import com.societyManagement.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

import java.util.Optional;

public interface FlatRepository extends JpaRepository<Flat,Long> {
    Optional<Flat> findByFlatNumber(String flatNumber);



    List<Flat> findAllByOccupiedFalse();

    List<Flat> findByOccupiedBy_Id(Long id);

    Optional<Flat> findByOccupiedBy(UserEntity userEntity);
}
