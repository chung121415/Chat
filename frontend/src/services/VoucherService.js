import axios from 'axios';

const API_URL = 'http://localhost:8080/api/voucher';

class VoucherService {

  async getAvailableVouchers(customerId) {
    try {
      const response = await axios.get(`${API_URL}/available/${customerId}`);
      return response.data;
    } catch (error) {
      console.error('Lỗi tải danh sách voucher khả dụng:', error);
      throw error;
    }
  }

  async getAllVouchers() {
    try {
      const response = await axios.get(API_URL);
      return response.data;
    } catch (error) {
      console.error('Lỗi tải danh sách voucher:', error);
      throw error;
    }
  }

  async getVoucherById(id) {
    try {
      const response = await axios.get(`${API_URL}/${id}`);
      return response.data;
    } catch (error) {
      console.error(`Lỗi tải voucher ID ${id}:`, error);
      throw error;
    }
  }

  async createVoucher(voucherData) {
    try {
      const response = await axios.post(API_URL, voucherData);
      return response.data;
    } catch (error) {
      console.error('Lỗi tạo voucher:', error);
      throw error;
    }
  }

  async updateVoucher(id, voucherData) {
    try {
      const response = await axios.put(`${API_URL}/${id}`, voucherData);
      return response.data;
    } catch (error) {
      console.error(`Lỗi cập nhật voucher ID ${id}:`, error);
      throw error;
    }
  }

  async deleteVoucher(id) {
    try {
      const response = await axios.delete(`${API_URL}/${id}`);
      return response.data;
    } catch (error) {
      console.error(`Lỗi xóa voucher ID ${id}:`, error);
      throw error;
    }
  }
}

export default new VoucherService();
