import axios from 'axios'


const API_BASE_URL = 'http://localhost:8080/api/ai';

export async function askGemini(message) {
  try {
    const res = await axios.post(`${API_BASE_URL}/chat`, {
      message: message
    });

    
    return res.data;
  } catch (error) {
    console.error('Lỗi khi gọi Backend:', error);
    throw new Error('Không thể kết nối với AI thông qua Server.');
  }
}
