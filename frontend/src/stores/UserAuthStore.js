import { defineStore } from 'pinia';
import axios from 'axios';

const USER_TOKEN_KEY = 'userToken';
const USER_CURRENT_USER_KEY = 'shopCurrentUser';

const getInitialUser = () => {
  try {
    const userString = localStorage.getItem(USER_CURRENT_USER_KEY);
    if (userString && userString !== 'undefined') {
      return JSON.parse(userString);
    }
    return null;
  } catch (e) {
    localStorage.removeItem(USER_CURRENT_USER_KEY);
    return null;
  }
};

const getInitialToken = () => {
  const userToken = localStorage.getItem(USER_TOKEN_KEY);
  if (userToken && userToken !== 'undefined') return userToken;
  return null;
};

export const useUserAuthStore = defineStore('userAuth', {
  state: () => ({
    token: getInitialToken(),
    user: getInitialUser(),
    isAuthenticated: !!getInitialToken() && !!getInitialUser(),
  }),

  actions: {
    setToken(token) {
      if (!token) return;

      localStorage.setItem(USER_TOKEN_KEY, token);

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
        role: 'USER',
      };

      this.user = userToStore;
      localStorage.setItem(USER_CURRENT_USER_KEY, JSON.stringify(userToStore));
      this.isAuthenticated = true;
    },

    logout() {
      this.token = null;
      this.user = null;
      this.isAuthenticated = false;

      localStorage.removeItem(USER_TOKEN_KEY);
      localStorage.removeItem(USER_CURRENT_USER_KEY);

      delete axios.defaults.headers.common['Authorization'];
    },
  },
});

const initialUserToken = getInitialToken();
if (initialUserToken) {
  axios.defaults.headers.common['Authorization'] = `Bearer ${initialUserToken}`;
}
