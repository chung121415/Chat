package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Account;
import com.example.webthoitrang.Entity.Staff;
import com.example.webthoitrang.Entity.Role;
import com.example.webthoitrang.Repository.AccountRepository;
import com.example.webthoitrang.Repository.StaffRepository;
import com.example.webthoitrang.Repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.io.File;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private StaffRepository staffRepository;
    @Autowired
    private RoleRepository roleRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Map<String, Object> getAdminProfileData(Integer accountId) {
        Optional<Account> accountOpt = accountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            return null;
        }
        Account account = accountOpt.get();

        Map<String, Object> profile = new HashMap<>();

        profile.put("id", account.getId());
        profile.put("userName", account.getEmail()); 
        profile.put("avatarUrl", account.getAvatarUrl());

        
        profile.put("roleName", account.getRole().getName());

        Optional<Staff> staffOpt = staffRepository.findByAccountId(account.getId());

        if (staffOpt.isPresent()) {
            Staff staff = staffOpt.get();
            profile.put("name", staff.getName());
            profile.put("code", staff.getCode());
            profile.put("phoneNumber", staff.getPhoneNumber());
            profile.put("email", staff.getEmail());
            profile.put("gender", staff.getGender());
            if (staff.getBirthDate() != null) {
                profile.put("birthDate", staff.getBirthDate().format(DATE_FORMATTER));
            } else {
                profile.put("birthDate", null);
            }
        } else {
            profile.put("name", account.getFullName() != null ? account.getFullName() : account.getEmail());
            profile.put("code", "ACC" + account.getId());
            profile.put("phoneNumber", "---");
            profile.put("email", account.getEmail());
            profile.put("gender", true);
            profile.put("birthDate", "2000-01-01");
        }

        return profile;
    }

    @Transactional
    public boolean updateAdminProfileData(Integer accountId, Map<String, Object> profileData) {
        Optional<Account> accountOpt = accountRepository.findById(accountId);
        if (accountOpt.isEmpty()) {
            return false;
        }
        Account account = accountOpt.get();

        Optional<Staff> staffOpt = staffRepository.findByAccountId(account.getId());
        if (staffOpt.isEmpty()) {
            return false;
        }

        Staff staff = staffOpt.get();

        Optional.ofNullable(profileData.get("name")).ifPresent(val -> staff.setName((String) val));
        Optional.ofNullable(profileData.get("email")).ifPresent(val -> staff.setEmail((String) val));
        Optional.ofNullable(profileData.get("phoneNumber")).ifPresent(val -> staff.setPhoneNumber((String) val));

        Optional.ofNullable(profileData.get("avatarUrl")).ifPresent(val -> account.setAvatarUrl((String) val));

        if (profileData.containsKey("gender")) {
            staff.setGender((Boolean) profileData.get("gender"));
        }

        if (profileData.get("birthDate") instanceof String && profileData.get("birthDate") != null) {
            String dateString = (String) profileData.get("birthDate");
            try {
                LocalDate birthDate = LocalDate.parse(dateString, DATE_FORMATTER);
                staff.setBirthDate(birthDate);
            } catch (Exception e) {
                System.err.println("Lỗi parse ngày sinh: " + dateString);
                return false;
            }
        }

        staffRepository.save(staff);

        if (profileData.containsKey("name")) {
            account.setFullName((String) profileData.get("name"));
        }
        accountRepository.save(account);

        return true;
    }

}