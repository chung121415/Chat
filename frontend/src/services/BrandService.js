import axios from 'axios';

const API_URL = 'http://localhost:8080/api/brand-list';

class BrandService {
    
    getAllBrands() {
        return axios.get(API_URL);
    }
    
    getBrandById(id) {
        return axios.get(`${API_URL}/${id}`);
    }
    
    createBrand(brand) {
        return axios.post(API_URL, brand);
    }
    
    updateBrand(id, brandDetails) {
        return axios.put(`${API_URL}/${id}`, brandDetails);
    }
    
    deleteBrand(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
}

export default new BrandService();