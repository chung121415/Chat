import { defineStore } from 'pinia';
import axios from 'axios';

const ADMIN_TOKEN_KEY = 'adminToken';
const ADMIN_USER_KEY = 'adminCurrentUser';

const getInitialAdminUser = () => {
  try {
    const adminUserString = localStorage.getItem(ADMIN_USER_KEY);
    if (adminUserString && adminUserString !== 'undefined') {
      return JSON.parse(adminUserString);
    }
    return null;
  } catch (e) {
    localStorage.removeItem(ADMIN_USER_KEY);
    return null;
  }
};

const getInitialAdminToken = () => {
  const adminToken = localStorage.getItem(ADMIN_TOKEN_KEY);
  if (adminToken && adminToken !== 'undefined') return adminToken;
  return null;
};

export const useAdminAuthStore = defineStore('adminAuth', {
  state: () => ({
    token: getInitialAdminToken(),
    user: getInitialAdminUser(),
    isAuthenticated: !!getInitialAdminToken() && !!getInitialAdminUser(),
  }),

  actions: {
    setToken(token) {
      if (!token) return;

      localStorage.setItem(ADMIN_TOKEN_KEY, token);

      this.token = token;
      this.isAuthenticated = true;
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    },

    setUser(account) {
      if (!account) {
        this.logout();
        return;
      }

      const userToStore = {
        ...account,
        role: 'ADMIN',
      };

      this.user = userToStore;
      localStorage.setItem(ADMIN_USER_KEY, JSON.stringify(userToStore));
      this.isAuthenticated = true;
    },

    logout() {
      this.token = null;
      this.user = null;
      this.isAuthenticated = false;

      localStorage.removeItem(ADMIN_TOKEN_KEY);
      localStorage.removeItem(ADMIN_USER_KEY);

      delete axios.defaults.headers.common['Authorization'];
    },
  },
});

const initialAdminToken = getInitialAdminToken();
if (initialAdminToken) {
  axios.defaults.headers.common['Authorization'] = `Bearer ${initialAdminToken}`;
}
