<template>
  <main class="register-main-content">
    <div class="register-form-wrapper">
      <h2>TẠO TÀI KHOẢN</h2>

      <form @submit.prevent="handleRegister" class="register-form">

        <div class="form-row">
          <div class="form-group half-width">
            <label for="firstName">Tên</label>
            <input type="text" id="firstName" class="rounded-input" required />
          </div>
          <div class="form-group half-width">
            <label for="lastName">Họ</label>
            <input type="text" id="lastName" class="rounded-input" required />
          </div>
        </div>

        <div class="form-group">
          <label for="email">Email</label>
          <input type="email" id="email" class="rounded-input" required />
        </div>

        <div class="form-group">
          <label for="password">Mật khẩu</label>
          <input type="password" id="password" class="rounded-input" required />
        </div>

        <div class="form-actions">
          <button type="submit" class="submit-btn">TẠO</button>
          <router-link :to="{ name: 'ProductUser' }" class="back-link">Quay lại cửa hàng</router-link>
        </div>
      </form>
    </div>
  </main>
</template>

<script setup>
const handleRegister = () => {
  console.log('Đang xử lý đăng ký tài khoản mới...');
};
</script>

<style scoped>
.register-main-content {
  flex-grow: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 60px 20px;
  background-color: #f9f9f9;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  min-height: 70vh;
}

.register-form-wrapper {
  width: 100%;
  max-width: 550px;
  background: #fff;
  padding: 40px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  border-radius: 5px;
  text-align: center;
}

.register-form-wrapper h2 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 40px;
  color: #000;
}

.register-form {
  text-align: left;
}

.form-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.form-group.half-width {
  flex: 1;
  min-width: 0;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 5px;
  color: #333;
}

.rounded-input {
  width: 100%;
  padding: 12px;
  border: 1px solid #ccc;
  border-radius: 8px;
  box-sizing: border-box;
  font-size: 16px;
  font-family: inherit;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.rounded-input:focus {
  border-color: #000;
  box-shadow: 0 0 0 1px #000;
  outline: none;
}

.form-actions {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  margin-top: 30px;
}

.submit-btn {
  background-color: #33445A;
  color: #fff;
  border: none;
  padding: 10px 30px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  text-transform: uppercase;
  transition: background-color 0.3s;
  border-radius: 4px;
  margin-right: 20px;
}

.submit-btn:hover {
  background-color: #000;
}

.back-link {
  font-size: 15px;
  color: #555;
  text-decoration: none;
  transition: color 0.3s;
}

.back-link:hover {
  color: #000;
}
</style>
