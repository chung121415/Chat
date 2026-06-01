package com.example.webthoitrang.Service;

import com.example.webthoitrang.DTO.Request.ApplyVoucherRequestDTO;
import com.example.webthoitrang.DTO.Request.CartItemDTO;
import com.example.webthoitrang.DTO.Request.PlaceOrderRequestDTO;
import com.example.webthoitrang.DTO.Request.ProductFilterDTO;
import com.example.webthoitrang.DTO.Response.PublicProductDTO;
import com.example.webthoitrang.DTO.Response.ProductDetailViewDTO;
import com.example.webthoitrang.DTO.Response.ProductPageDTO;
import com.example.webthoitrang.DTO.Response.VoucherValidationDTO;
import com.example.webthoitrang.Entity.*;
import com.example.webthoitrang.Repository.*;
import jakarta.persistence.criteria.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PublicProductService {

    @Autowired
    private PublicProductRepository publicProductRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ColorRepository colorRepository;
    @Autowired
    private SizeRepository sizeRepository;
    @Autowired
    private BrandRepository brandRepository;
    @Autowired
    private VoucherRepository voucherRepository;
    @Autowired
    private BillRepository billRepository;
    @Autowired
    private BillDetailRepository billDetailRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private ProductDetailRepository productDetailRepository;
    @Autowired
    private PaymentMethodRepository paymentMethodRepository;
    @Autowired
    private BillVoucherRepository billVoucherRepository;
    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public ProductPageDTO getPublicProducts(ProductFilterDTO filters, Pageable pageable) {
        Specification<Product> spec = createProductSpecification(filters);
        Pageable sortedPageable = createPageable(filters, pageable);
        Page<Product> productPage = publicProductRepository.findAll(spec, sortedPageable);

        Page<PublicProductDTO> dtoPage = productPage.map(this::convertToPublicProductDTO);
        return new ProductPageDTO(
                dtoPage.getContent(),
                dtoPage.getTotalPages(),
                dtoPage.getTotalElements()
        );
    }

    private Specification<Product> createProductSpecification(ProductFilterDTO filters) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            Join<Product, ProductDetail> productDetailJoin = root.join("productDetails", JoinType.LEFT);
            predicates.add(builder.equal(root.get("status"), 1));
            predicates.add(builder.equal(productDetailJoin.get("status"), 1));

            if (filters.getCategoryId() != null) {
                predicates.add(builder.equal(root.get("category").get("id"), filters.getCategoryId()));
            }

            if (filters.getBrandIds() != null && !filters.getBrandIds().isEmpty()) {
                predicates.add(root.get("brand").get("id").in(filters.getBrandIds()));
            }

            if (filters.getKeyword() != null && !filters.getKeyword().trim().isEmpty()) {
                String searchPattern = "%" + filters.getKeyword().trim().toLowerCase() + "%";
                predicates.add(builder.like(builder.lower(root.get("name")), searchPattern));
            }

            if (filters.getMinPrice() > 0 || filters.getMaxPrice() > 0) {
                predicates.add(builder.between(productDetailJoin.get("price"), filters.getMinPrice(), filters.getMaxPrice()));
            }
            if (filters.getColorIds() != null && !filters.getColorIds().isEmpty()) {
                predicates.add(productDetailJoin.get("color").get("id").in(filters.getColorIds()));
            }
            if (filters.getSizeIds() != null && !filters.getSizeIds().isEmpty()) {
                predicates.add(productDetailJoin.get("size").get("id").in(filters.getSizeIds()));
            }

            
            String sortBy = filters.getSortBy() != null ? filters.getSortBy() : "newest";
            if ("price-asc".equals(sortBy) || "price-desc".equals(sortBy)) {
                query.distinct(false);
                query.groupBy(root);
                if ("price-asc".equals(sortBy)) {
                    query.orderBy(builder.asc(builder.min(productDetailJoin.get("price"))));
                } else {
                    query.orderBy(builder.desc(builder.min(productDetailJoin.get("price"))));
                }
            } else {
                query.distinct(true);
                if ("name".equals(sortBy)) {
                    query.orderBy(builder.asc(root.get("name")));
                } else {
                    query.orderBy(builder.desc(root.get("id")));
                }
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Pageable createPageable(ProductFilterDTO filters, Pageable pageable) {
        
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.unsorted());
    }

    private PublicProductDTO convertToPublicProductDTO(Product product) {
        PublicProductDTO dto = new PublicProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setImageUrl(product.getImageUrl());

        List<ProductDetail> activeDetails = product.getProductDetails().stream()
                .filter(pd -> pd.getStatus() == 1)
                .collect(Collectors.toList());

        
        ProductDetail bestDetail = null;
        BigDecimal bestPrice = null;

        List<ProductDetail> inStockDetails = activeDetails.stream()
                .filter(pd -> pd.getPrice() != null && pd.getQuantity() > 0)
                .collect(Collectors.toList());

        List<ProductDetail> detailsToEvaluate = inStockDetails.isEmpty() ? activeDetails : inStockDetails;

        for (ProductDetail pd : detailsToEvaluate) {
            if (pd.getPrice() == null) continue;
            BigDecimal price = pd.getPrice();

            if (bestPrice == null || price.compareTo(bestPrice) < 0) {
                bestPrice = price;
                bestDetail = pd;
            }
        }

        if (bestDetail != null) {
            dto.setPrice(bestPrice.longValue());
            dto.setOriginalPrice(bestPrice.longValue());
        } else {
            dto.setPrice(0L);
            dto.setOriginalPrice(0L);
        }

        boolean allOutOfStock = activeDetails.stream()
                .allMatch(pd -> pd.getQuantity() <= 0);
        dto.setOutOfStock(allOutOfStock);

        List<PublicProductDTO.ColorDTO> colorDTOs = activeDetails.stream()
                .map(ProductDetail::getColor)
                .filter(color -> color != null)
                .distinct()
                .map(color -> {
                    PublicProductDTO.ColorDTO colorDTO = new PublicProductDTO.ColorDTO();
                    colorDTO.setId(color.getId());
                    colorDTO.setName(color.getName());
                    colorDTO.setCode(color.getCode());

                    String firstImageUrlForColor = activeDetails.stream()
                            .filter(pd -> pd.getColor() != null && pd.getColor().getId().equals(color.getId()))
                            .flatMap(pd -> pd.getImages().stream().map(Image::getName))
                            .findFirst()
                            .orElse(product.getImageUrl());

                    colorDTO.setImageUrl(firstImageUrlForColor);

                    boolean allVariantsForThisColorOutOfStock = activeDetails.stream()
                            .filter(pd -> pd.getColor() != null && pd.getColor().getId().equals(color.getId()))
                            .allMatch(pd -> pd.getQuantity() <= 0);

                    colorDTO.setOutOfStock(allVariantsForThisColorOutOfStock);

                    return colorDTO;
                })
                .collect(Collectors.toList());

        dto.setColors(colorDTOs);

        
        final ProductDetail finalBestDetail = bestDetail;
        if (finalBestDetail != null) {
            PublicProductDTO.SimpleVariantDTO variantDTO = new PublicProductDTO.SimpleVariantDTO();
            variantDTO.setId(finalBestDetail.getId());

            BigDecimal price = finalBestDetail.getPrice();

            variantDTO.setPrice(price.longValue());
            variantDTO.setOriginalPrice(price.longValue());

            if (finalBestDetail.getColor() != null) {
                variantDTO.setColorId(finalBestDetail.getColor().getId());
                variantDTO.setColorName(finalBestDetail.getColor().getName());
            }
            if (finalBestDetail.getSize() != null) {
                variantDTO.setSizeId(finalBestDetail.getSize().getId());
                variantDTO.setSizeName(finalBestDetail.getSize().getName());
            }

            String imgUrl = finalBestDetail.getImages().stream()
                    .map(Image::getName)
                    .findFirst()
                    .orElse(product.getImageUrl());
            variantDTO.setImageUrl(imgUrl);

            dto.setDefaultVariant(variantDTO);
        }

        return dto;
    }

    public ProductDetailViewDTO getProductDetailViewById(Integer id) {
        Product product = publicProductRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm."));
        return convertToDetailViewDTO(product);
    }

    private ProductDetailViewDTO convertToDetailViewDTO(Product product) {
        ProductDetailViewDTO dto = new ProductDetailViewDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setSku(product.getCode());
        if (product.getBrand() != null) {
            dto.setBrandName(product.getBrand().getName());
        }
        if (product.getMaterial() != null) {
            dto.setMaterialName(product.getMaterial().getName());
        }

        List<ProductDetail> activeDetails = product.getProductDetails().stream()
                .filter(pd -> pd.getStatus() == 1)
                .collect(Collectors.toList());

        List<ProductDetailViewDTO.VariantDTO> variants = activeDetails.stream()
                .map(detail -> {
                    ProductDetailViewDTO.VariantDTO vDto = new ProductDetailViewDTO.VariantDTO();
                    vDto.setId(detail.getId());

                    BigDecimal originalPrice = detail.getPrice() != null ? detail.getPrice() : BigDecimal.ZERO;

                    vDto.setPrice(originalPrice.longValue());
                    vDto.setOriginalPrice(originalPrice.longValue());

                    vDto.setQuantity(detail.getQuantity());
                    vDto.setColorId(detail.getColor() != null ? detail.getColor().getId() : null);
                    vDto.setSizeId(detail.getSize() != null ? detail.getSize().getId() : null);
                    vDto.setOutOfStock(detail.getQuantity() <= 0);
                    vDto.setSku(detail.getCode());

                    List<String> variantImages = detail.getImages().stream()
                            .map(Image::getName)
                            .collect(Collectors.toList());

                    if (variantImages.isEmpty() && product.getImageUrl() != null) {
                        variantImages.add(product.getImageUrl());
                    }
                    vDto.setImages(variantImages);

                    return vDto;
                })
                .collect(Collectors.toList());
        dto.setVariants(variants);

        List<ProductDetailViewDTO.ColorDTO> availableColors = activeDetails.stream()
                .map(ProductDetail::getColor)
                .filter(c -> c != null)
                .distinct()
                .map(color -> {
                    ProductDetailViewDTO.ColorDTO cDto = new ProductDetailViewDTO.ColorDTO();
                    cDto.setId(color.getId());
                    cDto.setName(color.getName());
                    cDto.setCode(color.getCode());
                    return cDto;
                })
                .collect(Collectors.toList());
        dto.setAvailableColors(availableColors);

        List<ProductDetailViewDTO.SizeDTO> availableSizes = activeDetails.stream()
                .map(ProductDetail::getSize)
                .filter(s -> s != null)
                .distinct()
                .map(size -> {
                    ProductDetailViewDTO.SizeDTO sDto = new ProductDetailViewDTO.SizeDTO();
                    sDto.setId(size.getId());
                    sDto.setName(size.getName());
                    return sDto;
                })
                .collect(Collectors.toList());
        dto.setAvailableSizes(availableSizes);

        return dto;
    }

    @Transactional(rollbackFor = Exception.class)
    public Bill placeOnlineOrder(PlaceOrderRequestDTO request) throws Exception {

        Customer customerEntity = null;
        String requestEmail = request.getCustomer().getEmail();
        String requestName = request.getCustomer().getName();
        String requestPhone = request.getCustomer().getPhone();
        Integer accountId = request.getCustomer().getAccountId();

        if (accountId != null) {
            Optional<Customer> optCustomer = customerRepository.findByAccountId(accountId);
            if (optCustomer.isPresent()) {
                customerEntity = optCustomer.get();
            }
        }

        if (customerEntity == null) {
            Optional<Customer> optCustomer = customerRepository.findByEmail(requestEmail);
            if (optCustomer.isPresent()) {
                customerEntity = optCustomer.get();
            }
        }

        if (customerEntity != null) {
            customerEntity.setName(requestName);
            customerEntity.setPhone(requestPhone);
            if (customerEntity.getAccountId() == null && accountId != null) {
                customerEntity.setAccountId(accountId);
            }
            customerEntity = customerRepository.save(customerEntity);
        } else {
            customerEntity = new Customer();
            customerEntity.setName(requestName);
            customerEntity.setPhone(requestPhone);
            customerEntity.setEmail(requestEmail);
            customerEntity.setStatus(1);
            customerEntity.setAccountId(accountId);
            customerEntity = customerRepository.save(customerEntity);
        }

        Bill bill = new Bill();
        bill.setCustomerId(customerEntity.getId());
        bill.setConsigneeName(requestName);
        bill.setPhoneNumber(requestPhone);
        bill.setEmail(requestEmail);
        bill.setShippingAddress(request.getCustomer().getAddress());
        bill.setCode("HD" + System.currentTimeMillis());
        bill.setSubTotal(request.getSubtotal());
        bill.setShippingFee(request.getShippingFee());
        bill.setDiscountValue(request.getDiscount());
        bill.setGrandTotal(request.getTotal());
        bill.setCreateDate(LocalDateTime.now());
        bill.setUpdateDate(LocalDateTime.now());
        bill.setStatus(1);
        bill.setOrderType(1);

        String paymentMethodName = request.getPaymentMethod().equals("cod") ? "Tiền mặt" : "Chuyển khoản";
        PaymentMethod pm = paymentMethodRepository.findByName(paymentMethodName)
                .orElseThrow(() -> new Exception("Phương thức thanh toán không hợp lệ: " + paymentMethodName));
        bill.setPaymentMethodId(pm.getId());

        if (request.getPaymentMethod().equals("cod") && customerEntity != null) {
            long activeCodCount = billRepository.countActiveCodBills(customerEntity.getId(), pm.getId());
            if (activeCodCount >= 3) {
                throw new Exception("Tài khoản của bạn đã đạt giới hạn tối đa 3 đơn hàng thanh toán bằng COD chưa hoàn thành.");
            }
        }

        Voucher appliedVoucher = null;
        if (request.getVoucherCode() != null && !request.getVoucherCode().isEmpty()) {
            Voucher voucher = voucherRepository.findByCodeWithLock(request.getVoucherCode())
                    .orElseThrow(() -> new Exception("Mã giảm giá không tồn tại hoặc đã bị xóa."));

            if (voucher.getStatus() != 1) {
                throw new Exception("Mã giảm giá này hiện không còn khả dụng.");
            }

            BigDecimal currentActualDiscount = calculateActualDiscount(voucher, request.getSubtotal());
            if (currentActualDiscount.compareTo(request.getDiscount()) != 0) {
                throw new Exception("Thông tin chương trình giảm giá đã thay đổi. Vui lòng áp dụng lại mã.");
            }

            int currentUsage = (voucher.getUsageCount() == null) ? 0 : voucher.getUsageCount();
            if (voucher.getQuantity() != null && currentUsage >= voucher.getQuantity()) {
                throw new Exception("Mã giảm giá đã hết lượt sử dụng.");
            }

            if (customerEntity != null && customerEntity.getId() != 1) {
                int userUsageCount = billVoucherRepository.countActiveUsageByVoucherAndCustomer(voucher.getId(), customerEntity.getId());
                int limit = voucher.getLimitPerCustomer() != null ? voucher.getLimitPerCustomer() : 1;
                if (userUsageCount >= limit) {
                    throw new Exception("Bạn đã sử dụng mã giảm giá này rồi.");
                }
            }

            voucher.setUsageCount(currentUsage + 1);
            voucherRepository.save(voucher);
            sendWebSocketUpdateAfterCommit("/topic/vouchers", "VOUCHER_UPDATED");
            appliedVoucher = voucher;
        }

        Bill savedBill = billRepository.save(bill);

        if (appliedVoucher != null) {
            BillVoucher billVoucher = new BillVoucher();
            billVoucher.setBill(savedBill);
            billVoucher.setVoucher(appliedVoucher);
            billVoucher.setDiscountValue(savedBill.getDiscountValue());
            billVoucherRepository.save(billVoucher);
        }

        List<ProductDetail> updatedProductDetails = new ArrayList<>();
        List<BillDetail> billDetails = new ArrayList<>();

        for (CartItemDTO item : request.getItems()) {
            ProductDetail productDetail = productDetailRepository.findByIdWithLock(item.getVariantId())
                    .orElseThrow(() -> new Exception("Không tìm thấy sản phẩm chi tiết ID: " + item.getVariantId()));

            if (productDetail.getQuantity() < item.getQuantity()) {
                throw new Exception("Sản phẩm " + productDetail.getProduct().getName() + " không đủ số lượng.");
            }

            productDetail.setQuantity(productDetail.getQuantity() - item.getQuantity());
            updatedProductDetails.add(productDetail);

            BillDetail billDetail = BillDetail.builder()
                    .bill(savedBill)
                    .productDetail(productDetail)
                    .quantity(item.getQuantity())
                    .priceAtPurchase(item.getPrice())
                    .status(1)
                    .build();
            billDetails.add(billDetail);
        }

        productDetailRepository.saveAll(updatedProductDetails);
        billDetailRepository.saveAll(billDetails);

        sendWebSocketUpdateAfterCommit("/topic/new-order", "UPDATE_DASHBOARD");

        return savedBill;
    }

    private BigDecimal calculateActualDiscount(Voucher v, BigDecimal subtotal) {
        BigDecimal amount = BigDecimal.ZERO;
        String type = v.getDiscountType();
        boolean isPercent = type != null && (type.equalsIgnoreCase("PERCENT") || type.equalsIgnoreCase("PERCENTAGE") || type.contains("%"));

        if (isPercent) {
            amount = subtotal.multiply(v.getDiscountValue()).divide(BigDecimal.valueOf(100));
            if (v.getMaxDiscountAmount() != null && amount.compareTo(v.getMaxDiscountAmount()) > 0) {
                amount = v.getMaxDiscountAmount();
            }
        } else {
            amount = v.getDiscountValue();
        }
        return amount.compareTo(subtotal) > 0 ? subtotal : amount;
    }

    public VoucherValidationDTO applyVoucher(ApplyVoucherRequestDTO request) {
        Optional<Voucher> voucherOpt = voucherRepository.findByCode(request.getCode());

        if (voucherOpt.isEmpty()) {
            return new VoucherValidationDTO("Mã voucher không tồn tại.");
        }

        Voucher voucher = voucherOpt.get();
        LocalDate today = LocalDate.now();

        if (voucher.getStatus() != 1) {
            return new VoucherValidationDTO("Mã voucher không hoạt động.");
        }

        if (voucher.getStartDate() != null && today.isBefore(voucher.getStartDate())) {
            return new VoucherValidationDTO("Mã voucher chưa đến ngày sử dụng.");
        }

        if (voucher.getEndDate() != null && today.isAfter(voucher.getEndDate())) {
            return new VoucherValidationDTO("Mã voucher đã hết hạn.");
        }

        if (voucher.getQuantity() != null && voucher.getUsageCount() >= voucher.getQuantity()) {
            return new VoucherValidationDTO("Mã voucher đã hết lượt sử dụng.");
        }

        if (request.getCustomerId() != null && request.getCustomerId() != 1) {
            int userUsageCount = billVoucherRepository.countActiveUsageByVoucherAndCustomer(voucher.getId(), request.getCustomerId());
            int limit = voucher.getLimitPerCustomer() != null ? voucher.getLimitPerCustomer() : 1;
            if (userUsageCount >= limit) {
                return new VoucherValidationDTO("Bạn đã sử dụng mã giảm giá này rồi.");
            }
        }

        if (voucher.getMinOrderAmount() != null && request.getCartTotal().compareTo(voucher.getMinOrderAmount()) < 0) {
            String minAmount = String.format("%,.0f", voucher.getMinOrderAmount()) + "đ";
            return new VoucherValidationDTO("Chỉ áp dụng cho đơn hàng từ " + minAmount + ".");
        }

        BigDecimal discountAmount = calculateActualDiscount(voucher, request.getCartTotal());
        String type = voucher.getDiscountType();
        boolean isPercent = type != null && (type.equalsIgnoreCase("PERCENT") || type.equalsIgnoreCase("PERCENTAGE") || type.contains("%"));

        VoucherValidationDTO response = new VoucherValidationDTO();
        response.setDiscountAmount(discountAmount);
        response.setMessage("Áp dụng voucher thành công!");
        response.setVoucherCode(voucher.getCode());
        response.setDiscountValue(voucher.getDiscountValue());
        response.setDiscountType(isPercent ? "PERCENT" : "AMOUNT");

        return response;
    }

    public List<?> getAvailableCategories() {
        return categoryRepository.findByStatus(1);
    }

    public List<?> getAvailableBrands() {
        return brandRepository.findByStatus(1);
    }

    public List<?> getAvailableColors() {
        return colorRepository.findByStatus(1);
    }

    public List<?> getAvailableSizes() {
        return sizeRepository.findByStatus(1);
    }

    public Map<String, Long> getPriceRange() {
        return Map.of("min", 0L, "max", 50000000L);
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