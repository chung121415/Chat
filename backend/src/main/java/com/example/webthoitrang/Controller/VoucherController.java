package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.Voucher;
import com.example.webthoitrang.Service.VoucherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;


@RestController
@RequestMapping("/api/voucher")
public class VoucherController {
    private final VoucherService service;

    public VoucherController(VoucherService service) {
        this.service = service;
    }

    @GetMapping()
    public List<Voucher> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Voucher> getOne(@PathVariable Integer id) {
        Voucher v = service.getById(id);
        if (v == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(v);
    }

    @PostMapping
    public Voucher add(@RequestBody Voucher voucher) {
        return service.save(voucher);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Voucher> update(@PathVariable Integer id, @RequestBody Voucher voucher) {
        if (service.getById(id) == null) {
            return ResponseEntity.notFound().build();
        }
        voucher.setId(id);
        return ResponseEntity.ok(service.save(voucher));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/available/{customerId}")
    public ResponseEntity<List<Voucher>> getAvailableVouchers(@PathVariable Integer customerId) {
        List<Voucher> vouchers = service.getAvailableVouchersForCustomer(customerId);
        return ResponseEntity.ok(vouchers);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(IllegalArgumentException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put("message", ex.getMessage());
        return ResponseEntity.badRequest().body(errors);
    }
}