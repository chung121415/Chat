package com.example.webthoitrang.Controller;
import com.example.webthoitrang.DTO.Request.ChangePasswordRequest;
import com.example.webthoitrang.DTO.Request.LoginRequest;
import com.example.webthoitrang.DTO.Response.LoginResponse;
import com.example.webthoitrang.Entity.Account;
import com.example.webthoitrang.Entity.Customer;
import com.example.webthoitrang.Entity.Staff;
import com.example.webthoitrang.Repository.AccountRepository;
import com.example.webthoitrang.Repository.CustomerRepository;
import com.example.webthoitrang.Repository.StaffRepository;
import com.example.webthoitrang.Service.AccountService;
import com.example.webthoitrang.Service.EmailService;
import com.example.webthoitrang.Service.JwtService; 

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;


@RestController
@RequestMapping("/api/account")
public class AccountController {
    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountService accountService;

    @Autowired
    private EmailService emailService;

    
    @Autowired
    private JwtService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        String inputEmail = loginRequest.getEmail();
        String inputPassword = loginRequest.getPassword();
        Account account = null;

        
        Optional<Customer> customerOpt = customerRepository.findByEmail(inputEmail);
        if (customerOpt.isPresent()) {
            Customer customer = customerOpt.get();
            if (customer.getAccountId() != null) {
                account = accountRepository.findById(customer.getAccountId()).orElse(null);
            }
        }

        
        if (account == null) {
            Optional<Staff> staffOpt = staffRepository.findByEmail(inputEmail);
            if (staffOpt.isPresent()) {
                Staff staff = staffOpt.get();
                if (staff.getAccountId() != null) {
                    account = accountRepository.findById(staff.getAccountId()).orElse(null);
                }
            }
        }

        
        if (account == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email không tồn tại trong hệ thống.");
        }

        
        
        if (!inputPassword.equals(account.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Mật khẩu không đúng.");
        }

        
        Integer roleId = account.getRoleId();

        if (roleId == null || (roleId != 1 && roleId != 2 && roleId != 3)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Tài khoản của bạn không có quyền truy cập hệ thống.");
        }

        
        
        
        String jwtToken = jwtService.generateToken(account);

        
        LoginResponse response = new LoginResponse(account, jwtToken); 

        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile/{accountId}")
    public ResponseEntity<?> getUserProfile(@PathVariable Integer accountId) {
        Map<String, Object> profileData = accountService.getAdminProfileData(accountId);

        if (profileData == null) {
            return ResponseEntity.status(404).body("Không tìm thấy thông tin Profile.");
        }
        return ResponseEntity.ok(profileData);
    }

    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, Object> profileData) {
        Integer accountId = (Integer) profileData.get("id");

        if (accountId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Thiếu ID tài khoản để cập nhật."));
        }

        if (accountService.updateAdminProfileData(accountId, profileData)) {
            return ResponseEntity.ok().body(Map.of("message", "Cập nhật thông tin thành công."));
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message", "Cập nhật thông tin thất bại hoặc không tìm thấy hồ sơ liên kết."));
        }
    }


    @GetMapping()
    public List<Account> getAll() {
        return accountRepository.findAll();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        Optional<Staff> staffOpt = staffRepository.findByEmail(email);
        if (staffOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Email này không tồn tại trong hệ thống nhân sự.");
        }
        Staff staff = staffOpt.get();
        if (staff.getAccountId() == null) {
            return ResponseEntity.status(400).body("Nhân viên này chưa được cấp tài khoản hệ thống.");
        }
        Optional<Account> accountOpt = accountRepository.findById(staff.getAccountId());
        if (accountOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Không tìm thấy tài khoản liên kết.");
        }
        String resetToken = UUID.randomUUID().toString();
        String resetLink = "http://localhost:5173/reset-password?token=" + resetToken;
        try {
            String subject = "Yêu cầu đặt lại mật khẩu - Hệ thống Admin";
            String body = "Xin chào " + staff.getName() + ",\n\n"
                    + "Bạn vừa yêu cầu đặt lại mật khẩu.\n"
                    + "Vui lòng nhấn vào link sau để tạo mật khẩu mới:\n"
                    + resetLink + "\n\n"
                    + "Nếu bạn không yêu cầu, vui lòng bỏ qua email này.";
            emailService.sendSimpleEmail(email, subject, body);
            return ResponseEntity.ok(Map.of("message", "Link đặt lại mật khẩu đã được gửi vào email: " + email));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Lỗi khi gửi email: " + e.getMessage());
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mật khẩu xác nhận không khớp."));
        }
        Optional<Account> accountOpt = accountRepository.findById(request.getAccountId());
        if (accountOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("message", "Tài khoản không tồn tại."));
        }
        Account account = accountOpt.get();
        if (!account.getPassword().equals(request.getOldPassword())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mật khẩu hiện tại không đúng."));
        }
        if (request.getNewPassword().equals(request.getOldPassword())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Mật khẩu mới không được trùng với mật khẩu cũ."));
        }
        account.setPassword(request.getNewPassword());
        accountRepository.save(account);
        return ResponseEntity.ok(Map.of("message", "Đổi mật khẩu thành công."));
    }
}