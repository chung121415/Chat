<template>
  <main class="contact-content">
    <h1 class="page-title">LIÊN HỆ</h1>

    <section class="support-section">
      <h2>BẠN CẦN HỖ TRỢ ĐIỀU GÌ?</h2>
      <p class="support-text">
        Bạn có câu hỏi về sản phẩm, đơn hàng hoặc chính sách đổi trả?
      </p>
      <p class="support-text">
        Hãy để lại tin nhắn, chúng tôi sẽ hỗ trợ bạn nhanh nhất có thể!
      </p>
      <div class="social-contact">
        <div class="icon-circle zalo"><span>Zalo</span></div>
        <div class="icon-circle messenger"><i class="fab fa-facebook-messenger"></i></div>
        <div class="icon-circle phone"><i class="fas fa-phone-alt"></i></div>
      </div>
    </section>
    <div class="separator">
      <p>Hoặc gửi mail cho chúng tôi</p>
    </div>

    <section class="contact-form-section">
      <div class="form-row">
        <div class="form-group">
          <label for="name">Tên</label>
          <input type="text" id="name" />
        </div>
        <div class="form-group">
          <label for="email">Email</label>
          <input type="email" id="email" />
        </div>
      </div>
      <div class="form-group full-width">
        <label for="message">Tin nhắn</label>
        <textarea id="message"></textarea>
      </div>
      <button class="submit-btn">GỬI</button>
    </section>
  </main>
</template>

<script setup>
</script>

<style scoped>
.contact-content {
  max-width: 900px;
  margin: 50px auto 100px;
  padding: 0 20px;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  text-align: center;
}

.page-title {
  font-size: 30px;
  font-weight: 900;
  text-transform: uppercase;
  margin-bottom: 50px;
}

.support-section {
  padding: 30px 0;
}

.support-section h2 {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 20px;
}

.support-text {
  font-size: 16px;
  color: #555;
  margin-bottom: 30px;
  line-height: 1.6;
}

.social-contact {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 50px;
}

.icon-circle {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
  cursor: pointer;
}

.icon-circle span {
  font-size: 14px;
  font-weight: 700;
  color: #fff;
}

.zalo {
  background-color: #0087ff;
}

.messenger {
  background-color: #0078ff;
}

.phone {
  background-color: #3b5998;
}


.separator {
  margin: 0;
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.contact-form-section {
  text-align: left;
}

.form-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.form-group {
  flex: 1;
}

.form-group.full-width {
  flex: none;
  width: 100%;
}

.form-group label {
  display: block;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ccc;
  border-radius: 0;
  box-sizing: border-box;
  font-size: 16px;
  font-family: inherit;
  transition: border-color 0.3s;
}

.form-group input:focus,
.form-group textarea:focus {
  border-color: #000;
  outline: none;
}

.form-group textarea {
  height: 200px;
  resize: vertical;
}

.submit-btn {
  width: 100%;
  padding: 15px;
  background-color: #2c3e50;
  color: #fff;
  border: none;
  font-size: 18px;
  font-weight: bold;
  text-transform: uppercase;
  cursor: pointer;
  margin-top: 10px;
  transition: background-color 0.3s;
}

.submit-btn:hover {
  background-color: #1a242f;
}

@media (max-width: 768px) {
  .form-row {
    flex-direction: column;
    gap: 0;
  }
}
</style>
