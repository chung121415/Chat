<script setup>
import { ref } from 'vue'
const message = ref('Đang tải...')

</script>

<template>
  <router-view />
</template>

<style>



.el-message {
  min-width: 380px !important;
  max-width: 520px !important;
  
  background: rgba(15, 23, 42, 0.88) !important;
  backdrop-filter: blur(16px) saturate(180%) !important;
  -webkit-backdrop-filter: blur(16px) saturate(180%) !important;
  border-radius: 12px !important;
  padding: 13px 22px !important;
  display: flex !important;
  align-items: center !important;
  gap: 12px !important;
  top: 58px !important;
  
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.20),
    0 8px 24px rgba(0, 0, 0, 0.18),
    0 20px 48px rgba(0, 0, 0, 0.12) !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
  transition: transform 0.25s ease, box-shadow 0.25s ease !important;
}


.el-message .el-message__content {
  color: #e2e8f0 !important;
  font-weight: 500 !important;
  font-size: 0.93rem !important;
  font-family: 'Inter', 'Segoe UI', sans-serif !important;
  letter-spacing: 0.01em !important;
}


.el-message--success {
  background: rgba(15, 23, 42, 0.88) !important;
  border-color: rgba(255, 255, 255, 0.12) !important;
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.20),
    0 8px 24px rgba(0, 0, 0, 0.15),
    0 20px 48px rgba(16, 185, 129, 0.12) !important;
}
.el-message--success .el-message__content {
  color: #d1fae5 !important;
  font-weight: 500 !important;
  font-size: 0.93rem !important;
  font-family: 'Inter', 'Segoe UI', sans-serif !important;
}
.el-message--success .el-message__icon {
  color: #34d399 !important;
  font-size: 1.3rem !important;
  animation: toast-icon-pop 0.4s cubic-bezier(0.34, 1.56, 0.64, 1) !important;
}


.el-message--error {
  background: rgba(15, 23, 42, 0.88) !important;
  border-color: rgba(255, 255, 255, 0.12) !important;
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.20),
    0 8px 24px rgba(0, 0, 0, 0.15),
    0 20px 48px rgba(248, 113, 113, 0.12) !important;
}
.el-message--error .el-message__content {
  color: #fee2e2 !important;
  font-weight: 500 !important;
  font-size: 0.93rem !important;
  font-family: 'Inter', 'Segoe UI', sans-serif !important;
}
.el-message--error .el-message__icon {
  color: #f87171 !important;
  font-size: 1.3rem !important;
  animation: toast-icon-pop 0.4s cubic-bezier(0.34, 1.56, 0.64, 1) !important;
}


.el-message--warning {
  background: rgba(15, 23, 42, 0.88) !important;
  border-color: rgba(255, 255, 255, 0.12) !important;
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.20),
    0 8px 24px rgba(0, 0, 0, 0.15),
    0 20px 48px rgba(251, 191, 36, 0.12) !important;
}
.el-message--warning .el-message__content {
  color: #fef3c7 !important;
  font-weight: 500 !important;
  font-size: 0.93rem !important;
  font-family: 'Inter', 'Segoe UI', sans-serif !important;
}
.el-message--warning .el-message__icon {
  color: #fbbf24 !important;
  font-size: 1.3rem !important;
  animation: toast-icon-pop 0.4s cubic-bezier(0.34, 1.56, 0.64, 1) !important;
}


.el-message--info {
  background: rgba(15, 23, 42, 0.88) !important;
  border-color: rgba(255, 255, 255, 0.12) !important;
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.20),
    0 8px 24px rgba(0, 0, 0, 0.15),
    0 20px 48px rgba(52, 152, 219, 0.14) !important;
}
.el-message--info .el-message__content {
  color: #dbeafe !important;
  font-weight: 500 !important;
  font-size: 0.93rem !important;
  font-family: 'Inter', 'Segoe UI', sans-serif !important;
}
.el-message--info .el-message__icon {
  color: #60a5fa !important;
  font-size: 1.3rem !important;
  animation: toast-icon-pop 0.4s cubic-bezier(0.34, 1.56, 0.64, 1) !important;
}


@keyframes toast-icon-pop {
  0%   { transform: scale(0.3) rotate(-12deg); opacity: 0; }
  65%  { transform: scale(1.2) rotate(4deg);   opacity: 1; }
  100% { transform: scale(1)   rotate(0deg);   opacity: 1; }
}


.el-message .el-message__closeBtn {
  color: rgba(255, 255, 255, 0.5) !important;
}
.el-message .el-message__closeBtn:hover {
  color: rgba(255, 255, 255, 0.9) !important;
}


.el-notification {
  width: 320px !important;
  background: rgba(15, 23, 42, 0.88) !important;
  backdrop-filter: blur(16px) saturate(180%) !important;
  -webkit-backdrop-filter: blur(16px) saturate(180%) !important;
  border-radius: 12px !important;
  padding: 14px 16px !important;
  
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.22),
    0 8px 24px rgba(0, 0, 0, 0.18),
    0 20px 48px rgba(0, 0, 0, 0.12) !important;
  border: 1px solid rgba(255, 255, 255, 0.10) !important;
  border-left: 4px solid #3498db !important;
  transition: transform 0.25s ease, box-shadow 0.25s ease !important;
}

.el-notification__title {
  font-family: 'Inter', 'Segoe UI', sans-serif !important;
  font-weight: 600 !important;
  font-size: 0.93rem !important;
  color: #f1f5f9 !important;
  letter-spacing: 0.01em !important;
}
.el-notification__content {
  font-family: 'Inter', 'Segoe UI', sans-serif !important;
  font-weight: 400 !important;
  font-size: 0.84rem !important;
  color: #94a3b8 !important;
  margin-top: 3px !important;
  line-height: 1.5 !important;
}


.el-notification--success {
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.22),
    0 8px 24px rgba(0, 0, 0, 0.15),
    0 20px 48px rgba(16, 185, 129, 0.12) !important;
}
.el-notification--success .el-notification__title  { color: #a7f3d0 !important; }
.el-notification--success .el-notification__content { color: #6ee7b7 !important; }
.el-notification--success .el-notification__icon   { color: #34d399 !important; }


.el-notification--error {
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.22),
    0 8px 24px rgba(0, 0, 0, 0.15),
    0 20px 48px rgba(248, 113, 113, 0.12) !important;
}
.el-notification--error .el-notification__title  { color: #fecaca !important; }
.el-notification--error .el-notification__content { color: #fca5a5 !important; }
.el-notification--error .el-notification__icon   { color: #f87171 !important; }


.el-notification--warning {
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.22),
    0 8px 24px rgba(0, 0, 0, 0.15),
    0 20px 48px rgba(251, 191, 36, 0.12) !important;
}
.el-notification--warning .el-notification__title  { color: #fde68a !important; }
.el-notification--warning .el-notification__content { color: #fcd34d !important; }
.el-notification--warning .el-notification__icon   { color: #fbbf24 !important; }


.el-notification--info {
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.22),
    0 8px 24px rgba(0, 0, 0, 0.15),
    0 20px 48px rgba(52, 152, 219, 0.14) !important;
}
.el-notification--info .el-notification__title  { color: #bfdbfe !important; }
.el-notification--info .el-notification__content { color: #93c5fd !important; }
.el-notification--info .el-notification__icon   { color: #60a5fa !important; }


.el-notification .el-notification__closeBtn {
  color: rgba(255, 255, 255, 0.4) !important;
}
.el-notification .el-notification__closeBtn:hover {
  color: rgba(255, 255, 255, 0.85) !important;
}


.el-notification__icon,
.el-message__icon {
  border: none !important;
  background: transparent !important;
  padding: 0 !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  width: 20px !important;
  height: 20px !important;
  flex-shrink: 0 !important;
}
.el-notification__icon svg,
.el-message__icon svg {
  width: 20px !important;
  height: 20px !important;
}
</style>
