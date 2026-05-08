package com.example.app.repository;

import com.example.app.entity.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {
    
    @Query("SELECT p FROM Person p WHERE " +
           "(:name IS NULL OR p.name LIKE %:name%) AND " +
           "(:gender IS NULL OR p.gender = :gender) AND " +
           "(:category IS NULL OR p.category = :category)")
    Page<Person> findByFilters(
            @Param("name") String name,
            @Param("gender") String gender,
            @Param("category") String category,
            Pageable pageable
    );
}
