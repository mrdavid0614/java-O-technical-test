package com.oriontek.clients.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Una dirección que pertenece a un cliente.
 */
@JsonPropertyOrder({"id", "street", "city", "province", "postalCode", "country"})
@Entity
@Table(name = "addresses")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank(message = "La calle es obligatoria")
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String street;

    @NotBlank(message = "La ciudad es obligatoria")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String city;

    @Size(max = 100)
    @Column(length = 100)
    private String province;

    @Size(max = 20)
    @Column(length = 20)
    private String postalCode;

    @NotBlank(message = "El país es obligatorio")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String country;

    /**
     * Muchas direcciones pertenecen a un cliente (columna client_id en la tabla addresses).
     * @JsonIgnore evita un bucle infinito al convertir a JSON (cliente -> direcciones -> cliente -> ...).
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
}
