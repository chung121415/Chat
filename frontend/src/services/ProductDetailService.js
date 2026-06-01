import axios from 'axios';

const API_URL = 'http://localhost:8080/api/product-detail-list';
const FILE_UPLOAD_API_URL = 'http://localhost:8080/api/files';
class ProductDetailService {
    getAllProductDetail() {
        return axios.get(API_URL);
    }

    getProductDetailId(id) {
        return axios.get(`${API_URL}/${id}`);
    }

    createProductDetail(productDetail) {
        return axios.post(API_URL, productDetail);
    }

    updateProductDetail(id, productDetail) {
        return axios.put(`${API_URL}/${id}`, productDetail);
    }
    softDeleteProductDetail(id) {
        return axios.put(`${API_URL}/delete/${id}`);
    }
    uploadImage(formData) {
        return axios.post(`${FILE_UPLOAD_API_URL}/upload`, formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        });
    }
    
    getProductDetailsByProductId(productId) {
        return axios.get(`${API_URL}/product/${productId}`);
    }

    createMultipleProductDetails(variants) {
        return axios.post(`${API_URL}/batch-create`, variants);
    }
}
export default new ProductDetailService();
