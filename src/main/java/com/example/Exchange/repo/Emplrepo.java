package com.example.Exchange.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.Exchange.entity.Employee;
@Repository
public interface Emplrepo extends JpaRepository<Employee, Long> {

}
