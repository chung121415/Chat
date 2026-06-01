import axios from 'axios';

const API_URL = 'http://localhost:8080/api/image-list';

class ImageService {
    
    getAllImages() {
        return axios.get(API_URL);
    }
    
    getImageById(id) {
        return axios.get(`${API_URL}/${id}`);
    }
    
    createImage(image) {
        return axios.post(API_URL, image);
    }
    
    updateImage(id, imageDetails) {
        return axios.put(`${API_URL}/${id}`, imageDetails);
    }
    
    deleteImage(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
    getFirstImageByDetailId(detailId) {
        return axios.get(`${API_URL}/first-image/by-product-detail/${detailId}`);
    }

    getImagesByDetailId(detailId) {
        return axios.get(`${API_URL}/by-product-detail/${detailId}`);
    }
}

export default new ImageService();