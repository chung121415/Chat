import axios from 'axios';

const API_URL = 'http://localhost:8080/api/category-list';

class CategoryService {
    
    getAllCategories() {
        return axios.get(API_URL);
    }
    
    getCategoryById(id) {
        return axios.get(`${API_URL}/${id}`);
    }
    
    createCategory(category) {
        return axios.post(API_URL, category);
    }
    
    updateCategory(id, categoryDetails) {
        return axios.put(`${API_URL}/${id}`, categoryDetails);
    }
    
    deleteCategory(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
}

export default new CategoryService();