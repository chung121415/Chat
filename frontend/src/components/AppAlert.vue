<template>
  <div style="display: none;"></div>
</template>

<script setup>
import { ElNotification } from 'element-plus';


const show = (message, title = 'Thông báo', type = 'info') => {
  ElNotification({
    title: title,
    message: message,
    type: type,             
    position: 'top-right',
    duration: 3000,
    showClose: true,
  });
  return Promise.resolve(true);
};



const success = (message) => {
  
  return show(message, 'Thành công', 'success');
};

const error = (message) => {
  
  return show(message, 'Lỗi', 'error');
};

const warning = (message) => {
  return show(message, 'Cảnh báo', 'warning');
};

const info = (message) => {
  return show(message, 'Thông tin', 'info');
};


defineExpose({
  show,
  success,
  error,
  warning,
  info
});
</script>
