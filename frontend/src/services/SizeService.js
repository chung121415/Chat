import axios from 'axios';

const API_URL = 'http://localhost:8080/api/size-list';

class SizeService {
    
    getAllSizes() {
        return axios.get(API_URL);
    }
    
    getSizeById(id) {
        return axios.get(`${API_URL}/${id}`);
    }
    
    createSize(size) {
        return axios.post(API_URL, size);
    }
    
    updateSize(id, sizeDetails) {
        return axios.put(`${API_URL}/${id}`, sizeDetails);
    }
    
    deleteSize(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
}

export default new SizeService();