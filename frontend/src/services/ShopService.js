import axios from 'axios';

const PUBLIC_API_URL = 'http://localhost:8080/api/public';
const PRODUCT_REVIEW_API_URL = 'http://localhost:8080/api/product-list';
const PAYMENT_API_URL = 'http://localhost:8080/api/v1/payment/vnpay';
const SHIPPING_API_URL = 'http://localhost:8080/api/shipping';

class ShopService {

  getPublicProducts(filters, page = 1, size = 9) {
    const params = {
      page: page,
      size: size
    };

    if (filters.categoryId) {
      params.categoryId = filters.categoryId;
    }
    if (filters.keyword) {
      params.keyword = filters.keyword;
    }
    if (filters.minPrice > 0) {
      params.minPrice = filters.minPrice;
    }
    if (filters.maxPrice < 100000000) {
      params.maxPrice = filters.maxPrice;
    }
    if (filters.sortBy && filters.sortBy !== 'newest') {
      params.sortBy = filters.sortBy;
    }

    const searchParams = new URLSearchParams(params);

    if (filters.colorIds && filters.colorIds.length > 0) {
      filters.colorIds.forEach(id => searchParams.append('colorIds', id));
    }
    if (filters.sizeIds && filters.sizeIds.length > 0) {
      filters.sizeIds.forEach(id => searchParams.append('sizeIds', id));
    }
    if (filters.brandIds && filters.brandIds.length > 0) {
      filters.brandIds.forEach(id => searchParams.append('brandIds', id));
    }

    return axios.get(`${PUBLIC_API_URL}/products`, { params: searchParams });
  }

  getProductById(id) {
    return axios.get(`${PUBLIC_API_URL}/product/${id}`);
  }

  getProductReviews(id) {
    return axios.get(`${PRODUCT_REVIEW_API_URL}/${id}/reviews`);
  }

  getBrands() {
    return axios.get(`${PUBLIC_API_URL}/brands`);
  }

  getCategories() {
    return axios.get(`${PUBLIC_API_URL}/categories`);
  }

  getColors() {
    return axios.get(`${PUBLIC_API_URL}/colors`);
  }

  getSizes() {
    return axios.get(`${PUBLIC_API_URL}/sizes`);
  }

  getPriceRange() {
    return axios.get(`${PUBLIC_API_URL}/products/price-range`);
  }

  applyVoucher(request) {
    return axios.post(`${PUBLIC_API_URL}/voucher/apply`, request);
  }

  placeOrder(orderData) {
    return axios.post(`${PUBLIC_API_URL}/place-order`, orderData);
  }

  createVnpayPayment(paymentRequest) {
    return axios.get(`${PAYMENT_API_URL}/create_payment`, {
      params: {
        amount: paymentRequest.amount,
        orderId: paymentRequest.orderId
      }
    });
  }

  calculateShippingFee(data) {
    return axios.post(`${SHIPPING_API_URL}/calculate-fee`, data);
  }
  getGoshipProvinces() {
    return axios.get(`${SHIPPING_API_URL}/provinces`);
  }
  getGoshipDistricts(cityId) {
    return axios.get(`${SHIPPING_API_URL}/districts/${cityId}`);
  }
  getGoshipWards(districtId) {
    return axios.get(`${SHIPPING_API_URL}/wards/${districtId}`);
  }
}



export default new ShopService();
