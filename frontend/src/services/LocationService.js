import axios from 'axios';

const http = axios.create();
const API_URL = 'http://localhost:8080/api/locations';

class LocationService {

  getAllProvinces() {
    return http.get(`${API_URL}/provinces`);
  }

  getDistrictsByProvinceId(provinceId) {
    return http.get(`${API_URL}/districts`, { params: { provinceId } });
  }

  getWardsByDistrictId(districtId) {
    return http.get(`${API_URL}/wards`, { params: { districtId } });
  }
}

export default new LocationService();
