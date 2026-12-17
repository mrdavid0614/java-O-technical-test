package com.oriontek.clients.service;

import com.oriontek.clients.exception.NotFoundException;
import com.oriontek.clients.model.Address;
import com.oriontek.clients.model.Client;
import com.oriontek.clients.repository.AddressRepository;
import com.oriontek.clients.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final ClientRepository clientRepository;

    public AddressService(AddressRepository addressRepository, ClientRepository clientRepository) {
        this.addressRepository = addressRepository;
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<Address> findAll(Long clientId) {
        checkClientExists(clientId);
        return addressRepository.findByClientIdOrderByIdAsc(clientId);
    }

    @Transactional(readOnly = true)
    public Address findById(Long clientId, Long addressId) {
        checkClientExists(clientId);
        return addressRepository.findByIdAndClientId(addressId, clientId)
                .orElseThrow(() -> new NotFoundException(
                        "No existe la dirección con id " + addressId + " para el cliente " + clientId));
    }

    @Transactional
    public Address create(Long clientId, Address address) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new NotFoundException("No existe el cliente con id " + clientId));
        address.setClient(client);
        return addressRepository.save(address);
    }

    @Transactional
    public Address update(Long clientId, Long addressId, Address data) {
        Address address = findById(clientId, addressId);
        address.setStreet(data.getStreet());
        address.setCity(data.getCity());
        address.setProvince(data.getProvince());
        address.setPostalCode(data.getPostalCode());
        address.setCountry(data.getCountry());
        return address;
    }

    @Transactional
    public void delete(Long clientId, Long addressId) {
        Address address = findById(clientId, addressId);
        addressRepository.delete(address);
    }

    private void checkClientExists(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw new NotFoundException("No existe el cliente con id " + clientId);
        }
    }
}
