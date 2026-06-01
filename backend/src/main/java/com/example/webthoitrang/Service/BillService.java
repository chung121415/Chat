package com.example.webthoitrang.Service;

import com.example.webthoitrang.DTO.Request.BillRequestDTO;
import com.example.webthoitrang.DTO.Response.BillResponseDTO;
import com.example.webthoitrang.DTO.Response.BillDetailResponseDTO;
import com.example.webthoitrang.DTO.Response.BillHistoryResponseDTO;
import com.example.webthoitrang.DTO.Response.SimpleProductDetailDTO;
import com.example.webthoitrang.Entity.*;
import com.example.webthoitrang.Repository.*;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.regex.Pattern;

@Service
public class BillService {

    @Autowired
    private BillRepository repo;

    @Autowired
    private BillDetailRepository billDetailRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private StaffRepository staffRepository;
    @Autowired
    private PaymentMethodRepository paymentMethodRepository;
    @Autowired
    private ProductDetailRepository productDetailRepository;
    @Autowired
    private VoucherRepository voucherRepository;
    @Autowired
    private BillVoucherRepository billVoucherRepository;
    @Autowired
    private BillHistoryRepository billHistoryRepository;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public Page<BillResponseDTO> getAllBills(Integer status, Integer orderType, String search, Pageable pageable) {
        Specification<Bill> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (orderType != null) {
                predicates.add(cb.equal(root.get("orderType"), orderType));
            }
            if (search != null && !search.trim().isEmpty()) {
                String searchLike = "%" + search.toLowerCase() + "%";
                Join<Bill, Customer> customerJoin = root.join("customer", jakarta.persistence.criteria.JoinType.LEFT);
                Join<Bill, Staff> staffJoin = root.join("staff", jakarta.persistence.criteria.JoinType.LEFT);

                Predicate searchPredicate = cb.or(
                        cb.like(cb.lower(root.get("code")), searchLike),
                        cb.like(cb.lower(customerJoin.get("name")), searchLike),
                        cb.like(cb.lower(root.get("consigneeName")), searchLike),
                        cb.like(cb.lower(root.get("phoneNumber")), searchLike),
                        cb.like(cb.lower(staffJoin.get("name")), searchLike));

                if ("tại quầy".contains(search.toLowerCase())) {
                    predicates.add(cb.or(searchPredicate, cb.equal(root.get("orderType"), 0)));
                } else if ("online".contains(search.toLowerCase())) {
                    predicates.add(cb.or(searchPredicate, cb.equal(root.get("orderType"), 1)));
                } else {
                    predicates.add(searchPredicate);
                }
            }
            query.distinct(true);
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Bill> billPage = repo.findAll(spec, pageable);
        return billPage.map(BillResponseDTO::fromEntity);
    }

    public Bill getBillById(Integer id) {
        return repo.findById(id).orElse(null);
    }

    public Bill getBillByCode(String code) {
        return repo.findByCode(code);
    }

    @Transactional(rollbackFor = Exception.class)
    public Bill createBill(BillRequestDTO billRequestDTO) {
        Bill bill = new Bill();
        String newBillCode = generateBillCode();
        bill.setCode(newBillCode);

        if (billRequestDTO.getCustomer() != null && billRequestDTO.getCustomer().getId() != null) {
            Customer customer = customerRepository.findById(billRequestDTO.getCustomer().getId())
                    .orElseThrow(() -> new RuntimeException(
                            "Không tìm thấy khách hàng với ID: " + billRequestDTO.getCustomer().getId()));
            bill.setCustomer(customer);
            bill.setCustomerId(customer.getId());
        } else {
            bill.setCustomer(null);
            bill.setCustomerId(null);
        }

        if (billRequestDTO.getStaff() != null && billRequestDTO.getStaff().getId() != null) {
            Staff staff = staffRepository.findById(billRequestDTO.getStaff().getId()).orElse(null);
            bill.setStaff(staff);
            bill.setStaffId(staff != null ? staff.getId() : null);
        } else {
            bill.setStaff(null);
            bill.setStaffId(null);
        }

        if (billRequestDTO.getPaymentMethod() != null && billRequestDTO.getPaymentMethod().getId() != null) {
            PaymentMethod paymentMethod = paymentMethodRepository.findById(billRequestDTO.getPaymentMethod().getId())
                    .orElse(null);
            bill.setPaymentMethod(paymentMethod);
            bill.setPaymentMethodId(paymentMethod != null ? paymentMethod.getId() : null);
        } else {
            bill.setPaymentMethod(null);
            bill.setPaymentMethodId(null);
        }

        bill.setGrandTotal(BigDecimal.valueOf(billRequestDTO.getGrandTotal()));
        bill.setSubTotal(BigDecimal.valueOf(billRequestDTO.getSubTotal()));
        bill.setDiscountValue(BigDecimal.valueOf(billRequestDTO.getDiscountValue()));
        bill.setShippingFee(BigDecimal.valueOf(billRequestDTO.getShippingFee()));
        bill.setConsigneeName(billRequestDTO.getConsigneeName());
        bill.setEmail(billRequestDTO.getEmail());
        bill.setPhoneNumber(billRequestDTO.getPhoneNumber());
        bill.setShippingAddress(billRequestDTO.getShippingAddress());

        Integer orderType = billRequestDTO.getOrderType();
        bill.setOrderType(orderType);

        if (orderType != null && orderType == 0) {
            bill.setStatus(5);
        } else {
            bill.setStatus(1);
        }

        bill.setCreateDate(LocalDateTime.now());
        bill.setUpdateDate(LocalDateTime.now());

        Bill savedBill = repo.save(bill);

        createHistory(savedBill, savedBill.getStatus(), "Tạo đơn hàng mới");

        List<Integer> updatedProductIds = new ArrayList<>();
        List<BillDetail> billDetails = new ArrayList<>();
        List<ProductDetail> updatedProductDetails = new ArrayList<>();

        if (billRequestDTO.getBillDetails() != null) {
            for (var detailDTO : billRequestDTO.getBillDetails()) {
                BillDetail billDetail = new BillDetail();
                billDetail.setBill(savedBill);

                if (detailDTO.getProductDetail() != null && detailDTO.getProductDetail().getId() != null) {
                    ProductDetail pd = productDetailRepository.findByIdWithLock(detailDTO.getProductDetail().getId())
                            .orElse(null);
                    if (pd != null) {
                        billDetail.setProductDetail(pd);
                        try {
                            int currentStock = pd.getQuantity();
                            int purchasedQuantity = detailDTO.getQuantity();
                            if (purchasedQuantity > currentStock) {
                                throw new RuntimeException("Sản phẩm " + pd.getCode() + " không đủ hàng.");
                            }
                            int newStock = currentStock - purchasedQuantity;
                            pd.setQuantity(newStock);
                            updatedProductDetails.add(pd);
                            updatedProductIds.add(pd.getId());
                        } catch (Exception e) {
                            throw new RuntimeException("Lỗi cập nhật tồn kho: " + e.getMessage(), e);
                        }
                    }
                }
                billDetail.setQuantity(detailDTO.getQuantity());
                billDetail.setPriceAtPurchase(BigDecimal.valueOf(detailDTO.getPriceAtPurchase()));
                billDetail.setStatus(1);
                billDetails.add(billDetail);
            }

            productDetailRepository.saveAll(updatedProductDetails);
            billDetailRepository.saveAll(billDetails);
        }

        if (billRequestDTO.getVoucherId() != null) {
            Integer voucherId = billRequestDTO.getVoucherId();
            Voucher voucher = voucherRepository.findByIdWithLock(voucherId)
                    .orElseThrow(() -> new RuntimeException("Voucher ID " + voucherId + " không hợp lệ."));

            if (voucher.getQuantity() != null) {
                int currentUsage = (voucher.getUsageCount() == null) ? 0 : voucher.getUsageCount();
                if (currentUsage >= voucher.getQuantity())
                    throw new RuntimeException("Voucher hết lượt.");
            }

            if (savedBill.getCustomerId() != null && savedBill.getCustomerId() != 1) {
                int userUsageCount = billVoucherRepository.countActiveUsageByVoucherAndCustomer(voucher.getId(), savedBill.getCustomerId());
                int limit = voucher.getLimitPerCustomer() != null ? voucher.getLimitPerCustomer() : 1;
                if (userUsageCount >= limit) {
                    throw new RuntimeException("Khách hàng đã sử dụng mã giảm giá này rồi.");
                }
            }

            int newUsageCount = (voucher.getUsageCount() == null ? 0 : voucher.getUsageCount()) + 1;
            voucher.setUsageCount(newUsageCount);
            voucherRepository.save(voucher);
            sendWebSocketUpdateAfterCommit("/topic/vouchers", "VOUCHER_UPDATED");

            BillVoucher billVoucher = new BillVoucher();
            billVoucher.setBill(savedBill);
            billVoucher.setVoucher(voucher);
            billVoucher.setDiscountValue(bill.getDiscountValue());
            billVoucherRepository.save(billVoucher);
        }

        savedBill.setBillDetails(billDetails);

        sendWebSocketUpdateAfterCommit("/topic/new-order", "UPDATE_DASHBOARD");

        if (!updatedProductIds.isEmpty()) {
            String productIdsPayload = updatedProductIds.stream().map(Object::toString)
                    .collect(Collectors.joining(","));
            sendWebSocketUpdateAfterCommit("/topic/stock", productIdsPayload);
        }

        return savedBill;
    }

    private String generateBillCode() {
        Bill latestBill = repo.findTopByOrderByIdDesc();
        if (latestBill == null)
            return "BILL0001";
        String latestCode = latestBill.getCode();
        try {
            int lastNumber = Integer.parseInt(latestCode.substring(4));
            return String.format("BILL%04d", lastNumber + 1);
        } catch (Exception e) {
            return String.format("BILL%04d", latestBill.getId() + 1);
        }
    }

    public Bill updateBill(Bill bill) {
        return repo.save(bill);
    }

    @Transactional
    public Bill updateBillStatus(Integer id, Integer status, String note) {
        Bill bill = repo.findById(id).orElse(null);
        if (bill != null) {
            Integer oldStatus = bill.getStatus();
            
            if ((status == 0 || status == 8 || status == 7) && oldStatus != 0 && oldStatus != 8 && oldStatus != 7) {
                if (bill.getBillDetails() != null) {
                    for (BillDetail detail : bill.getBillDetails()) {
                        ProductDetail pd = detail.getProductDetail();
                        if (pd != null) {
                            pd.setQuantity(pd.getQuantity() + detail.getQuantity());
                            productDetailRepository.save(pd);
                        }
                    }
                }
                
                List<BillVoucher> bvs = billVoucherRepository.findByBill_Id(bill.getId());
                if (bvs != null && !bvs.isEmpty()) {
                    boolean updated = false;
                    for (BillVoucher bv : bvs) {
                        Voucher voucher = bv.getVoucher();
                        if (voucher != null) {
                            int newUsage = Math.max(0, (voucher.getUsageCount() == null ? 0 : voucher.getUsageCount()) - 1);
                            voucher.setUsageCount(newUsage);
                            voucherRepository.save(voucher);
                            updated = true;
                        }
                    }
                    if (updated) {
                        sendWebSocketUpdateAfterCommit("/topic/vouchers", "VOUCHER_UPDATED");
                    }
                }
            }
            bill.setStatus(status);
            bill.setUpdateDate(LocalDateTime.now());
            Bill savedBill = repo.save(bill);
            createHistory(savedBill, status, note);

            List<BillHistory> history = billHistoryRepository.findByBill_Id(id);

            Map<String, Object> payload = new HashMap<>();
            payload.put("id", savedBill.getId());
            payload.put("status", savedBill.getStatus());
            payload.put("createDate", savedBill.getCreateDate());
            payload.put("updateDate", savedBill.getUpdateDate());

            
            payload.put("billHistories", history.stream().map(h -> {
                Map<String, Object> hMap = new HashMap<>();
                hMap.put("status", h.getStatus());
                hMap.put("updateDate", h.getUpdateDate());
                hMap.put("note", h.getNote());
                return hMap;
            }).collect(Collectors.toList()));

            sendWebSocketUpdateAfterCommit("/topic/order/" + id, payload);
            sendWebSocketUpdateAfterCommit("/topic/new-order", "UPDATE_DASHBOARD");
            return savedBill;
        }
        return null;
    }

    private void createHistory(Bill bill, Integer status, String note) {
        BillHistory history = new BillHistory();
        history.setBill(bill);
        history.setStatus(status);
        if (note == null || note.trim().isEmpty()) {
            history.setNote("Cập nhật trạng thái: " + getStatusName(status));
        } else {
            history.setNote(note);
        }
        history.setUpdateDate(LocalDateTime.now());
        billHistoryRepository.save(history);
    }

    private String getStatusName(Integer status) {
        switch (status) {
            case 0:
                return "Hủy đơn hàng";
            case 1:
                return "Chờ xác nhận";
            case 2:
                return "Đã xác nhận";
            case 3:
                return "Chờ vận chuyển";
            case 4:
                return "Đang giao";
            case 5:
                return "Hoàn thành";
            case 6:
                return "Yêu cầu trả hàng";
            case 7:
                return "Giao hàng thất bại";
            case 8:
                return "Trả hàng thành công";
            case 9:
                return "Giao hàng thành công";
            default:
                return "Trạng thái khác";
        }
    }

    public void deleteBill(Integer id) {
        repo.deleteById(id);
    }

    public List<Bill> getBillsByCustomerId(Integer customerId) {
        return repo.findByCustomer_Id(customerId);
    }

    public List<Bill> getBillsByStatus(Integer status) {
        return repo.findByStatus(status);
    }

    public List<Bill> getBillsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return repo.findByCreateDateBetween(startDate, endDate);
    }

    public List<Bill> getBillsByStaffId(Integer staffId) {
        return repo.findByStaff_Id(staffId);
    }

    @Transactional
    public Bill getBillWithDetails(Integer id) {
        Bill bill = getBillById(id);
        if (bill != null) {
            if (bill.getBillDetails() != null) {
                bill.getBillDetails().forEach(detail -> {
                    if (detail.getProductDetail() != null) {
                        if (detail.getProductDetail().getProduct() != null) {
                            detail.getProductDetail().getProduct().getName();
                            if (detail.getProductDetail().getProduct().getMaterial() != null) {
                                detail.getProductDetail().getProduct().getMaterial().getName();
                            }
                        }
                        if (detail.getProductDetail().getColor() != null) {
                            detail.getProductDetail().getColor().getName();
                        }
                        if (detail.getProductDetail().getSize() != null) {
                            detail.getProductDetail().getSize().getName();
                        }
                    }
                });
            }
            if (bill.getCustomer() != null)
                bill.getCustomer().getName();
            if (bill.getStaff() != null)
                bill.getStaff().getName();
            if (bill.getPaymentMethod() != null)
                bill.getPaymentMethod().getName();
            if (bill.getBillHistories() != null)
                bill.getBillHistories().size();
            if (bill.getBillVouchers() != null) {
                bill.getBillVouchers().forEach(bv -> {
                    if (bv.getVoucher() != null) {
                        bv.getVoucher().getCode();
                    }
                });
            }
        }
        return bill;
    }

    @Transactional
    public Bill getBillWithDetailsByCode(String code) {
        Bill bill = getBillByCode(code);
        if (bill != null) {
            if (bill.getBillDetails() != null) {
                bill.getBillDetails().forEach(detail -> {
                    if (detail.getProductDetail() != null) {
                        if (detail.getProductDetail().getProduct() != null) {
                            detail.getProductDetail().getProduct().getName();
                            if (detail.getProductDetail().getProduct().getMaterial() != null) {
                                detail.getProductDetail().getProduct().getMaterial().getName();
                            }
                        }
                        if (detail.getProductDetail().getColor() != null) {
                            detail.getProductDetail().getColor().getName();
                        }
                        if (detail.getProductDetail().getSize() != null) {
                            detail.getProductDetail().getSize().getName();
                        }
                    }
                });
            }
            if (bill.getBillHistories() != null) {
                
                bill.getBillHistories().size();
            }
            if (bill.getCustomer() != null)
                bill.getCustomer().getName();
            if (bill.getStaff() != null)
                bill.getStaff().getName();
            if (bill.getPaymentMethod() != null)
                bill.getPaymentMethod().getName();
            if (bill.getBillVouchers() != null) {
                bill.getBillVouchers().forEach(bv -> {
                    if (bv.getVoucher() != null) {
                        bv.getVoucher().getCode();
                    }
                });
            }
        }
        return bill;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        List<Bill> bills = repo.findBillsForStatistics(startDate, endDate);

        BigDecimal realizedRevenue = BigDecimal.ZERO;
        BigDecimal pendingRevenue = BigDecimal.ZERO;
        BigDecimal shippingRevenue = BigDecimal.ZERO;
        long freeShipOrdersCount = 0;

        BigDecimal revenueOnline = BigDecimal.ZERO;
        BigDecimal revenueInStore = BigDecimal.ZERO;
        BigDecimal revenueCash = BigDecimal.ZERO;
        BigDecimal revenueTransfer = BigDecimal.ZERO;

        Map<String, BigDecimal> dailyTrend = new HashMap<>();

        for (Bill b : bills) {
            LocalDateTime dateToUse = b.getUpdateDate() != null ? b.getUpdateDate() : b.getCreateDate();
            if (dateToUse == null || dateToUse.isBefore(startDate) || dateToUse.isAfter(endDate)) {
                continue;
            }

            Integer status = b.getStatus() != null ? b.getStatus() : 0;
            Integer orderType = b.getOrderType() != null ? b.getOrderType() : 0;
            String pmName = (b.getPaymentMethod() != null) ? b.getPaymentMethod().getName() : "";
            boolean isCash = "Tiền mặt".equalsIgnoreCase(pmName);
            boolean isTransfer = "Chuyển khoản".equalsIgnoreCase(pmName);

            BigDecimal grandTotal = b.getGrandTotal() != null ? b.getGrandTotal() : BigDecimal.ZERO;
            BigDecimal shippingFee = b.getShippingFee() != null ? b.getShippingFee() : BigDecimal.ZERO;
            BigDecimal subTotal = b.getSubTotal() != null ? b.getSubTotal() : BigDecimal.ZERO;

            boolean isRealized = false;
            boolean isPending = false;

            if (orderType == 0) { 
                if (status == 5) {
                    isRealized = true;
                }
            } else if (orderType == 1) { 
                if (isCash) { 
                    if (status == 5) {
                        isRealized = true;
                    }
                } else if (isTransfer) { 
                    if (status == 5) {
                        isRealized = true;
                    } else if (status == 2 || status == 3 || status == 4 || status == 9) {
                        isPending = true;
                    }
                }
            }

            BigDecimal calculatedShipping = BigDecimal.ZERO;
            if (orderType == 1) { 
                if (subTotal.compareTo(BigDecimal.valueOf(1000000)) >= 0) {
                    calculatedShipping = BigDecimal.valueOf(30000);
                } else if (subTotal.compareTo(BigDecimal.valueOf(500000)) >= 0) {
                    calculatedShipping = BigDecimal.valueOf(15000);
                } else {
                    calculatedShipping = shippingFee;
                }
            } else { 
                calculatedShipping = shippingFee;
            }

            if (isRealized) {
                realizedRevenue = realizedRevenue.add(grandTotal);
                shippingRevenue = shippingRevenue.add(calculatedShipping);

                if (orderType == 1) {
                    revenueOnline = revenueOnline.add(grandTotal);
                } else {
                    revenueInStore = revenueInStore.add(grandTotal);
                }

                if (isCash) {
                    revenueCash = revenueCash.add(grandTotal);
                } else if (isTransfer) {
                    revenueTransfer = revenueTransfer.add(grandTotal);
                }

                String dateStr = dateToUse.toLocalDate().toString();
                dailyTrend.put(dateStr, dailyTrend.getOrDefault(dateStr, BigDecimal.ZERO).add(grandTotal));
            } else if (isPending) {
                pendingRevenue = pendingRevenue.add(grandTotal);
                shippingRevenue = shippingRevenue.add(calculatedShipping);

                if (orderType == 1) {
                    revenueOnline = revenueOnline.add(grandTotal);
                }

                if (isCash) {
                    revenueCash = revenueCash.add(grandTotal);
                } else if (isTransfer) {
                    revenueTransfer = revenueTransfer.add(grandTotal);
                }
            } else if (status == 7) {
                shippingRevenue = shippingRevenue.add(calculatedShipping);
            }
        }

        List<Map<String, Object>> revenueByDay = dailyTrend.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("date", entry.getKey());
                    map.put("revenue", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());

        Long newOrdersCount = repo.countNewOrders(startDate, endDate);
        Long newCustomersCount = 0L;
        Long lowStockItemsCount = productDetailRepository.countLowStock(10);
        List<Bill> pendingOrders = repo.findByStatus(1);
        List<Map<String, Object>> topSellingProducts = billDetailRepository.findTopSellingProducts(4);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRevenue", realizedRevenue); 
        stats.put("realizedRevenue", realizedRevenue);
        stats.put("pendingRevenue", pendingRevenue);
        stats.put("shippingRevenue", shippingRevenue);
        stats.put("freeShipOrdersCount", freeShipOrdersCount);

        stats.put("newOrdersCount", newOrdersCount);
        stats.put("newCustomersCount", newCustomersCount);
        stats.put("lowStockItemsCount", lowStockItemsCount);
        stats.put("pendingOrders", pendingOrders.stream()
                .sorted(Comparator.comparing(Bill::getId).reversed())
                .map(BillResponseDTO::fromEntity)
                .collect(Collectors.toList()));
        stats.put("topSellingProducts", topSellingProducts);
        stats.put("revenueByDay", revenueByDay);
        stats.put("revenueOnline", revenueOnline);
        stats.put("revenueInStore", revenueInStore);
        stats.put("revenueCash", revenueCash);
        stats.put("revenueTransfer", revenueTransfer);
        return stats;
    }

    @Transactional
    public List<Bill> getNewOrdersDetail(LocalDateTime startDate, LocalDateTime endDate) {
        List<Bill> bills = repo.findByCreateDateBetween(startDate, endDate).stream()
                .filter(b -> b.getStatus() == 1 && b.getOrderType() == 1)
                .collect(Collectors.toList());
        for (Bill bill : bills) {
            if (bill.getCustomer() != null)
                bill.getCustomer().getName();
            if (bill.getStaff() != null)
                bill.getStaff().getName();
        }
        return bills;
    }

    public Page<BillResponseDTO> getBillsByPhoneNumber(String phoneNumber, Pageable pageable) {
        Page<Bill> billPage = repo.findByPhoneNumberOrderByCreateDateDesc(phoneNumber, pageable);
        return billPage.map(BillResponseDTO::fromEntity);
    }

    @Transactional
    public Bill cancelBill(Integer id, String note) {
        Bill bill = repo.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng"));

        
        if (bill.getStatus() == 0 || bill.getStatus() == 5 || bill.getStatus() == 6) {
            throw new RuntimeException("Không thể hủy đơn hàng đã hoàn thành, đã hủy hoặc đã trả hàng.");
        }

        
        if (bill.getStatus() != 0 && bill.getStatus() != 6) {
            if (bill.getBillDetails() != null) {
                for (BillDetail detail : bill.getBillDetails()) {
                    ProductDetail pd = detail.getProductDetail();
                    if (pd != null) {
                        pd.setQuantity(pd.getQuantity() + detail.getQuantity());
                        productDetailRepository.save(pd);
                    }
                }
            }
            
            List<BillVoucher> bvs = billVoucherRepository.findByBill_Id(bill.getId());
            if (bvs != null && !bvs.isEmpty()) {
                boolean updated = false;
                for (BillVoucher bv : bvs) {
                    Voucher voucher = bv.getVoucher();
                    if (voucher != null) {
                        int newUsage = Math.max(0, (voucher.getUsageCount() == null ? 0 : voucher.getUsageCount()) - 1);
                        voucher.setUsageCount(newUsage);
                        voucherRepository.save(voucher);
                        updated = true;
                    }
                }
                if (updated) {
                    sendWebSocketUpdateAfterCommit("/topic/vouchers", "VOUCHER_UPDATED");
                }
            }
        }

        
        bill.setStatus(0);
        bill.setUpdateDate(LocalDateTime.now());
        Bill savedBill = repo.save(bill);

        
        createHistory(savedBill, 0, note != null ? note : "Khách hàng yêu cầu hủy đơn");

        
        
        List<BillHistory> history = billHistoryRepository.findByBill_Id(id);

        Map<String, Object> payload = new HashMap<>();
        payload.put("id", savedBill.getId());
        payload.put("status", savedBill.getStatus());
        payload.put("createDate", savedBill.getCreateDate());
        payload.put("updateDate", savedBill.getUpdateDate());

        
        
        payload.put("billHistories", history.stream().map(h -> {
            Map<String, Object> hMap = new HashMap<>();
            hMap.put("status", h.getStatus());
            hMap.put("updateDate", h.getUpdateDate());
            hMap.put("note", h.getNote());
            return hMap;
        }).collect(Collectors.toList()));

        sendWebSocketUpdateAfterCommit("/topic/order/" + id, payload);
        sendWebSocketUpdateAfterCommit("/topic/new-order", "UPDATE_DASHBOARD");

        return savedBill;
    }

    @org.springframework.scheduling.annotation.Scheduled(cron = "0 0 * * * ?") 
    @Transactional
    public void autoConfirmCompletedOrders() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(7);
        List<Bill> bills = repo.findByStatus(9);
        for (Bill bill : bills) {
            if (bill.getUpdateDate() != null && bill.getUpdateDate().isBefore(threshold)) {
                updateBillStatus(bill.getId(), 5, "Hệ thống tự động hoàn thành đơn hàng sau 7 ngày giao hàng thành công.");
            }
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