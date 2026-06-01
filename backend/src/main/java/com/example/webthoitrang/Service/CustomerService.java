package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Customer;
import com.example.webthoitrang.Entity.Account;
import com.example.webthoitrang.Entity.Address;
import com.example.webthoitrang.Repository.CustomerRepository;
import com.example.webthoitrang.Repository.AccountRepository;
import com.example.webthoitrang.Repository.AddressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

@Service
public class CustomerService {
    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AddressRepository addressRepository;

    public java.util.List<Customer> getAll() {
        return customerRepository.findAll();
    }

    public Customer save(Customer staff) {
        return customerRepository.save(staff);
    }

    public void delete(Integer id) {
        customerRepository.deleteById(id);
    }

    public Customer getById(Integer id) {
        return customerRepository.findById(id).orElse(null);
    }

    @Transactional
    public boolean updateCustomerProfile(Integer accountId, Map<String, Object> profileData) {
        Optional<Customer> customerOpt = customerRepository.findByAccountId(accountId);
        if (customerOpt.isEmpty()) {
            return false;
        }

        Customer customer = customerOpt.get();
        Optional<Account> accountOpt = accountRepository.findById(accountId);
        Account account = accountOpt.orElse(null);

        Optional.ofNullable(profileData.get("name")).ifPresent(val -> customer.setName((String) val));
        Optional.ofNullable(profileData.get("phone")).ifPresent(val -> customer.setPhone((String) val));

        if (profileData.containsKey("gender")) {
            Object genderValue = profileData.get("gender");
            Boolean gender = null;
            if (genderValue instanceof Integer) {
                gender = ((Integer) genderValue) == 1;
            } else if (genderValue instanceof String) {
                gender = "1".equals(genderValue) || "true".equalsIgnoreCase((String) genderValue);
            } else if (genderValue instanceof Boolean) {
                gender = (Boolean) genderValue;
            }
            customer.setGender(gender);
        }

        if (profileData.get("birthDate") instanceof String && profileData.get("birthDate") != null) {
            String dateString = (String) profileData.get("birthDate");
            try {
                LocalDate localDate = LocalDate.parse(dateString);
                Date birthDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
                customer.setBirthDate(birthDate);
            } catch (Exception e) {
                System.err.println("Lỗi parse ngày sinh: " + dateString);
                return false;
            }
        }

        if (account != null && profileData.containsKey("avatarUrl")) {
            account.setAvatarUrl((String) profileData.get("avatarUrl"));
            accountRepository.save(account);
        }

        if (account != null && profileData.containsKey("name")) {
            account.setFullName((String) profileData.get("name"));
            accountRepository.save(account);
        }

        customerRepository.save(customer);

        if (profileData.containsKey("addressPayload")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> addressPayload = (Map<String, Object>) profileData.get("addressPayload");
            updateDefaultAddress(addressPayload);
        }

        return true;
    }

    @Transactional
    public boolean updateDefaultAddress(Map<String, Object> addressPayload) {
        if (addressPayload.get("addressId") == null) {
            return false;
        }

        Integer addressId = (Integer) addressPayload.get("addressId");
        Optional<Address> addressOpt = addressRepository.findById(addressId);

        if (addressOpt.isEmpty()) {
            return false;
        }

        Address address = addressOpt.get();

        
        Object provinceIdObj = addressPayload.get("provinceId");
        Object districtIdObj = addressPayload.get("districtId");
        Object wardIdObj = addressPayload.get("wardId");

        address.setProvinceId(provinceIdObj instanceof Number ? ((Number) provinceIdObj).intValue() : null);
        address.setDistrictId(districtIdObj instanceof Number ? ((Number) districtIdObj).intValue() : null);
        address.setWardId(wardIdObj instanceof Number ? ((Number) wardIdObj).intValue() : null);

        Optional.ofNullable(addressPayload.get("detailAddress")).ifPresent(val -> address.setDetailAddress((String) val));

        addressRepository.save(address);
        return true;
    }
}