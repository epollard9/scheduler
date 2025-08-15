package com.example.scheduler.repo;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.scheduler.model.Employee;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.Optional;

@RepositoryRestResource
public interface EmployeeRepo extends JpaRepository<Employee, Long> {

    List<Employee> findByName(String name);

    Optional<Employee> findById(long id);

    @EntityGraph(type = EntityGraph.EntityGraphType.FETCH,
    attributePaths = {})
    List<Employee> findAll();
}
