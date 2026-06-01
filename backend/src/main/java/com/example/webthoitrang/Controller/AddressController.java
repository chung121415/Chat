package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Address;
import com.example.webthoitrang.Repository.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address")
public class AddressController {
    @Autowired
    private AddressRepository addressRepository;

    
    @GetMapping()
    public List<Address> getAll() {
        return addressRepository.findAll();
    }

    
    @GetMapping("/{id}")
    public Address getOne(@PathVariable Integer id) {
        return addressRepository.findById(id).orElse(null);
    }

    
    @PostMapping
    public Address create(@RequestBody Address address) {
        return addressRepository.save(address);
    }

    
    @PutMapping("/{id}")
    public Address update(@PathVariable Integer id, @RequestBody Address address) {
        address.setId(id);
        return addressRepository.save(address);
    }

    
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        addressRepository.deleteById(id);
    }
}
