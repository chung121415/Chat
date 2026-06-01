package com.example.webthoitrang.Controller;

import com.example.webthoitrang.Entity.PaymentMethod;
import com.example.webthoitrang.Service.PaymentMethodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/payment-methods")
public class PaymentMethodController {

    @Autowired
    private PaymentMethodService paymentMethodService;

    @GetMapping
    public ResponseEntity<List<PaymentMethod>> getAllPaymentMethods(@RequestParam(required = false) Integer status) {
        List<PaymentMethod> methods;
        if (status != null) {
            methods = paymentMethodService.findByStatus(status); 
        } else {
            methods = paymentMethodService.getAll();
        }
        return ResponseEntity.ok(methods);
    }

     @GetMapping("/{id}")
     public ResponseEntity<PaymentMethod> getPaymentMethodById(@PathVariable Integer id) {
         Optional<PaymentMethod> methodOpt = paymentMethodService.findById(id);
         return methodOpt.map(ResponseEntity::ok)
                       .orElseGet(() -> ResponseEntity.notFound().build());
     }

    
    
}
