
import axios from 'axios';

const API_URL = 'http://localhost:8080/api/payment-methods'; 

class PaymentMethodService {
    getActivePaymentMethods() {
        
        return axios.get(API_URL, { params: { status: 1 } });
    }
    getAllPaymentMethods() {
        return axios.get(API_URL);
    }
     getPaymentMethodById(id) {
         return axios.get(`${API_URL}/${id}`);
     }

    
    
}

export default new PaymentMethodService();

