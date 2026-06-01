import axios from 'axios';

const API_URL = 'http://localhost:8080/api/staff'; 
class StaffService {
  getAll() {
    return axios.get(API_URL);
  }

  getById(id) {
    return axios.get(`${API_URL}/${id}`);
  }

  save(staff) {
    if (staff.id) {
      return axios.put(`${API_URL}/${staff.id}`, staff);
    } else {
      return axios.post(API_URL, staff);
    }
  }

  delete(id) {
    return axios.delete(`${API_URL}/${id}`);
  }

}

export default new StaffService();
