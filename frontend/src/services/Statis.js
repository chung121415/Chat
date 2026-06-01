import axios from 'axios';

const API_URL = 'http://localhost:8080/admin/statis-list';

class StatisticAPI {

  
  getDashboardStatistics(timeType, month = null, year = null) {
    const params = { timeType };
    if (month) params.month = month;
    if (year) params.year = year;
    return axios.get(`${API_URL}/dashboard`, { params });
  }

  
  getDashboardStats() {
    return axios.get(`${API_URL}/stats`);
  }

  
  getRevenueChart(timeType, month = null, year = null) {
    const params = { timeType };
    if (month) params.month = month;
    if (year) params.year = year;
    return axios.get(`${API_URL}/revenue-chart`, { params });
  }
}

export default new StatisticAPI();
