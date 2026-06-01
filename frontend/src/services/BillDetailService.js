import axios from 'axios';

const API_URL = 'http://localhost:8080/api/bill-details';

class BillDetailService {

  
  async getAllBillDetails() {
    try {
      const response = await axios.get(API_URL);
      return response.data;
    } catch (error) {
      console.error('Error fetching bill details:', error);
      throw error;
    }
  }

  
  async getBillDetailById(id) {
    try {
      const response = await axios.get(`${API_URL}/${id}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bill detail ${id}:`, error);
      throw error;
    }
  }

  
  async getBillDetailsByBillId(billId) {
    try {
      const response = await axios.get(`${API_URL}/bill/${billId}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bill details for bill ${billId}:`, error);
      throw error;
    }
  }

  
  async getBillDetailsByProductDetailId(productDetailId) {
    try {
      const response = await axios.get(`${API_URL}/product-detail/${productDetailId}`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bill details for product detail ${productDetailId}:`, error);
      throw error;
    }
  }

  
  async createBillDetail(billDetailData) {
    try {
      const response = await axios.post(API_URL, billDetailData);
      return response.data;
    } catch (error) {
      console.error('Error creating bill detail:', error);
      throw error;
    }
  }

  
  async createMultipleBillDetails(billDetailsData) {
    try {
      const response = await axios.post(`${API_URL}/batch`, billDetailsData);
      return response.data;
    } catch (error) {
      console.error('Error creating multiple bill details:', error);
      throw error;
    }
  }

  
  async updateBillDetail(id, billDetailData) {
    try {
      const response = await axios.put(`${API_URL}/${id}`, billDetailData);
      return response.data;
    } catch (error) {
      console.error(`Error updating bill detail ${id}:`, error);
      throw error;
    }
  }

  
  async updateBillDetailStatus(id, status) {
    try {
      
      const response = await axios.patch(`${API_URL}/${id}/status`, status, {
        headers: { 'Content-Type': 'application/json' }
      });
      return response.data;
    } catch (error) {
      console.error(`Error updating bill detail status ${id}:`, error);
      throw error;
    }
  }

  
  async updateBillDetailQuantity(id, quantity) {
    try {
      
      const response = await axios.patch(`${API_URL}/${id}/quantity`, quantity, {
        headers: { 'Content-Type': 'application/json' }
      });
      return response.data;
    } catch (error) {
      console.error(`Error updating bill detail quantity ${id}:`, error);
      throw error;
    }
  }

  
  async deleteBillDetail(id) {
    try {
      await axios.delete(`${API_URL}/${id}`);
    } catch (error) {
      console.error(`Error deleting bill detail ${id}:`, error);
      throw error;
    }
  }

  
  async deleteMultipleBillDetails(ids) {
    try {
      
      await axios.delete(`${API_URL}/batch`, { data: ids });
    } catch (error) {
      console.error('Error deleting multiple bill details:', error);
      throw error;
    }
  }

  
  async getBillDetailsSummary(billId) {
    try {
      const response = await axios.get(`${API_URL}/bill/${billId}/summary`);
      return response.data;
    } catch (error) {
      console.error(`Error fetching bill details summary for bill ${billId}:`, error);
      throw error;
    }
  }

  
  async isProductDetailInBills(productDetailId) {
    try {
      const response = await axios.get(`${API_URL}/product-detail/${productDetailId}/exists`);
      return response.data;
    } catch (error) {
      console.error(`Error checking product detail ${productDetailId} in bills:`, error);
      throw error;
    }
  }

  
  async getTopSellingProducts(limit = 10) {
    try {
      const response = await axios.get(`${API_URL}/top-selling`, {
        params: { limit }
      });
      return response.data;
    } catch (error) {
      console.error('Error fetching top selling products:', error);
      throw error;
    }
  }
}

export default new BillDetailService();
