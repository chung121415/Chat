package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Address;
import com.example.webthoitrang.Repository.AddressRepository;
import com.example.webthoitrang.Service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressService {

    private AddressRepository addressRepository;

    public List<Address> getAll() {
        return addressRepository.findAll();
    }

    public Address getById(Integer id) {
        return addressRepository.findById(id).orElse(null);
    }

    public Address create(Address address) {
        return addressRepository.save(address);
    }

    public Address update(Integer id, Address address) {
        address.setId(id);
        return addressRepository.save(address);
    }

    public void delete(Integer id) {
        addressRepository.deleteById(id);
    }
}
