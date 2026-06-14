<template>
  <div class="success-container">
    <div class="success-content">
      <div class="success-icon">✓</div>
      <h1 class="success-title">下单成功！</h1>
      <p class="success-desc">感谢您的购买，订单已提交成功。</p>
      <div class="success-details">
        <p>订单号：{{ orderNo }}</p>
        <p>下单时间：{{ orderTime }}</p>
      </div>
      <div class="btn-group">
        <router-link to="/" class="btn btn-primary">继续购物</router-link>
        <router-link to="/cart" class="btn btn-secondary">查看购物车</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const orderNo = ref('')
const orderTime = ref('')

onMounted(() => {
  // 生成模拟订单号
  orderNo.value = 'ORD' + Date.now()
  orderTime.value = new Date().toLocaleString('zh-CN')
})
</script>

<style scoped>
.success-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.success-content {
  text-align: center;
  color: white;
  padding: 40px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 20px;
  backdrop-filter: blur(10px);
  max-width: 500px;
  width: 90%;
}

.success-icon {
  width: 80px;
  height: 80px;
  background: #28a745;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 2.5rem;
  margin: 0 auto 20px;
}

.success-title {
  font-size: 2rem;
  margin: 10px 0;
}

.success-desc {
  font-size: 1.1rem;
  margin-bottom: 20px;
  opacity: 0.9;
}

.success-details {
  background: rgba(255, 255, 255, 0.1);
  padding: 15px;
  border-radius: 10px;
  margin-bottom: 25px;
}

.success-details p {
  margin: 5px 0;
  font-size: 0.95rem;
}

.btn-group {
  display: flex;
  gap: 15px;
  justify-content: center;
}

.btn {
  padding: 12px 30px;
  border-radius: 25px;
  font-weight: 600;
  text-decoration: none;
  transition: all 0.3s;
}

.btn-primary {
  background: white;
  color: #667eea;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
}

.btn-secondary {
  background: transparent;
  color: white;
  border: 2px solid white;
}

.btn-secondary:hover {
  background: white;
  color: #667eea;
}
</style>
