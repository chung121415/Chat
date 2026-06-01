import axios from 'axios';

const API_URL = 'http://localhost:8080/api/bills';

class BillService {
  async getBillsByPhoneNumber(phoneNumber, page = 0, size = 5) {
    try {
      const response = await axios.get(`${API_URL}/phone/${phoneNumber}`, {
        params: { page, size }
      });
      return response.data;
    } catch (error) {
      console.error(error);
      throw error;
    }
  }

  async getBillWithDetailsByCode(code) {
    try {
      const response = await axios.get(`${API_URL}/code/${code}`);
      return response.data;
    } catch (error) {
      console.error(error);
      throw error;
    }
  }

  async cancelBill(id, note = 'Khách hàng hủy đơn') {
    try {
      const response = await axios.patch(`${API_URL}/${id}/cancel`, { note });
      return response.data;
    } catch (error) {
      console.error(error);
      throw error;
    }
  }

  async getAllBills(page = 0, size = 10, sortBy = 'createDate', sortDirection = 'desc', status = 'all', orderType = null, search = '') {
    try {
      const response = await axios.get(API_URL, {
        params: { page, size, sortBy, sortDirection, status, orderType, search }
      });
      return response.data;
    } catch (error) {
      console.error(error);
      throw error;
    }
  }

  async getBillById(id) {
    try {
      const response = await axios.get(`${API_URL}/${id}`);
      return response.data;
    } catch (error) {
      console.error(error);
      throw error;
    }
  }

  async createBill(billData) {
    try {
      const response = await axios.post(API_URL, billData);
      return response.data;
    } catch (error) {
      console.error(error);
      throw error;
    }
  }

  async updateBill(id, billData) {
    try {
      const response = await axios.put(`${API_URL}/${id}`, billData);
      return response.data;
    } catch (error) {
      console.error(error);
      throw error;
    }
  }

  async updateBillStatus(id, status, note = '') {
    try {
      const response = await axios.patch(`${API_URL}/${id}/status`, { status, note });
      return response.data;
    } catch (error) {
      console.error(error);
      throw error;
    }
  }

  async deleteBill(id) {
    try {
      await axios.delete(`${API_URL}/${id}`);
    } catch (error) {
      console.error(error);
      throw error;
    }
  }
}

export default new BillService();
