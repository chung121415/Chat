import axios from 'axios';

const API_URL = 'http://localhost:8080/api/product-list';
const FILE_UPLOAD_API_URL = 'http://localhost:8080/api/files'; 

class ProductService {
    getAllProducts() {
        return axios.get(API_URL);
    }

    getProductById(id) {
        return axios.get(`${API_URL}/${id}`);
    }

    createProduct(product) {
        return axios.post(API_URL, product);
    }

    updateProduct(id, productDetails) {
        return axios.put(`${API_URL}/${id}`, productDetails);
    }

    deleteProduct(id) {
        return axios.delete(`${API_URL}/delete/${id}`);
    }

    uploadImage(formData) {
        return axios.post(`${FILE_UPLOAD_API_URL}/upload`, formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        });
    }

}
export default new ProductService();

