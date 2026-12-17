package com.oriontek.clients.service;

import com.oriontek.clients.exception.EmailAlreadyExistsException;
import com.oriontek.clients.exception.NotFoundException;
import com.oriontek.clients.model.Address;
import com.oriontek.clients.model.Client;
import com.oriontek.clients.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<Client> findAll(String search) {
        if (search == null || search.isBlank()) {
            return clientRepository.findAllByOrderByIdAsc();
        }
        String text = search.trim();
        return clientRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrderByIdAsc(text, text);
    }

    @Transactional(readOnly = true)
    public Client findById(Long id) {
        return clientRepository.findWithAddressesById(id)
                .orElseThrow(() -> new NotFoundException("No existe el cliente con id " + id));
    }

    @Transactional
    public Client create(Client client) {
        if (clientRepository.existsByEmailIgnoreCase(client.getEmail())) {
            throw new EmailAlreadyExistsException(client.getEmail());
        }

        List<Address> addresses = client.getAddresses() == null ? List.of() : client.getAddresses();
        client.setAddresses(new ArrayList<>());
        addresses.forEach(client::addAddress);

        return clientRepository.save(client);
    }

    @Transactional
    public Client update(Long id, Client data) {
        Client client = findById(id);

        if (clientRepository.existsByEmailIgnoreCaseAndIdNot(data.getEmail(), id)) {
            throw new EmailAlreadyExistsException(data.getEmail());
        }

        client.setFirstName(data.getFirstName());
        client.setLastName(data.getLastName());
        client.setEmail(data.getEmail());
        client.setPhone(data.getPhone());
        return client;
    }

    @Transactional
    public void delete(Long id) {
        Client client = findById(id);
        clientRepository.delete(client);
    }
}
