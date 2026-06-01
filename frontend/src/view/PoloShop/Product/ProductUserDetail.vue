<template>
  <div class="product-page">
    <div class="container" v-if="loading">
      <div class="loading-state">
        <p>Đang tải dữ liệu sản phẩm...</p>
      </div>
    </div>

    <div class="container" v-else-if="product">
      <div class="product-section">
        <div class="product-gallery">
          <div class="main-image-wrapper">
            <img :src="mainImage" :alt="product.name" class="main-image" />
            <button class="gallery-nav left" @click="prevImage" v-if="currentImages.length > 1"><i class="fa-solid fa-chevron-left"></i></button>
            <button class="gallery-nav right" @click="nextImage" v-if="currentImages.length > 1"><i class="fa-solid fa-chevron-right"></i></button>
          </div>

          <div class="thumbnails-container" v-if="currentImages.length > 0">
            <button class="thumb-nav left" @click="scrollThumbs(-1)" v-if="currentImages.length > 4"><i class="fa-solid fa-chevron-left"></i></button>
            <div class="thumbnails" ref="thumbnailsRef">
              <img
                v-for="(thumb, i) in currentImages"
                :key="i"
                :src="thumb"
                @click="setMainImage(thumb)"
                :class="{ active: mainImage === thumb }"
                :alt="`Thumbnail ${i + 1}`"
              />
            </div>
            <button class="thumb-nav right" @click="scrollThumbs(1)" v-if="currentImages.length > 4"><i class="fa-solid fa-chevron-right"></i></button>
          </div>
        </div>

        <div class="product-details">
          <h1 class="product-title">{{ product.name }}</h1>

          <div class="sku-info-line">
            <span>Mã sản phẩm: <strong>{{ cleanSku(selectedVariant.sku) }}</strong></span>
            <span class="divider">|</span>
            <span>Tình trạng:
              <strong :class="selectedVariant.isOutOfStock ? 'out-stock' : 'in-stock'">
                {{ selectedVariant.isOutOfStock ? 'Hết hàng' : 'Còn hàng' }}
              </strong>
            </span>
            <span class="divider">|</span>
            <span>Thương hiệu: <strong>{{ product.brandName }}</strong></span>
          </div>

          <div class="price-section">
            <span class="current-price">{{ formatPrice(selectedVariant.price) }}</span>
            <span class="original-price" v-if="selectedVariant.originalPrice > selectedVariant.price">
              {{ formatPrice(selectedVariant.originalPrice) }}
            </span>
            <span class="discount-badge" v-if="selectedVariant.originalPrice > selectedVariant.price">
              -{{ Math.round((selectedVariant.originalPrice - selectedVariant.price) * 100 / selectedVariant.originalPrice) }}%
            </span>
          </div>

          <div class="option-block size-options">
            <label class="option-label">Kích Thước</label>
            <div class="option-buttons">
              <button
                v-for="size in product.availableSizes"
                :key="size.id"
                :class="{ selected: selectedSizeId === size.id, 'out-of-stock-option': !isSizeAvailableForSelectedColor(size.id) }"
                @click="selectSize(size.id)"
                :disabled="!isSizeAvailableForSelectedColor(size.id)"
              >
                {{ size.name }}
              </button>
            </div>
          </div>

          <div class="option-block color-options">
            <label class="option-label">Màu Sắc: <strong class="selected-option-value">{{ selectedColorName }}</strong></label>
            <div class="option-buttons color-swatches">
              <button
                v-for="color in product.availableColors"
                :key="color.id"
                :class="{ selected: selectedColorId === color.id, 'out-of-stock-option': !isColorAvailableForSelectedSize(color.id) }"
                @click="selectColor(color.id)"
                :disabled="!isColorAvailableForSelectedSize(color.id)"
                :title="color.name"
                :style="{ backgroundColor: color.code || 'grey' }"
                class="swatch-square"
              >
                <span v-if="!isColorAvailableForSelectedSize(color.id)" class="slash-overlay"></span>
              </button>
            </div>
          </div>

          <p class="size-guide-link">
            <i class="fa-solid fa-ruler-combined"></i>
            <a href="#" @click.prevent="showSizeGuide = !showSizeGuide">Hướng dẫn chọn size</a>
          </p>
          <div v-if="showSizeGuide" class="size-guide-content">
            <p class="size-guide-intro">Vui lòng tham khảo bảng dưới đây để chọn kích thước phù hợp nhất:</p>
            <div class="size-table-wrapper">
              <table class="size-table">
                <thead>
                <tr>
                  <th>SIZE</th>
                  <th>CHIỀU CAO</th>
                  <th>CÂN NẶNG</th>
                </tr>
                </thead>
                <tbody>
                <tr><td>M</td><td>1m60 - 1m73</td><td>55kg - 65kg</td></tr>
                <tr><td>L</td><td>1m60 - 1m80</td><td>65kg - 75kg</td></tr>
                <tr><td>XL</td><td>1m65 - 1m85</td><td>75kg - 82kg</td></tr>
                <tr><td>XXL</td><td>1m65 - 1m88</td><td>82kg - 88kg</td></tr>
                </tbody>
              </table>
            </div>
            <p class="size-note">*Lưu ý: Thông số áo có độ sai số +/- (1-2)cm</p>
          </div>

          <div class="option-block quantity-selector-wrapper">
            <label class="option-label">Số lượng</label>
            <div class="quantity-selector">
              <button @click="changeQty(-1)" :disabled="selectedVariant.isOutOfStock || quantity <= 1">-</button>
              <input type="number" v-model.number="quantity" min="1" :max="Math.min(selectedVariant.quantity, 10)" @change="checkQty" :disabled="selectedVariant.isOutOfStock" />
              <button @click="changeQty(1)" :disabled="selectedVariant.isOutOfStock || quantity >= Math.min(selectedVariant.quantity, 10)">+</button>
            </div>
            <p class="stock-status" v-if="selectedVariant.isOutOfStock">Sản phẩm hết hàng</p>
            <p class="stock-status in-stock" v-else-if="selectedVariant.quantity > 0 && selectedVariant.quantity < 5">
              Sắp hết hàng (Còn {{ selectedVariant.quantity }} sản phẩm)
            </p>
            <p class="stock-status in-stock" v-else-if="selectedVariant.quantity >= 5">
              Còn hàng ({{ selectedVariant.quantity }} sản phẩm có sẵn)
            </p>
          </div>

          <div class="action-buttons">
            <button
              class="add-to-cart"
              :disabled="selectedVariant.isOutOfStock"
              @click="addToCart"
            >
              <i class="fa-solid fa-cart-shopping"></i> THÊM VÀO GIỎ
            </button>
            <button class="buy-now" :disabled="selectedVariant.isOutOfStock" @click="buyNow">
              MUA NGAY
            </button>
          </div>

        </div>
      </div>

      <div class="product-description-section">
        <h2 class="section-title">Mô tả sản phẩm</h2>
        <div v-html="product.description" class="description-content"></div>
      </div>

      <div class="product-review-section">
        <h2 class="section-title">Đánh giá sản phẩm ({{ reviewStats.totalReviews }})</h2>
        <div class="review-header">
          <div class="review-summary">
            <div class="summary-total">
              <span class="total-rating">{{ reviewStats.average.toFixed(1) }}</span>
              <span class="total-max">/ 5</span>
            </div>
            <div class="summary-stars">
              <i v-for="n in 5" :key="n" class="fa-star" :class="{ 'fa-solid': n <= reviewStats.average, 'fa-regular': n > reviewStats.average }"></i>
            </div>
            <p class="summary-count">{{ reviewStats.totalReviews }} đánh giá</p>
          </div>

          <div class="review-breakdown">
            <div v-for="item in reviewStats.breakdown" :key="item.stars" class="breakdown-row">
              <span>
                {{ item.stars }}
                <i class="fa-solid fa-star"></i>
              </span>
              <div class="bar-container">
                <div class="bar" :style="{ width: item.percentage + '%' }"></div>
              </div>
              <span>({{ item.count }})</span>
            </div>
          </div>

          <div class="review-actions">
            <button
              class="btn-add-review"
              @click="handleReviewButtonClick"
              :disabled="!canWriteReview"
            >
              VIẾT ĐÁNH GIÁ
            </button>

            <p v-if="!isLoggedIn" class="review-eligibility-note">Vui lòng đăng nhập để viết đánh giá.</p>
            <p v-else-if="isLoggedIn && !hasPurchased" class="review-eligibility-note">Bạn cần mua sản phẩm này để viết đánh giá.</p>
          </div>
        </div>

        <div class="review-list-header">
          <select v-model="sortOrder" class="sort-dropdown">
            <option value="newest">Mới nhất</option>
            <option value="highest">Điểm cao nhất</option>
            <option value="lowest">Điểm thấp nhất</option>
          </select>
        </div>

        <div class="review-list" v-if="paginatedReviews.length > 0">
          <div v-for="review in paginatedReviews" :key="review.id" class="review-item">
            <div class="review-author">
              <div class="author-avatar">{{ review.author ? review.author[0] : 'K' }}</div>
              <div class="author-info">
                <strong>{{ review.author }}</strong>
                <span v-if="review.isVerified" class="verified-badge"><i class="fa-solid fa-circle-check"></i> Đã mua hàng</span>
              </div>
            </div>
            <div class="review-content">
              <div class="review-header-line">
                <div class="review-stars">
                  <i v-for="n in 5" :key="n" class="fa-solid fa-star" :class="{ active: n <= review.rating }"></i>
                </div>
                <span class="review-date">{{ formatReviewDate(review.date) }}</span>
              </div>
              <h4 class="review-title">{{ review.title }}</h4>
              <p class="review-body">{{ review.body }}</p>
            </div>
          </div>
        </div>
        <div v-else class="no-reviews">
          <p>Chưa có đánh giá nào cho sản phẩm này.</p>
        </div>

        <div class="pagination" v-if="totalPages > 1">
          <button @click="changePage(currentPage - 1)" :disabled="currentPage === 1">&lt; Trước</button>
          <button
            v-for="page in totalPages"
            :key="page"
            @click="changePage(page)"
            :class="{ active: page === currentPage }"
          >
            {{ page }}
          </button>
          <button @click="changePage(currentPage + 1)" :disabled="currentPage === totalPages">Sau &gt;</button>
        </div>
      </div>
    </div>

    <AppAlert ref="alert" />

    <div v-if="showReviewModal" class="modal-overlay" @click.self="showReviewModal = false">
      <div class="modal-content">
        <h3>Viết Đánh Giá Của Bạn</h3>
        <div class="modal-rating">
          Đánh giá:
          <div class="rating-stars">
            <i
              v-for="n in 5"
              :key="n"
              class="fa-solid fa-star"
              :class="{ active: n <= (hoverRating || newReview.rating) }"
              @mouseover="hoverRating = n"
              @mouseleave="hoverRating = 0"
              @click="newReview.rating = n"
            ></i>
          </div>
        </div>

        <input type="text" v-model="newReview.title" class="modal-input" placeholder="Tiêu đề đánh giá (ví dụ: Sản phẩm rất tốt!)" />
        <textarea v-model="newReview.body" class="modal-textarea" placeholder="Nội dung đánh giá chi tiết của bạn"></textarea>

        <div class="modal-actions">
          <button class="modal-btn cancel" @click="showReviewModal = false">Hủy</button>
          <button class="modal-btn submit" @click="submitReview" :disabled="newReview.rating === 0">Gửi Đánh Giá</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import ShopService from "@/services/ShopService.js";
import AppAlert from "@/components/AppAlert.vue";
import { useCartStore } from "@/stores/cartStore.js";

const route = useRoute();
const router = useRouter();
const loading = ref(true);
const product = ref(null);

const mainImageIndex = ref(0);
const selectedColorId = ref(null);
const selectedSizeId = ref(null);
const quantity = ref(1);
const showSizeGuide = ref(false);

const thumbnailsRef = ref(null);
const sortOrder = ref('newest');
const showReviewModal = ref(false);

const alert = ref(null);
const cartStore = useCartStore();


const isLoggedIn = ref(true);
const hasPurchased = ref(false);


const canWriteReview = computed(() => {
  return isLoggedIn.value && hasPurchased.value;
});


const reviewStats = ref({
  average: 0.0,
  totalReviews: 0,
  breakdown: [
    { stars: 5, count: 0, percentage: 0 },
    { stars: 4, count: 0, percentage: 0 },
    { stars: 3, count: 0, percentage: 0 },
    { stars: 2, count: 0, percentage: 0 },
    { stars: 1, count: 0, percentage: 0 },
  ]
});
const allReviews = ref([]);

const newReview = ref({
  rating: 0,
  title: '',
  body: ''
});
const hoverRating = ref(0);

const currentPage = ref(1);
const reviewsPerPage = 5;


const formatReviewDate = (dateString) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  if (isNaN(date)) {
    return dateString;
  }

  const timeStr = date.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit', hour12: false });
  const dateStr = date.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' });

  return `${timeStr} ${dateStr}`;
};

const paginatedReviews = computed(() => {
  const start = (currentPage.value - 1) * reviewsPerPage;
  const end = start + reviewsPerPage;
  return allReviews.value.slice(start, end);
});

const totalPages = computed(() => {
  return Math.ceil(allReviews.value.length / reviewsPerPage);
});

const changePage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
  }
};

const checkReviewEligibility = async (productId) => {
  
  
  if (!isLoggedIn.value) {
    hasPurchased.value = false;
    return;
  }

  try {
    
    
    
    hasPurchased.value = (productId === '1');

  } catch (error) {
    
    hasPurchased.value = false;
  }
};

const handleReviewButtonClick = () => {
  if (!isLoggedIn.value) {
    alert.value.error('Vui lòng đăng nhập để thực hiện chức năng này.');
    return;
  }

  if (!hasPurchased.value) {
    alert.value.error('Bạn chỉ có thể đánh giá sản phẩm sau khi đã mua nó.');
    return;
  }

  
  showReviewModal.value = true;
};

const fetchReviews = async (productId) => {
  try {
    const response = await ShopService.getProductReviews(productId);

    reviewStats.value = response.data.reviewStats || reviewStats.value;
    allReviews.value = response.data.reviews || [];
    currentPage.value = 1;

  } catch (error) {
    
  }
};

const submitReview = () => {
  const now = new Date();
  allReviews.value.unshift({
    id: allReviews.value.length + 1,
    author: "Khách hàng",
    isVerified: true,
    rating: newReview.value.rating,
    date: now.toISOString(),
    title: newReview.value.title,
    body: newReview.value.body
  });
  showReviewModal.value = false;
  newReview.value = { rating: 0, title: '', body: '' };
  currentPage.value = 1;
  alert.value.success('Đánh giá của bạn đã được gửi thành công!');
};

const formatPrice = (value) => {
  if (typeof value !== 'number') return '';
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
  }).format(value);
};

onMounted(async () => {
  const productId = route.params.id;
  try {
    const response = await ShopService.getProductById(productId);
    product.value = response.data;

    if (product.value.availableColors && product.value.availableColors.length > 0) {
      selectedColorId.value = product.value.availableColors[0].id;
    }
    if (product.value.availableSizes && product.value.availableSizes.length > 0) {
      selectedSizeId.value = product.value.availableSizes[0].id;
    }

    syncSelections();

    await fetchReviews(productId);

    await checkReviewEligibility(productId);

  } catch (error) {
    
  } finally {
    loading.value = false;
  }
});

const currentImages = computed(() => {
  if (!product.value) return [];

  const variantsWithSelectedColor = product.value.variants.filter(
    v => v.colorId === selectedColorId.value
  );

  const images = variantsWithSelectedColor
    .flatMap(v => v.images || [])
    .filter((img, index, self) => img && self.indexOf(img) === index);

  if (images.length === 0 && product.value.imageUrl) {
    images.push(product.value.imageUrl);
  }

  return images;
});

const mainImage = computed({
  get() {
    return currentImages.value[mainImageIndex.value] || 'default-placeholder.jpg';
  },
  set(newImageSrc) {
    const index = currentImages.value.indexOf(newImageSrc);
    if (index !== -1) {
      mainImageIndex.value = index;
    }
  }
});


const selectedVariant = computed(() => {
  if (!product.value) {
    return { id: null, price: 0, originalPrice: 0, quantity: 0, sku: '', isOutOfStock: true };
  }

  const variant = product.value.variants.find(
    (v) => v.colorId === selectedColorId.value && v.sizeId === selectedSizeId.value
  );

  if (variant) {
    return {
      id: variant.id,
      price: variant.price,
      originalPrice: variant.originalPrice,
      quantity: variant.quantity,
      sku: variant.sku || (product.value.sku ? product.value.sku : `PROD-${product.value.id}`),
      isOutOfStock: variant.quantity <= 0,
    };
  }

  return {
    id: null,
    price: 0,
    originalPrice: 0,
    quantity: 0,
    sku: product.value.sku ? product.value.sku : `PROD-${product.value.id}`,
    isOutOfStock: true
  };
});

const selectedColorName = computed(() => {
  if (!product.value || selectedColorId.value == null) return '';
  const color = product.value.availableColors.find(c => c.id === selectedColorId.value);
  return color ? color.name : '';
});

const addToCart = async () => {
  if (selectedVariant.value.isOutOfStock) {
    await alert.value.error('Rất tiếc, sản phẩm này hiện đã hết hàng.');
    return;
  }

  if (quantity.value <= 0) {
    await alert.value.error('Vui lòng chọn ít nhất 1 sản phẩm.');
    return;
  }

  const selectedColorObject = product.value.availableColors.find(
    c => c.id === selectedColorId.value
  );
  const selectedSizeObject = product.value.availableSizes.find(
    s => s.id === selectedSizeId.value
  );

  if (!selectedColorObject || !selectedSizeObject) {
    await alert.value.error('Không thể thêm sản phẩm, vui lòng thử lại.');
    return;
  }

  const item = {
    id: `${selectedVariant.value.id}-${Date.now()}`,
    variantId: selectedVariant.value.id,
    productId: product.value.id,
    name: product.value.name,
    brandName: product.value.brandName,
    image: mainImage.value,
    price: selectedVariant.value.price,
    originalPrice: selectedVariant.value.originalPrice,
    quantity: quantity.value,
    color: selectedColorObject,
    size: selectedSizeObject,
    sku: selectedVariant.value.sku,
    materialName: product.value.materialName || 'N/A',
    maxQuantity: selectedVariant.value.quantity
  };

  try {
    cartStore.addItem(item);

    await alert.value.success(`Đã thêm ${quantity.value} sản phẩm vào giỏ hàng!`);

    cartStore.openSidebar();

  } catch (error) {
    await alert.value.error(error.message || 'Có lỗi xảy ra, không thể thêm vào giỏ hàng.');
  }
};

const buyNow = async () => {
  if (selectedVariant.value.isOutOfStock) {
    await alert.value.error('Rất tiếc, sản phẩm này hiện đã hết hàng.');
    return;
  }

  if (quantity.value <= 0) {
    await alert.value.error('Vui lòng chọn ít nhất 1 sản phẩm.');
    return;
  }

  const selectedColorObject = product.value.availableColors.find(
    c => c.id === selectedColorId.value
  );
  const selectedSizeObject = product.value.availableSizes.find(
    s => s.id === selectedSizeId.value
  );

  if (!selectedColorObject || !selectedSizeObject) {
    await alert.value.error('Không thể mua sản phẩm, vui lòng thử lại.');
    return;
  }

  const item = {
    id: `${selectedVariant.value.id}-${Date.now()}`,
    variantId: selectedVariant.value.id,
    productId: product.value.id,
    name: product.value.name,
    brandName: product.value.brandName,
    image: mainImage.value,
    price: selectedVariant.value.price,
    originalPrice: selectedVariant.value.originalPrice,
    quantity: quantity.value,
    color: selectedColorObject,
    size: selectedSizeObject,
    sku: selectedVariant.value.sku,
    materialName: product.value.materialName || 'N/A',
    maxQuantity: selectedVariant.value.quantity
  };

  try {
    cartStore.addItem(item);
    router.push({ name: 'PayList' });
  } catch (error) {
    await alert.value.error(error.message || 'Có lỗi xảy ra, không thể thanh toán.');
  }
};


watch(currentImages, (newImages) => {
  mainImageIndex.value = 0;
  if (newImages.length > 0 && !newImages.includes(mainImage.value)) {
    mainImage.value = newImages[0];
  }
}, { immediate: true });

watch(selectedVariant, () => {
  checkQty();
});

const setMainImage = (imageSrc) => {
  mainImage.value = imageSrc;
};

const prevImage = () => {
  if (!currentImages.value || currentImages.value.length === 0) return;
  mainImageIndex.value = (mainImageIndex.value - 1 + currentImages.value.length) % currentImages.value.length;
};

const nextImage = () => {
  if (!currentImages.value || currentImages.value.length === 0) return;
  mainImageIndex.value = (mainImageIndex.value + 1) % currentImages.value.length;
};

const scrollThumbs = (direction) => {
  if (thumbnailsRef.value) {
    const scrollAmount = thumbnailsRef.value.children[0].offsetWidth + 10;
    thumbnailsRef.value.scrollBy({ left: scrollAmount * direction, behavior: 'smooth' });
  }
};

const selectColor = (colorId) => {
  selectedColorId.value = colorId;
};

const selectSize = (sizeId) => {
  selectedSizeId.value = sizeId;
};

const isSizeAvailableForSelectedColor = (sizeId) => {
  if (!product.value) return false;
  if (selectedColorId.value === null) {
    return product.value.variants.some(v => v.sizeId === sizeId);
  }
  return product.value.variants.some(v => v.sizeId === sizeId && v.colorId === selectedColorId.value);
};

const isColorAvailableForSelectedSize = (colorId) => {
  if (!product.value) return false;
  if (selectedSizeId.value === null) {
    return product.value.variants.some(v => v.colorId === colorId);
  }
  return product.value.variants.some(v => v.colorId === colorId && v.sizeId === selectedSizeId.value);
};

const changeQty = (amount) => {
  const newQty = quantity.value + amount;
  checkQty(newQty);
};

const checkQty = (newQty = quantity.value) => {
  if (selectedVariant.value.isOutOfStock) {
    quantity.value = 0;
    return;
  }
  const maxAllowed = Math.min(selectedVariant.value.quantity, 10);
  if (newQty < 1) {
    quantity.value = 1;
  } else if (newQty > maxAllowed) {
    quantity.value = maxAllowed;
    if (maxAllowed === 10 && newQty > 10) {
      alert.value.error('Số lượng tối đa cho mỗi sản phẩm là 10.');
    }
  } else {
    quantity.value = newQty;
  }
};

const syncSelections = () => {
  if (!product.value || product.value.variants.length === 0) return;

  let currentSelectedVariant = product.value.variants.find(
    v => v.colorId === selectedColorId.value && v.sizeId === selectedSizeId.value
  );

  if (!currentSelectedVariant) {
    let foundVariant;

    if (selectedColorId.value !== null) {
      foundVariant = product.value.variants.find(
        v => v.colorId === selectedColorId.value && v.quantity > 0
      );
      if (foundVariant) {
        selectedSizeId.value = foundVariant.sizeId;
        checkQty();
        return;
      }
    }

    if (selectedSizeId.value !== null) {
      foundVariant = product.value.variants.find(
        v => v.sizeId === selectedSizeId.value && v.quantity > 0
      );
      if (foundVariant) {
        selectedColorId.value = foundVariant.colorId;
        checkQty();
        return;
      }
    }

    foundVariant = product.value.variants.find(v => v.quantity > 0);

    if (!foundVariant && product.value.variants.length > 0) {
      foundVariant = product.value.variants[0];
    }

    if (foundVariant) {
      selectedColorId.value = foundVariant.colorId;
      selectedSizeId.value = foundVariant.sizeId;
    } else {
      selectedColorId.value = product.value.availableColors[0]?.id || null;
      selectedSizeId.value = product.value.availableSizes[0]?.id || null;
    }
  }
  checkQty();
};

const cleanSku = (sku) => {
  if (sku && sku.includes('-')) {
    const parts = sku.split('-');
    const lastPart = parts[parts.length - 1];
    if (!isNaN(lastPart)) {
      return parts.slice(0, parts.length - 1).join('-');
    }
  }
  return sku;
};

watch(selectedColorId, syncSelections);
watch(selectedSizeId, syncSelections);
</script>

<style scoped>
@import url("https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css");
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.product-page {
  background: #fff;
  font-family: 'Roboto', sans-serif;
  padding: 40px 0;
  color: #333;
  font-size: 14px;
}
.container {
  width: 90%;
  max-width: 1200px;
  margin: auto;
}
.loading-state {
  text-align: center;
  padding: 50px 0;
  font-size: 1rem;
  color: #666;
}
.product-section {
  display: grid;
  grid-template-columns: 1fr;
  gap: 30px;
}
@media (min-width: 992px) {
  .product-section {
    grid-template-columns: 1fr 1fr;
    gap: 60px;
  }
}
.product-gallery {
  position: relative;
  max-width: 500px;
  margin: 0 auto;
}
@media (min-width: 992px) {
  .product-gallery {
    margin: 0;
  }
}
.main-image-wrapper {
  position: relative;
  background-color: #f8f8f8;
  border-radius: 4px;
  overflow: hidden;
}
.main-image {
  width: 100%;
  display: block;
  object-fit: cover;
  aspect-ratio: 1 / 1.25;
}
.gallery-nav {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background-color: rgba(255, 255, 255, 0.7);
  border: 1px solid #ddd;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.2s, border-color 0.2s;
}
.gallery-nav:hover {
  background-color: #fff;
  border-color: #bbb;
}
.gallery-nav i {
  color: #555;
  font-size: 1rem;
}
.gallery-nav.left { left: 15px; }
.gallery-nav.right { right: 15px; }
.thumbnails-container {
  display: flex;
  align-items: center;
  margin-top: 15px;
  gap: 5px;
}
.thumbnails {
  display: flex;
  overflow-x: auto;
  scroll-behavior: smooth;
  -webkit-overflow-scrolling: touch;
  scrollbar-width: none;
  gap: 10px;
  padding: 5px 0;
  max-width: calc((60px * 5) + (10px * 4));
}
.thumbnails::-webkit-scrollbar {
  display: none;
}
.thumbnails img {
  flex-shrink: 0;
  width: 60px;
  height: 60px;
  object-fit: cover;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  cursor: pointer;
  transition: border-color 0.2s, transform 0.1s;
}
.thumbnails img.active {
  border-color: #333;
}
.thumb-nav {
  background: none;
  border: 1px solid #ddd;
  border-radius: 50%;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
  transition: background-color 0.2s, border-color 0.2s;
}
.thumb-nav:hover {
  background-color: #f0f0f0;
  border-color: #bbb;
}
.thumb-nav i {
  font-size: 0.9rem;
  color: #555;
}
.product-details {
  padding: 0;
  text-align: left;
}
.product-title {
  font-size: 1.6rem;
  font-weight: 700;
  color: #222;
  margin-bottom: 12px;
  line-height: 1.3;
  text-transform: uppercase;
}
.sku-info-line {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px 12px;
  font-size: 0.85rem;
  color: #757575;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
}
.sku-info-line strong {
  font-weight: 500;
  color: #333;
}
.sku-info-line .divider {
  color: #e0e0e0;
}
.sku-info-line .in-stock {
  color: #28a745;
  font-weight: 600;
}
.sku-info-line .out-stock {
  color: #dc3545;
  font-weight: 600;
}
.price-section {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}
.current-price {
  font-size: 1.4rem;
  font-weight: 700;
  color: #e63946;
}
.original-price {
  font-size: 0.9rem;
  color: #888;
  text-decoration: line-through;
  font-weight: 400;
}
.discount-badge {
  background-color: #333;
  color: #fff;
  padding: 4px 8px;
  font-size: 0.7rem;
  border-radius: 2px;
  font-weight: 500;
  letter-spacing: 0.5px;
}
.option-block {
  margin-bottom: 20px;
}
.option-label {
  display: block;
  font-size: 1rem;
  font-weight: 500;
  margin-bottom: 10px;
  color: #333;
}
.option-label .selected-option-value {
  font-weight: 700;
  margin-left: 5px;
}
.option-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.size-options button {
  border: 1px solid #ccc;
  background: #fff;
  padding: 6px 15px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
  font-weight: 500;
  min-width: 40px;
  text-align: center;
  font-size: 0.9rem;
}
.size-options button.selected {
  border-color: #333;
  color: #333;
  background: #fff;
  font-weight: 700;
}
.size-options button.out-of-stock-option {
  opacity: 0.5;
  cursor: not-allowed;
  text-decoration: line-through;
  background: #f8f8f8;
}
.color-swatches {
  gap: 8px;
}
.swatch-square {
  width: 35px;
  height: 35px;
  border-radius: 4px;
  border: 1px solid #ddd;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  display: block;
  padding: 0;
  background-clip: padding-box;
}
.swatch-square.selected {
  border-color: #333;
  box-shadow: 0 0 0 2px #fff, 0 0 0 3px #333;
}
.swatch-square.out-of-stock-option {
  opacity: 0.7;
  cursor: not-allowed;
  position: relative;
  background: #f8f8f8 !important;
}
.swatch-square.out-of-stock-option .slash-overlay {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%) rotate(-45deg);
  width: 120%;
  height: 2px;
  background-color: #555;
  z-index: 1;
}
.swatch-square:disabled {
  pointer-events: none;
}
.quantity-selector-wrapper {
  margin-bottom: 25px;
}
.quantity-selector {
  display: flex;
  align-items: center;
  border: 1px solid #ccc;
  width: fit-content;
  border-radius: 4px;
  overflow: hidden;
}
.quantity-selector button {
  width: 32px;
  height: 32px;
  border: none;
  background: #f9f9f9;
  cursor: pointer;
  font-size: 1rem;
  color: #555;
  transition: background 0.2s;
}
.quantity-selector button:hover:not(:disabled) {
  background: #eee;
}
.quantity-selector input {
  width: 45px;
  text-align: center;
  border: none;
  border-left: 1px solid #eee;
  border-right: 1px solid #eee;
  height: 32px;
  font-size: 0.95rem;
  font-weight: 500;
  color: #333;
  -moz-appearance: textfield;
}
.quantity-selector input:focus {
  outline: none;
}
.quantity-selector input::-webkit-outer-spin-button,
.quantity-selector input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}
.quantity-selector button:disabled,
.quantity-selector input:disabled {
  background: #f8f8f8;
  color: #aaa;
  cursor: not-allowed;
}
.stock-status {
  font-size: 0.85rem;
  color: #999;
  margin-top: 8px;
}
.stock-status.in-stock {
  color: #28a745;
}
.stock-status.out-of-stock {
  color: #dc3545;
}
.action-buttons {
  margin-top: 25px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.add-to-cart,
.buy-now {
  flex: 1;
  max-width: 200px;
  padding: 12px 20px;
  border-radius: 4px;
  font-weight: 600;
  border: 1px solid #333;
  cursor: pointer;
  transition: all 0.2s;
  text-align: center;
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}
.add-to-cart {
  background: #fff;
  color: #333;
}
.add-to-cart:hover:not(:disabled) {
  background: #f5f5f5;
  border-color: #222;
}
.buy-now {
  background: #333;
  color: #fff;
}
.buy-now:hover:not(:disabled) {
  background: #222;
}
.action-buttons button:disabled {
  background: #ccc;
  border-color: #ccc;
  color: #fff;
  cursor: not-allowed;
}
.size-guide-link {
  font-size: 0.9rem;
  color: #555;
  margin-top: -10px;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.size-guide-link a {
  color: #007bff;
  text-decoration: underline;
  transition: color 0.2s;
}
.size-guide-link a:hover {
  color: #0056b3;
}
.size-guide-link i {
  color: #888;
}
.size-guide-content {
  border: 1px solid #eee;
  padding: 15px;
  border-radius: 4px;
  background-color: #fcfcfc;
  margin-bottom: 25px;
  font-size: 0.9rem;
  color: #555;
}
.size-guide-intro {
  margin-bottom: 15px;
  font-weight: 500;
}
.size-table-wrapper {
  overflow-x: auto;
}
.size-table {
  width: 100%;
  border-collapse: collapse;
  text-align: center;
}
.size-table th, .size-table td {
  border: 1px solid #eee;
  padding: 8px 10px;
  font-size: 0.9rem;
}
.size-table th {
  background-color: #f9f9f9;
  font-weight: 500;
}
.size-note {
  margin-top: 15px;
  font-size: 0.8rem;
  color: #777;
  font-style: italic;
}
.product-description-section {
  margin-top: 50px;
  padding-top: 30px;
  border-top: 1px solid #f0f0f0;
}
.section-title {
  font-size: 1.4rem;
  font-weight: 600;
  margin-bottom: 20px;
  color: #222;
  text-transform: uppercase;
}
.description-content {
  line-height: 1.7;
  color: #555;
  font-size: 0.95rem;
}
.description-content :deep(p),
.description-content :deep(ul),
.description-content :deep(ol),
.description-content :deep(h1),
.description-content :deep(h2),
.description-content :deep(h3) {
  margin-bottom: 1rem;
}
.description-content :deep(ul),
.description-content :deep(ol) {
  padding-left: 20px;
}

.product-review-section {
  margin-top: 50px;
  padding-top: 30px;
  border-top: 1px solid #f0f0f0;
}

.review-header {
  display: grid;
  grid-template-columns: 1fr;
  gap: 30px;
  padding: 20px;
  background-color: #fcfcfc;
  border: 1px solid #eee;
  border-radius: 8px;
}
@media (min-width: 768px) {
  .review-header {
    grid-template-columns: 1fr 2fr 1fr;
    align-items: center;
  }
}

.review-summary {
  text-align: center;
}
.summary-total {
  line-height: 1;
}
.summary-total .total-rating {
  font-size: 2.5rem;
  font-weight: 700;
  color: #222;
}
.summary-total .total-max {
  font-size: 1rem;
  color: #757575;
}
.summary-stars {
  font-size: 1.1rem;
  color: #ffb703;
  margin: 5px 0;
}
.summary-count {
  font-size: 0.85rem;
  color: #757575;
}

.review-breakdown {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.breakdown-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 0.9rem;
  color: #555;
}
.breakdown-row .fa-star {
  font-size: 0.8rem;
  color: #ccc;
}
.breakdown-row span:first-child .fa-star {
  color: #ffb703;
}
.bar-container {
  flex-grow: 1;
  height: 8px;
  background-color: #f0f0f0;
  border-radius: 4px;
  overflow: hidden;
}
.bar {
  height: 100%;
  background-color: #ffb703;
  border-radius: 4px;
}

.review-actions {
  text-align: center;
}
.btn-add-review {
  background: #333;
  color: #fff;
  border: none;
  padding: 12px 24px;
  border-radius: 4px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s;
}
.btn-add-review:hover:not(:disabled) {
  background: #000;
}
.btn-add-review:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  background: #999;
}
.review-eligibility-note {
  font-size: 0.9rem;
  color: #dc3545;
  margin-top: 10px;
  font-weight: 500;
}

.review-list-header {
  margin-top: 30px;
  display: flex;
  justify-content: flex-start;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}
.sort-dropdown {
  padding: 8px 12px;
  border-radius: 4px;
  border: 1px solid #ccc;
  font-family: 'Roboto', sans-serif;
  font-size: 0.9rem;
}

.review-list {
  margin-top: 20px;
}
.no-reviews {
  text-align: center;
  color: #888;
  padding: 40px 0;
}

.review-item {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 20px;
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
}
.review-author .author-avatar {
  width: 40px;
  height: 40px;
  background-color: #007bff;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 1.2rem;
}
.author-info {
  display: none;
}
@media (min-width: 600px) {
  .review-item {
    grid-template-columns: 150px 1fr;
  }
  .review-author {
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  .author-info {
    display: block;
    margin-top: 10px;
    font-size: 0.9rem;
  }
  .verified-badge {
    font-size: 0.8rem;
    color: #2a9d8f;
    display: block;
  }
  .verified-badge i {
    margin-right: 3px;
  }
}

.review-header-line {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.review-stars {
  font-size: 0.9rem;
  color: #ccc;
}
.review-stars .fa-star.active {
  color: #ffb703;
}
.review-date {
  font-size: 0.8rem;
  color: #888;
}
.review-title {
  font-weight: 600;
  color: #333;
  font-size: 1.1rem;
}
.review-body {
  font-size: 0.95rem;
  color: #555;
  line-height: 1.6;
  margin-top: 5px;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}
.modal-content {
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  width: 90%;
  max-width: 500px;
}
.modal-content h3 {
  margin-top: 0;
  font-size: 1.5rem;
  text-align: center;
}
.modal-rating {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 20px 0;
  font-size: 1rem;
}
.rating-stars {
  font-size: 1.5rem;
  color: #ccc;
}
.rating-stars .fa-star {
  cursor: pointer;
  transition: color 0.1s;
}
.rating-stars .fa-star.active {
  color: #ffb703;
}
.modal-input, .modal-textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ccc;
  border-radius: 4px;
  margin-bottom: 15px;
  font-family: 'Roboto', sans-serif;
  font-size: 1rem;
  box-sizing: border-box;
}
.modal-textarea {
  min-height: 100px;
  resize: vertical;
}
.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}
.modal-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  font-weight: 600;
  cursor: pointer;
}
.modal-btn.cancel {
  background: #f1f1f1;
  color: #333;
}
.modal-btn.submit {
  background: #333;
  color: #fff;
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  margin-top: 25px;
}

.pagination button {
  background: #fff;
  border: 1px solid #ccc;
  padding: 8px 12px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 0.9rem;
  min-width: 40px;
  text-align: center;
}

.pagination button:hover:not(:disabled) {
  background: #f0f0f0;
}

.pagination button.active {
  background: #333;
  color: #fff;
  border-color: #333;
}

.pagination button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}
</style>
