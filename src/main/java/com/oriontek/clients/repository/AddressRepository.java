package com.oriontek.clients.repository;

import com.oriontek.clients.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByClientIdOrderByIdAsc(Long clientId);

    Optional<Address> findByIdAndClientId(Long id, Long clientId);
}
