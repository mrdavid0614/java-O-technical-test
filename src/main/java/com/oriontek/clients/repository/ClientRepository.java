package com.oriontek.clients.repository;

import com.oriontek.clients.model.Client;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    @EntityGraph(attributePaths = "addresses")
    List<Client> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "addresses")
    List<Client> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrderByIdAsc(
            String firstName, String lastName);

    @EntityGraph(attributePaths = "addresses")
    Optional<Client> findWithAddressesById(Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
