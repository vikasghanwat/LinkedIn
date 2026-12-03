package com.vikas.linkedIn.connections_service.repository;


import com.vikas.linkedIn.connections_service.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PersonRepository extends JpaRepository<Person, Long> {

    Optional<Person> getByName(String name);

    @Query(value = """
            SELECT p.*
            FROM person p
            JOIN connections c
              ON p.user_id = c.receiver_id
            WHERE c.requester_id = :userId
              AND c.status = 'ACCEPTED'
            """, nativeQuery = true)
    List<Person> getFirstDegreeConnections(
            @Param("userId") Long userId);
}
