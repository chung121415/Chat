<template>
  <div class="homepage-content-container">
    <div class="carousel-container">
      <div
        class="carousel-slide"
        :style="{ backgroundImage: currentSlide.image }"
      >
        <div class="slide-content">
          <h1>{{ currentSlide.text.toUpperCase() }}</h1>

        </div>
      </div>

      <div class="carousel-dots">
        <span
          v-for="(slide, index) in bannerSlides"
          :key="slide.id"
          :class="{ active: index === currentIndex }"
          @click="goToSlide(index)"
        ></span>
      </div>
    </div>

    <div class="product-section">
      <div class="product-tabs">
        <span
          :class="{ active: currentTab === 'new' }"
          @click="changeTab('new')"
        >
          Sản Phẩm Mới
        </span>
        <span
          :class="{ active: currentTab === 'hot' }"
          @click="changeTab('hot')"
        >
          Bán Chạy
        </span>
      </div>


      <div class="product-carousel-wrapper">
        <button class="carousel-nav prev" @click="scrollProducts('left')">
          <i class="fas fa-chevron-left"></i>
        </button>

        <div class="product-grid-container" ref="productGridContainer">
          <div v-if="loadingProducts" class="loading-state">
            Đang tải sản phẩm...
          </div>
          <div v-else-if="displayedProducts.length === 0" class="empty-state">
            Không có sản phẩm nào để hiển thị trong mục này.
          </div>

          <ProductCard
            v-for="product in displayedProducts"
            :key="product.id"
            :product="product"
          />
        </div>

        <button class="carousel-nav next" @click="scrollProducts('right')">
          <i class="fas fa-chevron-right"></i>
        </button>
      </div>

    </div>

    <div class="full-width-banner" :style="{ backgroundImage: `url(${banner_cta})` }">
      <div class="banner-content">
        <h2>SUMMER ESSENTIALS</h2>
        <br>
        <p>Sản phẩm được yêu thích nhất đã có mặt. Khám phá phong cách mùa hè của bạn.</p>
        <button class="shop-now-btn">MUA NGAY</button>
      </div>
    </div>

    <section class="slogan-section">
      <p class="slogan-main">KẾT NỐI PHONG CÁCH</p>
      <br>
      <p class="slogan-sub">HỢP TÁC CÙNG THƯƠNG HIỆU HÀNG ĐẦU</p>
    </section>

    <div class="brand-showcase">
      <img :src="th1" alt="Thương hiệu 1" class="brand-logo">
      <img :src="th2" alt="Thương hiệu 2" class="brand-logo">
      <img :src="th3" alt="Thương hiệu 3" class="brand-logo">
    </div>

  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue';
import ShopService from '@/services/ShopService.js';
import ProductCard from '@/components/ProductCard.vue';
import { useCartStore } from '@/stores/CartStore.js';

import banner1 from '@/assets/banner/banner1.png';
import banner2 from '@/assets/banner/bg_new_1.jpg';
import banner3 from '@/assets/banner/banner3.png';
import banner4 from '@/assets/banner/bg_new_2.jpg';
import banner_cta from '@/assets/banner/banner5.png';
import th1 from '@/assets/brands/thuonghieu4.png';
import th2 from '@/assets/brands/thuonghieu2.png';
import th3 from '@/assets/brands/thuonghieu3.png';

const cartStore = useCartStore();

const bannerSlides = ref([
  { id: 1, image: `url(${banner1})`, text: 'Smart Casual Collection' },
  { id: 2, image: `url(${banner2})`, text: 'Essential Collection' },
  { id: 3, image: `url(${banner3})`, text: 'Summer Vibes' },
  { id: 4, image: `url(${banner4})`, text: 'Black & White' },
]);

const currentIndex = ref(0);
const intervalTime = 5000;
let intervalId = null;

const currentSlide = computed(() => {
  const slide = bannerSlides.value[currentIndex.value] || { image: '', text: '', chapter: '' };
  if (!slide.chapter) { slide.chapter = `Chapter ${slide.id}`; }
  return slide;
});

const nextSlide = () => { currentIndex.value = (currentIndex.value + 1) % bannerSlides.value.length; };
const goToSlide = (index) => { currentIndex.value = index; resetInterval(); };
const startInterval = () => { if (bannerSlides.value.length > 1) { intervalId = setInterval(nextSlide, intervalTime); } };
const clearIntervalHandler = () => { if (intervalId) { clearInterval(intervalId); intervalId = null; } };
const resetInterval = () => { clearIntervalHandler(); startInterval(); };

const newProducts = ref([]);
const hotProducts = ref([]);
const currentTab = ref('new');
const loadingProducts = ref(false);
const productGridContainer = ref(null);

const fetchNewProducts = async () => {
  loadingProducts.value = true;
  try {
    const response = await ShopService.getPublicProducts(
      { sortBy: 'newest' }, 1, 8
    );
    newProducts.value = response.data.content;
  } catch (error) {
    console.error("[Poloshop] Lỗi khi tải danh sách sản phẩm mới:", error);
    newProducts.value = [];
  } finally {
    loadingProducts.value = false;
  }
};

const fetchHotProducts = async () => {
  if (hotProducts.value.length > 0) return;
  loadingProducts.value = true;
  try {
    const response = await ShopService.getPublicProducts(
      { sortBy: 'name' }, 1, 8
    );
    hotProducts.value = response.data.content;
  } catch (error) {
    console.error("[Poloshop] Lỗi khi tải dữ liệu sản phẩm bán chạy:", error);
    hotProducts.value = [];
  } finally {
    loadingProducts.value = false;
  }
};

const changeTab = (tab) => {
  currentTab.value = tab;
  if (tab === 'hot' && hotProducts.value.length === 0) { fetchHotProducts(); }
}

const displayedProducts = computed(() => {
  if (currentTab.value === 'hot') { return hotProducts.value; }
  return newProducts.value;
});

const scrollProducts = (direction) => {
  const el = productGridContainer.value;
  if (!el) return;

  const scrollAmount = 300;
  const currentScroll = el.scrollLeft;
  const maxScroll = el.scrollWidth - el.clientWidth;

  if (direction === 'left') {
    if (currentScroll <= scrollAmount) {
      el.scrollTo({ left: maxScroll, behavior: 'smooth' });
    } else {
      el.scrollBy({ left: -scrollAmount, behavior: 'smooth' });
    }
  } else {
    if (currentScroll + el.clientWidth >= maxScroll - scrollAmount) {
      el.scrollTo({ left: 0, behavior: 'smooth' });
    } else {
      el.scrollBy({ left: scrollAmount, behavior: 'smooth' });
    }
  }
};

onMounted(() => {
  fetchNewProducts();
  startInterval();
});

onBeforeUnmount(() => {
  clearIntervalHandler();
});
</script>

<style scoped>



.product-section {
  padding: 80px 100px;
  text-align: center;
  background-color: #f8f8f8;
}

.product-grid-container {
  display: grid;
  grid-auto-flow: column;
  grid-auto-columns: minmax(260px, 1fr);
  gap: 20px;
  overflow-x: auto;
  scroll-snap-type: x mandatory;
  -webkit-overflow-scrolling: touch;
  scrollbar-width: none;
  padding-bottom: 20px;
}

.product-grid-container::-webkit-scrollbar {
  display: none;
}

.product-card {
  text-align: left;
  background-color: #ffffff;
  position: relative;
  overflow: hidden;
  padding-top: 0;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  transition: box-shadow 0.3s, transform 0.3s;
  scroll-snap-align: start;
}
.product-card:hover {
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}




.product-carousel-wrapper {
  position: relative;
  width: 100%;
  padding: 0 50px;
  box-sizing: border-box;
}

.product-carousel-wrapper .carousel-nav {
  position: absolute;
  top: 50%;
  transform: translateY(-70%);
  background-color: rgba(255, 255, 255, 0.9);
  border: 1px solid #ddd;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
  box-shadow: 0 2px 5px rgba(0,0,0,0.1);
  transition: background-color 0.3s, border-color 0.3s;
  opacity: 0.8;
}

.product-carousel-wrapper .carousel-nav:hover {
  background-color: #fff;
  border-color: #aaa;
  opacity: 1;
}

.product-carousel-wrapper .carousel-nav.prev {
  left: 0;
}

.product-carousel-wrapper .carousel-nav.next {
  right: 0;
}

.product-carousel-wrapper .carousel-nav i {
  color: #333;
  font-size: 18px;
}





.product-labels {
  position: absolute;
  top: 0;
  left: 0;
  padding: 15px;
  z-index: 5;
}
.label-sale, .label-new, .label-hot {
  display: block;
  font-size: 11px;
  font-weight: bold;
  color: white;
  padding: 3px 6px;
  margin-bottom: 5px;
  letter-spacing: 0.5px;
}
.label-sale {
  background-color: #333;
}
.label-new {
  background-color: #900;
}
.label-hot {
  background-color: #000;
}
.product-image {
  position: relative;
  overflow: hidden;
  background-color: #fff;
}
.product-image img {
  width: 100%;
  display: block;
  transition: transform 0.5s ease;
}
.product-card:hover .product-image img {
  transform: scale(1.05);
}
.product-actions {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  display: flex;
  justify-content: center;
  gap: 10px;
  padding: 15px;
  background-color: rgba(255, 255, 255, 0.8);
  transform: translateY(100%);
  transition: transform 0.3s ease;
}
.product-card:hover .product-actions {
  transform: translateY(0);
}
.product-actions button {
  background-color: #000;
  color: #fff;
  border: none;
  padding: 10px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s;
}
.product-actions button:hover {
  background-color: #555;
}
.product-info {
  padding: 15px;
  background-color: #fff;
}
.product-name {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 5px;
  text-transform: uppercase;
}
.product-price {
  display: flex;
  align-items: center;
  gap: 10px;
}
.price-current {
  font-size: 16px;
  font-weight: 700;
  color: #000;
}
.price-old {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}
.sales-info {
  font-size: 13px;
  font-weight: 600;
  color: #d9534f;
  margin-top: 5px;
}
.loading-state, .empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 50px 0;
  font-size: 16px;
  color: #6b7280;
}



.btn-link {
  display: block;
  text-decoration: none;
}
.carousel-container {
  position: relative;
  width: 100%;
  height: 80vh;
  overflow: hidden;
}
.carousel-slide {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-image 0.8s ease-in-out;
}
.slide-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
}
.slide-content h1 {
  font-size: clamp(30px, 6vw, 100px);
  font-weight: 900;
  color: #fff;
  line-height: 1.2;
  text-shadow:
    1px 1px 0 #8d6e3c,
    2px 2px 0 #b1935c,
    3px 3px 0 #c7a76c,
    4px 4px 5px rgba(0, 0, 0, 0.4);
  margin-bottom: 10px;
}
.collection-chapter {
  font-size: clamp(20px, 2.5vw, 40px);
  font-weight: 700;
  color: #fff;
  background: rgba(0, 0, 0, 0.3);
  padding: 5px 15px;
  display: inline-block;
}
.carousel-dots {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  z-index: 10;
}
.carousel-dots span {
  width: 12px;
  height: 12px;
  margin: 0 6px;
  background-color: rgba(255, 255, 255, 0.5);
  border-radius: 50%;
  cursor: pointer;
  transition: background-color 0.3s;
  border: 1px solid rgba(0, 0, 0, 0.1);
}
.carousel-dots span.active {
  background-color: #fff;
}

.slogan-section {
  text-align: center;
  padding: 60px 20px;
  background-color: #fff;
}
.slogan-main {
  font-size: 36px;
  font-weight: 900;
  color: #000;
  text-transform: uppercase;
  margin-bottom: 10px;
  letter-spacing: 3px;
}
.slogan-sub {
  font-size: 18px;
  font-weight: 500;
  color: #555;
  letter-spacing: 1px;
}

.brand-showcase {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 60px 80px;
  background-color: #f8f8f8;
  gap: 80px;
}
.brand-logo {
  max-width: 300px;
  height: auto;
  width: 100%;
  object-fit: contain;
  filter: grayscale(80%);
  opacity: 0.7;
  transition: all 0.3s ease;
}
.brand-logo:hover {
  filter: grayscale(0%);
  opacity: 1;
}

.product-tabs {
  margin-bottom: 40px;
  border-bottom: 1px solid #eee;
  display: inline-block;
}
.product-tabs span {
  padding: 10px 20px;
  margin: 0 10px;
  font-size: 18px;
  font-weight: 600;
  cursor: pointer;
  color: #888;
  transition: color 0.3s, border-bottom 0.3s;
  display: inline-block;
}
.product-tabs span.active {
  color: #000;
  border-bottom: 3px solid #000;
}

.full-width-banner {
  height: 50vh;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: #fff;
}
.banner-content {
  background-color: rgba(0, 0, 0, 0.4);
  padding: 30px 50px;
}
.banner-content h2 {
  font-size: 48px;
  font-weight: 900;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
}
.banner-content p {
  font-size: 18px;
  margin-bottom: 20px;
}
.shop-now-btn {
  background-color: #fff;
  color: #000;
  border: none;
  padding: 12px 30px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s;
}
.shop-now-btn:hover {
  background-color: #eee;
}
</style>
