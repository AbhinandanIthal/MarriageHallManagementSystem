package com.marriagehall.marriage_hall.repository;

import com.marriagehall.marriage_hall.entity.Hall;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HallRepository extends JpaRepository<Hall, Integer> {

    Optional<Hall> findByHallNameIgnoreCase(String hallName);

    List<Hall> findAllByOrderByHallNameAsc();
}
