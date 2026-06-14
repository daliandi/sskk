<template>
  <div class="app-container">
    <!-- 头部 -->
    <header class="app-header">
      <div class="header-content">
        <h1>电商商城系统</h1>
        <p class="header-subtitle">Vue 3 · Pinia · Vue Router · REST API</p>
      </div>
      <nav class="header-nav">
        <router-link to="/" class="nav-link">首页</router-link>
        <router-link to="/cart" class="nav-link">
          购物车
          <span v-if="cartStore.totalCount > 0" class="cart-badge">{{ cartStore.totalCount }}</span>
        </router-link>
        <router-link to="/orders" class="nav-link">我的订单</router-link>
        <a @click.prevent="handleLogout" class="nav-link" href="#">退出登录</a>
      </nav>
    </header>

    <main class="main-content">
      <h2 class="page-title">🛒 购物车</h2>

      <!-- 空购物车状态 -->
      <div v-if="cartStore.items.length === 0" class="empty-cart">
        <span style="font-size: 4rem;">🛒</span>
        <h3>购物车是空的</h3>
        <p>快去选购心仪的商品吧！</p>
        <router-link to="/" class="btn btn-primary">去购物</router-link>
      </div>

      <!-- 购物车列表 -->
      <div v-else class="cart-content">
        <div class="cart-items">
          <div v-for="item in cartStore.items" :key="item.id" class="cart-item">
            <div class="item-emoji">{{ item.emoji }}</div>
            <div class="item-info">
              <h4 class="item-name">{{ item.name }}</h4>
              <p class="item-desc">{{ item.description }}</p>
            </div>
            <div class="item-price">¥{{ item.price.toFixed(2) }}</div>
            <div class="item-quantity">
              <button @click="decreaseQuantity(item)" class="qty-btn">-</button>
              <span class="qty-value">{{ item.quantity }}</span>
              <button @click="increaseQuantity(item)" class="qty-btn">+</button>
            </div>
            <div class="item-subtotal">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
            <button @click="removeItem(item.id)" class="btn-remove">🗑️</button>
          </div>
        </div>

        <!-- 购物车结算栏 -->
        <div class="cart-summary">
          <div class="summary-row">
            <span>商品总数：</span>
            <span class="summary-value">{{ cartStore.totalCount }} 件</span>
          </div>
          <div class="summary-row total">
            <span>合计：</span>
            <span class="summary-value total-price">¥{{ cartStore.totalPrice.toFixed(2) }}</span>
          </div>
          <div class="summary-actions">
            <button @click="clearCart" class="btn btn-clear">清空购物车</button>
            <button @click="checkout" class="btn btn-checkout" :disabled="submitting">
              {{ submitting ? '下单中...' : '立即下单' }}
            </button>
          </div>
        </div>
      </div>
    </main>

    <!-- 消息提示 -->
    <div v-if="message" :class="['message', message.type]">
      {{ message.text }}
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import { createOrder } from '../api/orders'
import { ref } from 'vue'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()
const message = ref(null)
const submitting = ref(false)

const increaseQuantity = (item) => {
  cartStore.updateQuantity(item.id, item.quantity + 1)
}

const decreaseQuantity = (item) => {
  if (item.quantity > 1) {
    cartStore.updateQuantity(item.id, item.quantity - 1)
  } else {
    removeItem(item.id)
  }
}

const removeItem = (id) => {
  cartStore.removeFromCart(id)
  showMessage('商品已移除', 'success')
}

const clearCart = () => {
  if (confirm('确定要清空购物车吗？')) {
    cartStore.clearCart()
    showMessage('购物车已清空', 'success')
  }
}

const checkout = async () => {
  if (cartStore.items.length === 0) {
    showMessage('购物车为空，无法下单', 'error')
    return
  }

  submitting.value = true
  try {
    const orderData = {
      items: cartStore.items.map(item => ({
        productId: item.id,
        productName: item.name,
        price: item.price,
        quantity: item.quantity
      })),
      totalPrice: cartStore.totalPrice
    }

    const res = await createOrder(orderData)
    if (res.code === 200) {
      cartStore.clearCart()
      router.push('/order-success')
    } else {
      showMessage(res.msg || '下单失败，请稍后重试', 'error')
    }
  } catch (err) {
    showMessage('下单失败，请检查网络连接后重试', 'error')
  } finally {
    submitting.value = false
  }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const showMessage = (text, type) => {
  message.value = { text, type }
  setTimeout(() => {
    message.value = null
  }, 3000)
}
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding-bottom: 50px;
}

.app-header {
  background: rgba(0, 0, 0, 0.2);
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h1 {
  color: white;
  font-size: 1.8rem;
  margin: 0;
}

.header-subtitle {
  color: rgba(255, 255, 255, 0.8);
  margin: 5px 0 0 0;
  font-size: 0.9rem;
}

.header-nav {
  display: flex;
  gap: 20px;
}

.nav-link {
  color: white;
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s;
  position: relative;
  cursor: pointer;
}

.nav-link:hover,
.nav-link.router-link-active {
  background: rgba(255, 255, 255, 0.2);
}

.cart-badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background: #ff4757;
  color: white;
  font-size: 0.7rem;
  padding: 2px 6px;
  border-radius: 10px;
}

.main-content {
  max-width: 1000px;
  margin: 30px auto;
  padding: 0 20px;
}

.page-title {
  color: white;
  font-size: 1.8rem;
  margin-bottom: 20px;
}

.empty-cart {
  text-align: center;
  padding: 80px 20px;
  color: white;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 15px;
}

.empty-cart h3 {
  margin: 15px 0 10px;
  font-size: 1.5rem;
}

.empty-cart p {
  margin-bottom: 20px;
  opacity: 0.8;
}

.btn-primary {
  display: inline-block;
  padding: 12px 30px;
  background: white;
  color: #667eea;
  text-decoration: none;
  border-radius: 25px;
  font-weight: 600;
  transition: all 0.3s;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
}

.cart-content {
  background: white;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.cart-items {
  padding: 20px;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #eee;
  gap: 15px;
}

.cart-item:last-child {
  border-bottom: none;
}

.item-emoji {
  font-size: 2.5rem;
  width: 60px;
  text-align: center;
}

.item-info {
  flex: 1;
}

.item-name {
  margin: 0 0 5px 0;
  font-size: 1.1rem;
  color: #333;
}

.item-desc {
  margin: 0;
  font-size: 0.85rem;
  color: #666;
}

.item-price {
  font-weight: 600;
  color: #667eea;
  min-width: 80px;
  text-align: center;
}

.item-quantity {
  display: flex;
  align-items: center;
  gap: 10px;
}

.qty-btn {
  width: 30px;
  height: 30px;
  border: 2px solid #667eea;
  background: white;
  color: #667eea;
  border-radius: 50%;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s;
}

.qty-btn:hover {
  background: #667eea;
  color: white;
}

.qty-value {
  font-weight: 600;
  min-width: 30px;
  text-align: center;
}

.item-subtotal {
  font-weight: 700;
  color: #667eea;
  font-size: 1.1rem;
  min-width: 100px;
  text-align: center;
}

.btn-remove {
  background: none;
  border: none;
  font-size: 1.2rem;
  cursor: pointer;
  padding: 5px;
  transition: transform 0.3s;
}

.btn-remove:hover {
  transform: scale(1.2);
}

.cart-summary {
  background: #f8f9ff;
  padding: 20px;
  border-top: 2px solid #eee;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 1rem;
}

.summary-row.total {
  font-size: 1.3rem;
  font-weight: 700;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 2px solid #ddd;
}

.total-price {
  color: #667eea;
  font-size: 1.5rem;
}

.summary-actions {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.btn-clear {
  flex: 1;
  padding: 12px;
  background: #6c757d;
  color: white;
  border: none;
  border-radius: 25px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-clear:hover {
  background: #5a6268;
}

.btn-checkout {
  flex: 2;
  padding: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 25px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-checkout:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.btn-checkout:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.message {
  position: fixed;
  top: 20px;
  right: 20px;
  padding: 15px 25px;
  border-radius: 10px;
  color: white;
  font-weight: 600;
  z-index: 2000;
  animation: slideIn 0.3s ease;
}

.message.success {
  background: #28a745;
}

.message.error {
  background: #dc3545;
}

@keyframes slideIn {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}
</style>
