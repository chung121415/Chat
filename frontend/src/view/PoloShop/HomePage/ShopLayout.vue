<template>
  <div class="pay-page-container">
    <header class="top-bar">
      <div class="promotion-carousel">
        <transition name="fade-slide" mode="out-in">
          <span :key="currentPromoIndex" class="promo-item">
            {{ promoMessages[currentPromoIndex] }}
          </span>
        </transition>
      </div>
    </header>

    <nav class="main-nav">
      <div class="logo-container">
        <router-link :to="{ name: 'HomePage' }" class="logo">
          <img src="@/assets/logo/logo_shop.png" alt="Chatt Logo" class="logo-img" />
        </router-link>
      </div>

      <ul class="menu">
        <li><router-link :to="{ name: 'HomePage' }">Trang chủ</router-link></li>
        <li class="has-dropdown" @mouseenter="showDropdown = true" @mouseleave="showDropdown = false">
          <router-link :to="{ name: 'ProductUser' }">SẢN PHẨM</router-link>
          <div class="dropdown-menu" v-show="showDropdown">
            <div class="menu-column">
              <div class="column-title">ÁO</div>
              <ul>
                <li>Áo Thun</li>
                <li>Áo Sơ Mi</li>
                <li>Áo Khoác</li>
                <li>Áo Hoodie/Sweater</li>
              </ul>
              <div class="column-title mt-4">PHỤ KIỆN</div>
              <ul>
                <li>Mũ/Nón</li>
                <li>Túi Xách</li>
                <li>Vớ</li>
              </ul>
            </div>
            <div class="menu-column">
              <div class="column-title">QUẦN</div>
              <ul>
                <li>Quần Jeans</li>
                <li>Quần Kaki</li>
                <li>Quần Short</li>
                <li>Quần Tây</li>
              </ul>
              <div class="column-title mt-4">KHÁC</div>
              <ul>
                <li>Bộ Sưu Tập Mới</li>
                <li>Sản Phẩm Bán Chạy</li>
                <li>Sale Off</li>
              </ul>
            </div>
            <div class="menu-column images">
              <div class="menu-image" :style="{ backgroundImage: 'url(' + dropdownImage1 + ')' }"></div>
              <div class="menu-image" :style="{ backgroundImage: 'url(' + dropdownImage2 + ')' }"></div>
            </div>
          </div>
        </li>
        <li><router-link :to="{ name: 'ContactList' }">LIÊN HỆ</router-link></li>

        <li><router-link :to="{ name: 'OrderTracking' }">Tra cứu đơn hàng</router-link></li>
      </ul>
      <div class="icons">
        <router-link
          :to="{ name: (userAuthStore.isAuthenticated && userAuthStore.user?.role === 'USER') ? 'UserProfile' : 'LoginUser' }"
        >
          <i class="fas fa-user"></i>
        </router-link>
        <a @click="cartStore.toggleSidebar" class="cart-icon-wrapper">
          <i class="fas fa-shopping-bag"></i>
          <span v-if="cartStore.totalItems > 0" class="cart-count">{{ cartStore.totalItems }}</span>
        </a>

        <div class="search-wrapper" :class="{ active: isSearchOpen }" @click.stop>
          <input
            ref="searchInputRef"
            type="text"
            v-model="searchKeyword"
            placeholder="Tìm kiếm sản phẩm..."
            @keyup.enter="handleSearch"
            @keyup.esc="closeSearch"
            class="search-input"
          />
          <a @click="toggleSearch" class="search-trigger">
            <i class="fas fa-search"></i>
          </a>
        </div>
      </div>
    </nav>

    <main class="router-view-container">
      <router-view />
    </main>

    <footer class="site-footer">
      <div class="footer-grid">
        <div class="footer-column contact-info">
          <h3>LIÊN HỆ</h3>
          <p>
            Chatt - Just Polo <br />
            Địa chỉ: Tòa nhà FPT Polytechnic, 13 phố Phan Tây Nhạc, phường Xuân Phương, TP Hà Nội <br />
            Điện thoại: 034-826-7110<br />
            Email: chungtvph40472@fpt.edu.vn <br />
            Mã số DN: 0123456789
          </p>
        </div>

        <div class="footer-column policy-links">
          <h3>CHÍNH SÁCH</h3>
          <ul>
            <li>Chính sách Đổi & Trả</li>
            <li><router-link :to="{ name: 'GuaranteePolicy' }" class="footer-link">Chính sách Bảo hành</router-link></li>
            <li>Chính sách Bảo mật</li>
            <li>Chính sách Vận chuyển</li>
            <li>Hướng dẫn Mua hàng</li>
          </ul>
        </div>

        <div class="footer-column account-links">
          <h3>TÀI KHOẢN</h3>
          <ul>
            <li>Đăng nhập / Đăng ký</li>
            <li>Lịch sử đơn hàng</li>
            <li>Sản phẩm yêu thích</li>
            <li><router-link :to="{ name: 'OrderTracking' }" class="footer-link">Theo dõi đơn hàng</router-link></li>
            <li>Phiếu quà tặng</li>
          </ul>
        </div>

        <div class="footer-column social-connect">
          <h3>KẾT NỐI VỚI CHÚNG TÔI</h3>
          <div class="social-icons">
            <i class="fab fa-facebook-f"></i>
            <i class="fab fa-instagram"></i>
            <i class="fab fa-youtube"></i>
            <i class="fab fa-tiktok"></i>
          </div>
          <div class="payment-methods">
            <p>Phương thức thanh toán:</p>
            <img
              src="https://img.icons8.com/color/100/null/visa.png"
              alt="Visa"
              style="width: 40px; margin-right: 5px; vertical-align: middle;"
            />
            <img
              src="https://img.icons8.com/color/100/null/mastercard.png"
              alt="Mastercard"
              style="width: 40px; vertical-align: middle;"
            />
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        &copy; 2025 Chatt - Just Polo. All rights reserved.
      </div>
    </footer>

    <CartSidebar />
    <QuickView />

    <AppModal ref="globalModalRef" />
    <AppAlert ref="globalAlertRef" />
  </div>
</template>

<script setup>
import { ref, provide, onMounted, onUnmounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import dropdownImage1 from '@/assets/dropdown/dropdown1.jpg';
import dropdownImage2 from '@/assets/dropdown/dropdown2.jpg';

import { useCartStore } from '@/stores/CartStore.js';
import { useUserAuthStore } from '@/stores/UserAuthStore.js';
import CartSidebar from '@/components/CartSidebar.vue';
import QuickView from '@/components/QuickView.vue';
import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const cartStore = useCartStore();
const userAuthStore = useUserAuthStore();
const router = useRouter();
const route = useRoute();

const isSearchOpen = ref(false);
const searchKeyword = ref('');
const searchInputRef = ref(null);

const toggleSearch = () => {
  if (isSearchOpen.value) {
    if (searchKeyword.value.trim()) {
      handleSearch();
    } else {
      closeSearch();
    }
  } else {
    isSearchOpen.value = true;
    setTimeout(() => {
      if (searchInputRef.value) {
        searchInputRef.value.focus();
      }
    }, 100);
  }
};

const closeSearch = () => {
  isSearchOpen.value = false;
  searchKeyword.value = '';
};

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      name: 'ProductUser',
      query: { keyword: searchKeyword.value.trim() }
    });
  }
};

const handleClickOutside = (event) => {
  if (isSearchOpen.value && searchInputRef.value && !event.target.closest('.search-wrapper')) {
    closeSearch();
  }
};

watch(() => route.query.keyword, (newKeyword) => {
  searchKeyword.value = newKeyword || '';
  if (newKeyword) {
    isSearchOpen.value = true;
  }
}, { immediate: true });
const showDropdown = ref(false);

const globalModalRef = ref(null);
const globalAlertRef = ref(null);

provide('modalRef', globalModalRef);
provide('alertRef', globalAlertRef);


const promoMessages = ref([
  'ĐƠN 500K: TẶNG 2 ĐÔI VỚ CỔ CAO + FREESHIP',
  'ĐƠN 750K: TẶNG TÚI TOTE V2 + FREESHIP',
  'ĐƠN 1 TRIỆU: TẶNG QUÀ TUỲ CHỌN + FREESHIP'
]);
const currentPromoIndex = ref(0);
let promoInterval = null;

onMounted(() => {
  promoInterval = setInterval(() => {
    currentPromoIndex.value = (currentPromoIndex.value + 1) % promoMessages.value.length;
  }, 4000);
  document.addEventListener('click', handleClickOutside);
});

onUnmounted(() => {
  if (promoInterval) clearInterval(promoInterval);
  document.removeEventListener('click', handleClickOutside);
});
</script>

<style scoped>
.footer-link {
  text-decoration: none;
  color: inherit;
  transition: color 0.3s;
}
.footer-column ul li:hover .footer-link {
  color: #fff;
}
.pay-page-container {
  font-family: 'Roboto', sans-serif;
  text-align: center;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.logo-container {
  flex: 1 1 0%;
  display: flex;
  justify-content: flex-start;
  align-items: center;
}
.logo {
  display: flex;
  align-items: center;
  cursor: pointer;
  text-decoration: none;
}
.logo-img {
  max-height: 32px;
  width: auto;
  object-fit: contain;
  transition: all 0.3s;
}
.top-bar {
  background-color: #000000;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 0 !important;
}
.promotion-carousel {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  border-radius: 0 !important;
}
.promo-item {
  color: #ffffff;
  font-size: 0.78rem;
  font-weight: 500;
  letter-spacing: 1.2px;
  text-transform: uppercase;
}


.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}
.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(12px);
}
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}

.main-nav {
  display: flex;
  align-items: center;
  padding: 10px 50px;
  border-bottom: 1px solid #eee;
  position: sticky;
  top: 0;
  background-color: #fff;
  z-index: 1000;
}

.menu {
  display: flex;
  list-style: none;
  padding: 0;
  margin: 0;
  flex: 0 0 auto;
}
.menu li {
  margin: 0 15px;
  font-weight: 600;
  text-transform: uppercase;
  color: #555;
  transition: color 0.3s;
  position: relative;
  padding: 10px 0;
  cursor: pointer;
}
.menu li:hover {
  color: #000;
}
.menu a {
  text-decoration: none;
  color: inherit;
  display: block;
}
.menu li.active-link {
  color: #000;
  border-bottom: 2px solid #000;
  margin-bottom: -2px;
}
.icons {
  flex: 1 1 0%;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 20px;
}
.icons a {
  color: #333;
  font-size: 18px;
  transition: color 0.3s;
  text-decoration: none;
  cursor: pointer;
}
.icons a:hover {
  color: #000;
}
.icons a.active-link {
  color: #000;
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  left: 50%;
  width: 900px;
  height: auto;
  min-height: 400px;
  background-color: #fff;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  border-top: 2px solid #000;
  padding: 30px 40px;
  display: flex;
  justify-content: space-between;
  z-index: 999;
  text-align: left;

  opacity: 0;
  visibility: hidden;
  transform: translate(-50%, 10px);
  transition: opacity 0.3s ease, visibility 0.3s ease, transform 0.3s ease;
  animation: none;
}

.menu li.has-dropdown:hover .dropdown-menu {
  opacity: 1;
  visibility: visible;
  transform: translate(-50%, 0);
}
.dropdown-menu[v-show="true"] {
  opacity: 1;
  visibility: visible;
  transform: translate(-50%, 0);
}

.menu-column {
  flex: 1;
  min-width: 150px;
  padding-right: 20px;
}
.menu-column.images {
  flex: 1.5;
  display: flex;
  gap: 15px;
  align-items: flex-start;
}
.column-title {
  font-size: 16px;
  font-weight: 700;
  color: #000;
  text-transform: uppercase;
  margin-bottom: 15px;
  padding-bottom: 5px;
  letter-spacing: 0.5px;
}
.dropdown-menu ul {
  list-style: none;
  padding: 0;
  margin-bottom: 20px;
}
.dropdown-menu ul li {
  font-size: 14px;
  font-weight: 500;
  color: #555;
  text-transform: none;
  padding: 5px 0;
  margin: 0;
  transition: color 0.2s;
  cursor: pointer;
}
.dropdown-menu ul li:hover {
  color: #000;
  text-decoration: underline;
}
.mt-4 {
  margin-top: 30px;
}
.menu-image {
  width: 48%;
  height: 340px;
  background-size: cover;
  background-position: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.router-view-container {
  flex-grow: 1;
  width: 100%;
}

.site-footer {
  background-color: #333;
  color: #fff;
  padding: 40px 100px 20px;
  font-family: 'Roboto', sans-serif;
}

.footer-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
  padding-bottom: 30px;
  border-bottom: 1px solid #555;
}

.footer-column h3 {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 15px;
  color: #fff;
  text-transform: uppercase;
  text-align: left;
}

.footer-column p {
  font-size: 14px;
  color: #ccc;
  line-height: 1.6;
  text-align: left;
}

.footer-column ul {
  list-style: none;
  padding: 0;
  text-align: left;
}

.footer-column ul li {
  margin-bottom: 8px;
  font-size: 14px;
  color: #ccc;
  cursor: pointer;
  transition: color 0.3s;
}

.footer-column ul li:hover {
  color: #fff;
}

.social-icons {
  text-align: left;
  margin-bottom: 15px;
}
.social-icons i {
  font-size: 20px;
  margin-right: 15px;
  cursor: pointer;
  transition: color 0.3s;
}

.social-icons i:hover {
  color: #eee;
}

.payment-methods {
  text-align: left;
}

.payment-methods p {
  margin: 0 0 5px 0;
  text-align: left;
}
.payment-methods img {
  vertical-align: middle;
}


.footer-bottom {
  text-align: center;
  padding-top: 20px;
  font-size: 13px;
  color: #888;
}

.cart-icon-wrapper {
  position: relative;
}
.cart-count {
  position: absolute;
  top: -8px;
  right: -10px;
  background: #e63946;
  color: white;
  border-radius: 50%;
  width: 18px;
  height: 18px;
  font-size: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
}

.search-wrapper {
  display: inline-flex;
  align-items: center;
  position: relative;
}
.search-input {
  width: 0;
  opacity: 0;
  padding: 6px 0;
  border: none;
  border-bottom: 1.5px solid #333;
  outline: none;
  font-size: 14px;
  font-family: 'Roboto', sans-serif;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: transparent;
}
.search-wrapper.active .search-input {
  width: 200px;
  opacity: 1;
  padding: 6px 10px;
  margin-right: 5px;
}
.search-trigger {
  color: #333;
  font-size: 18px;
  transition: color 0.3s;
  text-decoration: none;
  cursor: pointer;
}
.search-trigger:hover {
  color: #000;
}
</style>
