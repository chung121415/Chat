

import axios from 'axios';

const http = axios.create();
const API_URL = 'http://localhost:8080/api/account';
const FILE_API_URL = 'http://localhost:8080/api/files'; 

class AccountService {

  getProfileData(accountId) {
    return http.get(`${API_URL}/profile/${accountId}`);
  }

  updateProfileData(data) {
    return http.put(`${API_URL}/profile`, data);
  }

  
  async updateAvatar(file) {
    const formData = new FormData();
    formData.append('file', file);

    
    const response = await http.post(`${FILE_API_URL}/upload`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });

    
    return response.data.url;
  }
}

export default new AccountService();
