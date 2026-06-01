import axios from 'axios';

const API_URL = 'http://localhost:8080/api/color-list';

class ColorService {
  
  getAllColors(params) {
    return axios.get(API_URL, { params });
  }

  createColor(color) {
    return axios.post(API_URL, color);
  }

  getColorById(id) {
    return axios.get(`${API_URL}/${id}`);
  }

  updateColor(id, colorDetails) {
    return axios.put(`${API_URL}/${id}`, colorDetails);
  }

  deleteColor(id) {
    return axios.delete(`${API_URL}/${id}`);
  }
}

export default new ColorService();
