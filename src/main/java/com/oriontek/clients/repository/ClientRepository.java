package com.oriontek.clients.repository;

import com.oriontek.clients.model.Client;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    @EntityGraph(attributePaths = "addresses")
    List<Client> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "addresses")
    @Query("""
            select c from Client c
            where lower(c.firstName) like lower(concat('%', :text, '%'))
               or lower(c.lastName) like lower(concat('%', :text, '%'))
            order by c.id
            """)
    List<Client> searchByName(String text);

    @EntityGraph(attributePaths = "addresses")
    Optional<Client> findWithAddressesById(Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
