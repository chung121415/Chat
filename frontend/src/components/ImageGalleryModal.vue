<template>
  <el-dialog
    :model-value="true"
    width="600px"
    align-center
    destroy-on-close
    :close-on-click-modal="true"
    :show-close="false"
    append-to-body
    @close="$emit('close')"
    class="custom-gallery-modal"
  >
    <template #header="{ close }">
      <div class="custom-header">
        <span class="header-title">Thư viện ảnh</span>
        <button class="close-btn" @click="close">
          <el-icon><CloseBold /></el-icon>
        </button>
      </div>
    </template>

    <div class="gallery-body">
      <div v-if="images && images.length > 0">
        <el-carousel
          trigger="click"
          height="400px"
          indicator-position="outside"
          :autoplay="false"
          arrow="always"
        >
          <el-carousel-item v-for="(image, index) in images" :key="index">
            <div class="image-container">
              <el-image
                class="carousel-img"
                :src="image.name || image.url"
                fit="contain"
              >
                <template #placeholder>
                  <div class="loading-slot">Đang tải...</div>
                </template>
                <template #error>
                  <div class="error-slot">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
          </el-carousel-item>
        </el-carousel>

        <div class="image-counter">
          Tổng số: {{ images.length }} ảnh
        </div>
      </div>

      <el-empty v-else description="Chưa có hình ảnh nào" />
    </div>
  </el-dialog>
</template>

<script setup>
import { CloseBold, Picture } from '@element-plus/icons-vue';

defineProps({
  images: {
    type: Array,
    required: true,
    default: () => []
  }
});

defineEmits(['close']);
</script>

<style>

.custom-gallery-modal {
  border-radius: 12px !important;
  overflow: hidden;
  max-height: 90vh !important;
  display: flex;
  flex-direction: column;
}


.custom-gallery-modal .el-dialog__header {
  padding: 0 !important;
  margin: 0 !important;
}

.custom-gallery-modal .el-dialog__body {
  padding: 0 !important;
  background-color: #f8f9fa;
}


.custom-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background-color: #fff;
  border-bottom: 1px solid #eee;
}

.header-title {
  font-size: 18px;
  font-weight: 700;
  color: #333;
}


.close-btn {
  background: #f3f4f6;
  border: none;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  color: #666;
  font-size: 16px;
}

.close-btn:hover {
  background-color: #f56c6c;
  color: white;
  transform: rotate(90deg);
}


.image-container {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fff;
}

.carousel-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}


.loading-slot, .error-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  color: #909399;
}
.error-slot { font-size: 40px; }


.image-counter {
  text-align: center;
  color: #606266;
  padding: 10px;
  background: #fff;
  font-size: 13px;
  font-weight: 500;
  border-top: 1px solid #eee;
}


.el-carousel__arrow {
  background-color: rgba(31, 45, 61, 0.4) !important;
  width: 40px !important;
  height: 40px !important;
  font-size: 20px !important;
}
.el-carousel__arrow:hover {
  background-color: rgba(31, 45, 61, 0.7) !important;
}
</style>
