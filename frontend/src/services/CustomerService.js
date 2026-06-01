
import axios from 'axios';

const API_URL = 'http://localhost:8080/api/customers';

class CustomerService {

  getAllCustomers() {
    return axios.get(API_URL);
  }
  addCustomer(customerData) {
    return axios.post(API_URL, customerData);
  }
  searchCustomers(query) {
    return axios.get(`${API_URL}/search`, { params: { query } });
  }

  getProfileByAccountId(accountId) {
    
    return axios.get(`${API_URL}/by-account/${accountId}`);
  }

  getCustomerAddressDetail(accountId) {
    return axios.get(`${API_URL}/address/${accountId}`);
  }

  updateCustomerProfile(data) {
    return axios.put(`${API_URL}/profile`, data);
  }
}

export default new CustomerService();
