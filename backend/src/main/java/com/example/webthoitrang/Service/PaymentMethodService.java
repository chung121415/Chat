package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.PaymentMethod;
import com.example.webthoitrang.Repository.PaymentMethodRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PaymentMethodService {

    @Autowired
    private PaymentMethodRepository paymentMethodRepository;

    public List<PaymentMethod> getAll() {
        return paymentMethodRepository.findAll();
    }

    public Optional<PaymentMethod> findById(Integer id) {
        return paymentMethodRepository.findById(id);
    }

    
    public List<PaymentMethod> findByStatus(Integer status) {
        return paymentMethodRepository.findByStatus(status);
    }

    public List<PaymentMethod> findActivePaymentMethods() {
        return paymentMethodRepository.findByStatus(1); 
    }

    public PaymentMethod save(PaymentMethod paymentMethod) {
        return paymentMethodRepository.save(paymentMethod);
    }

    public void delete(Integer id) {
        paymentMethodRepository.deleteById(id);
    }
}
