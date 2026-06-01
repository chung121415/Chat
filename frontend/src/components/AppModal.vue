<template>
  <div style="display: none;"></div>
</template>

<script setup>
import { ElMessageBox } from 'element-plus';


const show = (options) => {
  
  const {
    message,
    title = 'Xác nhận',
    confirmText = 'Đồng ý', 
    cancelText = 'Hủy bỏ',  
    type = '',
    showCancelButton = true
  } = options;

  return ElMessageBox.confirm(message, title, {
    confirmButtonText: confirmText, 
    cancelButtonText: cancelText,
    showCancelButton: showCancelButton,
    type: type,
    center: true,
    showClose: false,
    closeOnClickModal: false,
    closeOnPressEscape: false,
    lockScroll: false,
    draggable: true,
    customClass: 'pixel-perfect-modal',
  })
    .then(() => true)   
    .catch(() => false); 
};

defineExpose({ show });
</script>

<style>

.pixel-perfect-modal {
  padding: 32px 24px !important;
  border-radius: 20px !important;
  border: none !important;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04) !important;
  font-family: 'Inter', 'Roboto', sans-serif !important;
  max-width: 440px !important;
  background: #ffffff !important;
}


.pixel-perfect-modal .el-message-box__header {
  padding: 0 0 16px 0 !important;
  border-bottom: none !important;
  text-align: center !important;
}
.pixel-perfect-modal .el-message-box__title {
  justify-content: center !important;
  font-size: 22px !important;
  font-weight: 700 !important;
  color: #111827 !important;
}
.pixel-perfect-modal .el-message-box__headerbtn {
  display: none !important;
}


.pixel-perfect-modal .el-message-box__content {
  padding: 0 16px 24px 16px !important;
  text-align: center !important;
}
.pixel-perfect-modal .el-message-box__container {
  justify-content: center !important;
  display: flex !important;
  align-items: center !important;
}
.pixel-perfect-modal .el-message-box__status,
.pixel-perfect-modal .el-message-box__status.el-icon {
  display: none !important;
}
.pixel-perfect-modal .el-message-box__message {
  padding-left: 0 !important;
  text-align: center !important;
  width: 100% !important;
}
.pixel-perfect-modal .el-message-box__message p {
  font-size: 16px !important;
  color: #4b5563 !important;
  line-height: 1.6 !important;
  font-weight: 500 !important;
}


.pixel-perfect-modal .el-message-box__input {
  padding-top: 16px !important;
  padding-bottom: 0 !important;
  margin-bottom: 0 !important;
}
.pixel-perfect-modal .el-message-box__input .el-input__wrapper {
  border-radius: 12px !important;
  border: 1.5px solid #e2e8f0 !important;
  box-shadow: none !important;
  padding: 10px 14px !important;
  transition: all 0.2s ease !important;
  background-color: #f8fafc !important;
}
.pixel-perfect-modal .el-message-box__input .el-input__wrapper:hover {
  border-color: #cbd5e1 !important;
  background-color: #ffffff !important;
}
.pixel-perfect-modal .el-message-box__input .el-input__wrapper.is-focus {
  border-color: #4f46e5 !important;
  background-color: #ffffff !important;
  box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.15) !important;
}
.pixel-perfect-modal .el-message-box__input .el-input {
  --el-input-focus-border-color: #4f46e5 !important;
}
.pixel-perfect-modal .el-message-box__errmsg {
  font-size: 13px !important;
  color: #ef4444 !important;
  margin-top: 6px !important;
  font-weight: 500 !important;
  text-align: left !important;
  padding-left: 4px !important;
}


.pixel-perfect-modal .el-message-box__btns {
  padding: 12px 0 0 0 !important;
  display: flex !important;
  justify-content: center !important;
  align-items: center !important;
  gap: 16px !important;
}
.pixel-perfect-modal .el-button {
  height: 46px !important;
  min-width: 140px !important;
  border-radius: 12px !important;
  font-size: 15px !important;
  font-weight: 600 !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  margin: 0 !important;
  box-sizing: border-box !important;
  transition: all 0.2s ease-in-out !important;
}


.pixel-perfect-modal .el-button--primary {
  background-color: #4f46e5 !important;
  border: 1px solid transparent !important;
  color: #ffffff !important;
}
.pixel-perfect-modal .el-button--primary:hover {
  background-color: #4338ca !important;
  transform: translateY(-1px) !important;
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.25) !important;
}
.pixel-perfect-modal .el-button--primary:active {
  transform: translateY(0) !important;
}


.pixel-perfect-modal .el-button--default {
  background-color: #ffffff !important;
  border: 1.5px solid #d1d5db !important;
  color: #4b5563 !important;
}
.pixel-perfect-modal .el-button--default:hover {
  background-color: #f9fafb !important;
  border-color: #9ca3af !important;
  color: #1f2937 !important;
  transform: translateY(-1px) !important;
}
.pixel-perfect-modal .el-button--default:active {
  transform: translateY(0) !important;
}
</style>
