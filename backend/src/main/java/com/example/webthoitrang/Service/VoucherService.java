package com.example.webthoitrang.Service;

import com.example.webthoitrang.Entity.Voucher;
import com.example.webthoitrang.Repository.VoucherRepository;
import com.example.webthoitrang.Repository.BillVoucherRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.HashSet;
import java.util.stream.Collectors;

@Service
public class VoucherService {

    private final VoucherRepository repo;
    private final BillVoucherRepository billVoucherRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public VoucherService(VoucherRepository repo, BillVoucherRepository billVoucherRepository, SimpMessagingTemplate messagingTemplate) {
        this.repo = repo;
        this.billVoucherRepository = billVoucherRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public List<Voucher> getAll() {
        return repo.findAllActiveVouchers();
    }

    @Transactional
    public List<Voucher> getAvailableVouchersForCustomer(Integer customerId) {
        List<Voucher> allVouchers = repo.findAllByCustomerOrPublic(customerId);
        if (customerId != null && customerId != 1) {
            return allVouchers.stream().filter(v -> {
                int activeUsage = billVoucherRepository.countActiveUsageByVoucherAndCustomer(v.getId(), customerId);
                int limit = v.getLimitPerCustomer() != null ? v.getLimitPerCustomer() : 1;
                return activeUsage < limit;
            }).collect(Collectors.toList());
        }
        return allVouchers;
    }

    @Transactional
    public Voucher getById(Integer id) {
        return repo.findByIdWithCustomers(id).orElse(null);
    }

    @Transactional
    public Voucher save(Voucher v) {
        
        if (v.getCode() == null || v.getCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Mã voucher không được để trống.");
        }
        String code = v.getCode().trim().toUpperCase();
        v.setCode(code);

        
        repo.findByCode(code).ifPresent(existing -> {
            if (v.getId() == null || !existing.getId().equals(v.getId())) {
                throw new IllegalArgumentException("Mã voucher đã tồn tại trong hệ thống.");
            }
        });

        if (v.getName() == null || v.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên voucher không được để trống.");
        }

        if (v.getDiscountType() == null || v.getDiscountType().trim().isEmpty()) {
            throw new IllegalArgumentException("Loại giảm giá không được để trống.");
        }

        if (v.getDiscountValue() == null) {
            throw new IllegalArgumentException("Giá trị giảm không được để trống.");
        }

        double val = v.getDiscountValue().doubleValue();
        if ("percent".equalsIgnoreCase(v.getDiscountType())) {
            if (val < 0 || val > 50) {
                throw new IllegalArgumentException("Giảm theo % phải từ 0% đến 50%.");
            }
            if (v.getMaxDiscountAmount() == null || v.getMaxDiscountAmount().doubleValue() <= 0) {
                throw new IllegalArgumentException("Giảm tối đa phải lớn hơn 0 đối với loại giảm giá %.");
            }
        } else if ("fixed".equalsIgnoreCase(v.getDiscountType())) {
            if (val < 0 || val > 500000) {
                throw new IllegalArgumentException("Giảm tiền mặt phải từ 0đ đến 500,000đ.");
            }
        } else {
            throw new IllegalArgumentException("Loại giảm giá không hợp lệ.");
        }

        if (v.getStartDate() == null) {
            throw new IllegalArgumentException("Ngày bắt đầu không được để trống.");
        }
        if (v.getEndDate() == null) {
            throw new IllegalArgumentException("Ngày kết thúc không được để trống.");
        }
        if (v.getEndDate().isBefore(v.getStartDate())) {
            throw new IllegalArgumentException("Ngày kết thúc phải sau hoặc bằng ngày bắt đầu.");
        }

        if (v.getMinOrderAmount() == null || v.getMinOrderAmount().doubleValue() < 0) {
            throw new IllegalArgumentException("Đơn hàng tối thiểu không hợp lệ.");
        }

        if (v.getQuantity() != null && v.getQuantity() <= 0) {
            throw new IllegalArgumentException("Số lượng phát hành phải lớn hơn 0.");
        }

        if (v.getLimitPerCustomer() == null) {
            v.setLimitPerCustomer(1);
        } else if (v.getLimitPerCustomer() <= 0) {
            throw new IllegalArgumentException("Giới hạn sử dụng mỗi khách hàng phải lớn hơn 0.");
        }

        if (v.getVoucherCustomers() != null) {
            v.getVoucherCustomers().forEach(vc -> vc.setVoucher(v));
        } else {
            v.setVoucherCustomers(new HashSet<>());
        }

        Voucher savedVoucher = repo.save(v);
        sendWebSocketUpdateAfterCommit("/topic/vouchers", "VOUCHER_UPDATED");
        return savedVoucher;
    }

    @Transactional
    public void delete(Integer id) {
        Voucher v = repo.findById(id).orElse(null);
        if (v != null) {
            v.setStatus(0);
            repo.save(v);
            sendWebSocketUpdateAfterCommit("/topic/vouchers", "VOUCHER_UPDATED");
        }
    }

    private void sendWebSocketUpdateAfterCommit(String destination, Object payload) {
        if (org.springframework.transaction.support.TransactionSynchronizationManager.isActualTransactionActive()) {
            org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
                new org.springframework.transaction.support.TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        messagingTemplate.convertAndSend(destination, payload);
                    }
                }
            );
        } else {
            messagingTemplate.convertAndSend(destination, payload);
        }
    }
}