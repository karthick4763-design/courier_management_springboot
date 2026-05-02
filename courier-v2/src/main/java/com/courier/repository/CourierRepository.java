package com.courier.repository;

import com.courier.model.Courier;
import com.courier.model.Customer;
import com.courier.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CourierRepository extends JpaRepository<Courier, Integer> {

    List<Courier> findByAssignedEmployee(Employee employee);

    List<Courier> findBySender(Customer customer);

    List<Courier> findByStatus(String status);

    List<Courier> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    List<Courier> findByStatusAndCreatedAtBetween(String status, LocalDateTime start, LocalDateTime end);
}
