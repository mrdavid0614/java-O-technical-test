package com.oriontek.clients.controller;

import com.oriontek.clients.model.Address;
import com.oriontek.clients.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Direcciones")
@RestController
@RequestMapping("/api/clients/{clientId}/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @Operation(summary = "Listar las direcciones de un cliente")
    @GetMapping
    public List<Address> findAll(@PathVariable Long clientId) {
        return addressService.findAll(clientId);
    }

    @Operation(summary = "Obtener una dirección de un cliente")
    @GetMapping("/{addressId}")
    public Address findById(@PathVariable Long clientId, @PathVariable Long addressId) {
        return addressService.findById(clientId, addressId);
    }

    @Operation(summary = "Agregar una dirección a un cliente")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Address create(@PathVariable Long clientId, @Valid @RequestBody Address address) {
        return addressService.create(clientId, address);
    }

    @Operation(summary = "Actualizar una dirección de un cliente")
    @PutMapping("/{addressId}")
    public Address update(@PathVariable Long clientId, @PathVariable Long addressId,
                          @Valid @RequestBody Address address) {
        return addressService.update(clientId, addressId, address);
    }

    @Operation(summary = "Eliminar una dirección de un cliente")
    @DeleteMapping("/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long clientId, @PathVariable Long addressId) {
        addressService.delete(clientId, addressId);
    }
}
