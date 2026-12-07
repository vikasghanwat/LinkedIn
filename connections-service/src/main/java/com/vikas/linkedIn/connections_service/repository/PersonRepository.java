package com.vikas.linkedIn.connections_service.repository;


import com.vikas.linkedIn.connections_service.entity.Person;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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

    @Query(value = """
            SELECT EXISTS (
                SELECT 1
                FROM connections
                WHERE requester_id = :senderId
                  AND receiver_id = :receiverId
                  AND status = 'PENDING'
            )
            """, nativeQuery = true)
    boolean connectionRequestExists(
            @Param("senderId") Long senderId,
            @Param("receiverId") Long receiverId
    );

    @Query(value = """
            SELECT EXISTS (
                SELECT 1
                FROM connections
                WHERE status = 'ACCEPTED'
                  AND (
                        (requester_id = :senderId AND receiver_id = :receiverId)
                     OR (requester_id = :receiverId AND receiver_id = :senderId)
                  )
            )
            """, nativeQuery = true)
    boolean alreadyConnected(
            @Param("senderId") Long senderId,
            @Param("receiverId") Long receiverId
    );

    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO connections (requester_id, receiver_id, status)
            VALUES (:senderId, :receiverId, 'PENDING')
            """, nativeQuery = true)
    void addConnectionRequest(
            @Param("senderId") Long senderId,
            @Param("receiverId") Long receiverId
    );

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE connections
            SET status = 'ACCEPTED'
            WHERE requester_id = :senderId
              AND receiver_id = :receiverId
              AND status = 'PENDING'
            """, nativeQuery = true)
    void acceptConnectionRequest(
            @Param("senderId") Long senderId,
            @Param("receiverId") Long receiverId
    );

    @Modifying
    @Transactional
    @Query(value = """
            DELETE FROM connections
            WHERE requester_id = :senderId
              AND receiver_id = :receiverId
              AND status = 'PENDING'
            """, nativeQuery = true)
    void rejectConnectionRequest(
            @Param("senderId") Long senderId,
            @Param("receiverId") Long receiverId
    );
}
