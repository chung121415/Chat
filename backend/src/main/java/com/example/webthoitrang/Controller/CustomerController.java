package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Address;
import com.example.webthoitrang.Entity.Customer;
import com.example.webthoitrang.Entity.Account;
import com.example.webthoitrang.Repository.AddressRepository;
import com.example.webthoitrang.Repository.CustomerRepository;
import com.example.webthoitrang.Repository.AccountRepository;
import com.example.webthoitrang.Service.CustomerService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerService customerService;

    
    @GetMapping("/by-account/{accountId}")
    public ResponseEntity<?> getCustomerProfileByAccountId(@PathVariable Integer accountId) {
        Optional<Customer> customerOpt = customerRepository.findByAccountId(accountId);

        if (customerOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Không tìm thấy hồ sơ khách hàng liên kết với AccountId: " + accountId));
        }

        Customer customer = customerOpt.get();

        Map<String, Object> profileMap = new HashMap<>();
        profileMap.put("id", customer.getId());
        profileMap.put("code", customer.getCode());
        profileMap.put("name", customer.getName());
        profileMap.put("phone", customer.getPhone());
        profileMap.put("email", customer.getEmail());
        profileMap.put("gender", customer.getGender());
        profileMap.put("birthDate", customer.getBirthDate());
        profileMap.put("status", customer.getStatus());

        Account account = customer.getAccount();
        if (account != null) {
            profileMap.put("avatarUrl", account.getAvatarUrl());
        } else {
            profileMap.put("avatarUrl", null);
        }

        List<Address> addresses = customer.getAddresses();
        String fullAddress = null;
        if (addresses != null && !addresses.isEmpty()) {
            Optional<Address> defaultAddrOpt = addresses.stream()
                    .filter(addr -> Boolean.TRUE.equals(addr.getIsDefault()))
                    .findFirst();

            Address selectedAddress = defaultAddrOpt.orElse(addresses.get(0));

            String detail = selectedAddress.getDetailAddress() != null ? selectedAddress.getDetailAddress() : "";

            String wardName = selectedAddress.getWard() != null ? selectedAddress.getWard().getName() : "";
            String districtName = selectedAddress.getDistrict() != null ? selectedAddress.getDistrict().getName() : "";
            String provinceName = selectedAddress.getProvince() != null ? selectedAddress.getProvince().getName() : "";

            fullAddress = String.format("%s, %s, %s, %s",
                            detail, wardName, districtName, provinceName)
                    .replaceAll("(?i)(^|\\s*),\\s*($|\\s*),", ",")
                    .replaceAll("(?i)(^\\s*|\\s*,\\s*$)","");
        }

        profileMap.put("address", fullAddress);

        return ResponseEntity.ok(profileMap);
    }

    @GetMapping("/address/{accountId}")
    public ResponseEntity<?> getCustomerAddressDetail(@PathVariable Integer accountId) {
        Optional<Customer> customerOpt = customerRepository.findByAccountId(accountId);

        if (customerOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Không tìm thấy khách hàng."));
        }

        Customer customer = customerOpt.get();

        List<Address> addresses = customer.getAddresses();
        Map<String, Object> addressDetailMap = new HashMap<>();

        if (addresses != null && !addresses.isEmpty()) {
            Optional<Address> defaultAddrOpt = addresses.stream()
                    .filter(addr -> Boolean.TRUE.equals(addr.getIsDefault()))
                    .findFirst();

            Address selectedAddress = defaultAddrOpt.orElse(addresses.get(0));

            addressDetailMap.put("detailAddress", selectedAddress.getDetailAddress());

            addressDetailMap.put("wardId", selectedAddress.getWardId());
            addressDetailMap.put("districtId", selectedAddress.getDistrictId());
            addressDetailMap.put("provinceId", selectedAddress.getProvinceId());

            addressDetailMap.put("provinceName", selectedAddress.getProvince() != null ? selectedAddress.getProvince().getName() : null);
            addressDetailMap.put("districtName", selectedAddress.getDistrict() != null ? selectedAddress.getDistrict().getName() : null);
            addressDetailMap.put("wardName", selectedAddress.getWard() != null ? selectedAddress.getWard().getName() : null);

            addressDetailMap.put("addressId", selectedAddress.getId());
            addressDetailMap.put("customerId", customer.getId());
        } else {
            addressDetailMap.put("customerId", customer.getId());
        }

        return ResponseEntity.ok(addressDetailMap);
    }


    @PutMapping("/profile")
    public ResponseEntity<?> updateCustomerProfile(@RequestBody Map<String, Object> profileData) {
        Integer accountId = (Integer) profileData.get("accountId");

        if (accountId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Thiếu ID tài khoản để cập nhật."));
        }

        if (customerService.updateCustomerProfile(accountId, profileData)) {
            return ResponseEntity.ok().body(Map.of("message", "Cập nhật thông tin thành công."));
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Cập nhật thông tin thất bại hoặc không tìm thấy hồ sơ liên kết."));
        }
    }

    @GetMapping()
    public List<Map<String, Object>> getAll() {
        List<Customer> customers = customerRepository.findAll();
        List<Map<String, Object>> results = new ArrayList<>();

        for (Customer customer : customers) {
            Map<String, Object> customerMap = new HashMap<>();
            customerMap.put("id", customer.getId());
            customerMap.put("code", customer.getCode());
            customerMap.put("name", customer.getName());
            customerMap.put("phone", customer.getPhone());
            customerMap.put("email", customer.getEmail());

            customerMap.put("gender", Boolean.TRUE.equals(customer.getGender()) ? 1 : 0);

            customerMap.put("status", customer.getStatus());
            customerMap.put("birthDate", customer.getBirthDate());

            customerMap.put("accountId", customer.getAccount() != null ? customer.getAccount().getId() : null);

            results.add(customerMap);
        }
        return results;
    }

    @GetMapping("/search")
    public List<Map<String, Object>> searchCustomers(@RequestParam("query") String query) {
        List<Customer> customers = customerRepository.findByPhoneContainingOrNameContainingIgnoreCase(query, query);
        List<Map<String, Object>> results = new ArrayList<>();

        for (Customer customer : customers) {
            Map<String, Object> customerMap = new HashMap<>();
            customerMap.put("id", customer.getId());
            customerMap.put("code", customer.getCode());
            customerMap.put("name", customer.getName());
            customerMap.put("phone", customer.getPhone());
            customerMap.put("email", customer.getEmail());

            customerMap.put("gender", Boolean.TRUE.equals(customer.getGender()) ? 1 : 0);

            customerMap.put("status", customer.getStatus());

            String defaultAddress = null;
            List<Address> addresses = addressRepository.findByCustomerId(customer.getId());
            Optional<Address> defaultAddrOpt = addresses.stream()
                    .filter(addr -> Boolean.TRUE.equals(addr.getIsDefault()))
                    .findFirst();
            if (defaultAddrOpt.isPresent()) {
                Address addr = defaultAddrOpt.get();
                defaultAddress = String.format("%s, %s, %s, %s",
                                addr.getDetailAddress() != null ? addr.getDetailAddress() : "",
                                addr.getWard() != null ? addr.getWard().getName() : "",
                                addr.getDistrict() != null ? addr.getDistrict().getName() : "",
                                addr.getProvince() != null ? addr.getProvince().getName() : "")
                        .replaceAll("(?i)(^|\\s*),\\s*($|\\s*),", ",")
                        .replaceAll("(?i)(^\\s*|\\s*,\\s*$)","");
            } else if (!addresses.isEmpty()) {
                Address addr = addresses.get(0);
                defaultAddress = String.format("%s, %s, %s, %s",
                                addr.getDetailAddress() != null ? addr.getDetailAddress() : "",
                                addr.getWard() != null ? addr.getWard().getName() : "",
                                addr.getDistrict() != null ? addr.getDistrict().getName() : "",
                                addr.getProvince() != null ? addr.getProvince().getName() : "")
                        .replaceAll("(?i)(^|\\s*),\\s*($|\\s*),", ",")
                        .replaceAll("(?i)(^\\s*|\\s*,\\s*$)","");
            }
            customerMap.put("address", defaultAddress);

            customerMap.put("accountId", customer.getAccount() != null ? customer.getAccount().getId() : null);

            results.add(customerMap);
        }
        return results;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Map<String, Object>> add(@RequestBody Map<String, Object> payload) {

        String name = (String) payload.get("name");
        String phone = (String) payload.get("phone");
        String email = (String) payload.get("email");
        String addressString = (String) payload.get("address");

        Boolean gender = true;
        if (payload.get("gender") != null) {
            String genderStr = payload.get("gender").toString();
            gender = "1".equals(genderStr) || "true".equalsIgnoreCase(genderStr);
        }

        if (name == null || phone == null) {
            return ResponseEntity.badRequest().build();
        }

        Customer newCustomer = new Customer();
        newCustomer.setName(name);
        newCustomer.setPhone(phone);
        newCustomer.setEmail(email);
        newCustomer.setGender(gender);
        newCustomer.setStatus(1);

        Customer savedCustomer = customerRepository.save(newCustomer);

        Address savedAddress = null;
        if (addressString != null && !addressString.isEmpty()) {
            savedAddress = new Address();
            savedAddress.setCustomer(savedCustomer);

            savedAddress.setIsDefault(true);
            addressRepository.save(savedAddress);
        }

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("id", savedCustomer.getId());
        responseMap.put("code", savedCustomer.getCode());
        responseMap.put("name", savedCustomer.getName());
        responseMap.put("phone", savedCustomer.getPhone());

        responseMap.put("address", (savedAddress != null) ? "Địa chỉ tạm thời" : null);
        responseMap.put("accountId", null);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseMap);
    }

    @PutMapping("/{id}")
    public Customer update(@PathVariable int id, @RequestBody Customer customer) {
        customer.setId(id);
        return customerRepository.save(customer);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable int id) {
        customerRepository.deleteById(id);
    }
}