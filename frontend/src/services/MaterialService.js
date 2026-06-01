import axios from 'axios';

const API_URL = 'http://localhost:8080/api/material-list';

class MaterialService {
    getAllMaterials() {
        return axios.get(API_URL);
    }

    createMaterial(material) {
        return axios.post(API_URL, material);
    }
    
    
    getMaterialById(id) {
        return axios.get(`${API_URL}/${id}`);
    }

    
    updateMaterial(id, materialDetails) {
        return axios.put(`${API_URL}/${id}`, materialDetails);
    }

    deleteMaterial(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
}

export default new MaterialService();