<template>
  <main class="guarantee-content">
    <h1 class="page-title">CHÍNH SÁCH BẢO HÀNH</h1>

    <div class="policy-section">
      <p class="policy-intro">
        Với mong muốn mang đến cho khách hàng những trải nghiệm mua sắm tốt nhất, các sản phẩm của **Chatt** đều gắn liền chính sách bảo hành được đảm bảo và rõ ràng tuyệt đối, chất lượng đáng tin cậy nhất định khi bán website.
      </p>

      <h2>I. Điều kiện bảo hành</h2>
      <p>Rosemarie bảo hành miễn phí đối với các sản phẩm trong những trường hợp sau:</p>
      <ul>
        <li>Bảo hành miễn phí trong vòng **7 ngày** kể từ ngày mua hàng.</li>
        <li>Sản phẩm có lỗi do quá trình gia công như: chỉ đứt, keo lỏng, bạc màu...</li>
        <li>Sản phẩm bị lỗi do quá trình di chuyển.</li>
        <li>Thử đồ lót không vừa hoặc muốn đổi size.</li>
      </ul>

      <h2>II. Những trường hợp không được bảo hành</h2>
      <ul>
        <li>Sản phẩm bị rách hoặc mất phụ kiện kèm theo.</li>
        <li>Đã dùng thử các sản phẩm.</li>
        <li>Dùng các chất tẩy rửa mạnh làm sản phẩm...</li>
        <li>Sản phẩm bị lỗi không do những nguyên nhân đã nêu ở mục Điều kiện.</li>
      </ul>

      <h2>III. Chi phí khi đổi size</h2>
      <p>Sản phẩm đã qua mua đều tính phí ship.</p>

      <h2>IV. Các thông tin khác</h2>
      <p>Mọi thông tin về **Chính sách bảo hành** sẽ được cập nhật thường xuyên và không cần thông báo.</p>

      <div class="contact-info">
        <p>Fanpage: **Chatt**</p>
        <p>Email: **email@name.com**</p>
        <p>Hotline: **0977 747 777**</p>
      </div>
    </div>
  </main>
</template>

<script setup>
</script>

<style scoped>
.guarantee-content {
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


.policy-section {
  text-align: left; 
  padding: 0 50px; 
}

.policy-intro {
  font-size: 16px;
  margin-bottom: 30px;
  line-height: 1.6;
}

.policy-section h2 {
  font-size: 18px;
  font-weight: 700;
  margin: 30px 0 10px;
  text-transform: uppercase;
}

.policy-section p,
.policy-section ul {
  font-size: 16px;
  line-height: 1.6;
  margin-bottom: 15px;
}

.policy-section ul {
  list-style-type: disc; 
  padding-left: 40px;
}

.policy-section li {
  margin-bottom: 8px;
}

.contact-info {
  margin-top: 30px;
  font-size: 16px;
}

.contact-info p {
  margin: 5px 0;
  font-weight: 500;
}

@media (max-width: 768px) {
  .policy-section {
    padding: 0 10px;
  }
}
</style>
