// Mock data service for product pagination and category filtering
// Each page access triggers a new request simulation

const CATEGORIES = ['全部', '数码', '家电', '服饰', '食品', '图书']

const ALL_PRODUCTS = [
  { id: 1, name: '智能手机', description: '高性能旗舰手机，搭载最新处理器', price: 3999.00, emoji: '📱', category: '数码' },
  { id: 2, name: '笔记本电脑', description: '轻薄便携，办公娱乐两不误', price: 5999.00, emoji: '💻', category: '数码' },
  { id: 3, name: '无线耳机', description: '降噪功能，音质出众', price: 899.00, emoji: '🎧', category: '数码' },
  { id: 4, name: '智能手表', description: '健康监测，运动追踪', price: 1299.00, emoji: '⌚', category: '数码' },
  { id: 5, name: '平板电脑', description: '大屏体验，创作利器', price: 3299.00, emoji: '📲', category: '数码' },
  { id: 6, name: '游戏手柄', description: '人体工学设计，精准操控', price: 399.00, emoji: '🎮', category: '数码' },
  { id: 7, name: '蓝牙音箱', description: '高保真音质，便携设计', price: 299.00, emoji: '🔊', category: '数码' },
  { id: 8, name: '移动电源', description: '大容量，快充支持', price: 149.00, emoji: '🔋', category: '数码' },
  { id: 9, name: '智能冰箱', description: '风冷无霜，智能温控', price: 4999.00, emoji: '🧊', category: '家电' },
  { id: 10, name: '洗衣机', description: '滚筒变频，静音节能', price: 2999.00, emoji: '🧺', category: '家电' },
  { id: 11, name: '空调', description: '变频冷暖，智能除湿', price: 3999.00, emoji: '❄️', category: '家电' },
  { id: 12, name: '微波炉', description: '快速加热，多功能烹饪', price: 599.00, emoji: '🍲', category: '家电' },
  { id: 13, name: '电饭煲', description: 'IH加热，智能预约', price: 899.00, emoji: '🍚', category: '家电' },
  { id: 14, name: '吸尘器', description: '无线手持，强劲吸力', price: 1299.00, emoji: '🧹', category: '家电' },
  { id: 15, name: '男士T恤', description: '纯棉透气，舒适百搭', price: 99.00, emoji: '👕', category: '服饰' },
  { id: 16, name: '运动鞋', description: '缓震科技，轻盈透气', price: 599.00, emoji: '👟', category: '服饰' },
  { id: 17, name: '牛仔裤', description: '经典版型，耐磨舒适', price: 299.00, emoji: '👖', category: '服饰' },
  { id: 18, name: '背包', description: '大容量，防水耐磨', price: 199.00, emoji: '🎒', category: '服饰' },
  { id: 19, name: '巧克力礼盒', description: '比利时进口，丝滑浓郁', price: 199.00, emoji: '🍫', category: '食品' },
  { id: 20, name: '坚果礼盒', description: '精选混合，健康美味', price: 159.00, emoji: '🥜', category: '食品' },
  { id: 21, name: '咖啡豆', description: '阿拉比卡，深度烘焙', price: 89.00, emoji: '☕', category: '食品' },
  { id: 22, name: 'Java编程思想', description: '经典Java教程，深入浅出', price: 108.00, emoji: '📗', category: '图书' },
  { id: 23, name: 'Vue.js实战', description: '前端框架实战指南', price: 79.00, emoji: '📘', category: '图书' },
  { id: 24, name: 'SpringBoot开发', description: '企业级应用开发实战', price: 99.00, emoji: '📙', category: '图书' }
]

/**
 * Simulate API delay
 */
function mockDelay(ms = 300) {
  return new Promise(resolve => setTimeout(resolve, ms))
}

/**
 * Get paginated products with category filter
 * Each page access sends one request (simulated)
 * @param {Object} params
 * @param {number} params.pageNum
 * @param {number} params.pageSize
 * @param {string} params.category
 * @param {string} params.keyword
 */
export async function getMockProducts(params = {}) {
  const { pageNum = 1, pageSize = 8, category = '全部', keyword = '' } = params

  // Simulate network request
  await mockDelay(200)

  let filtered = [...ALL_PRODUCTS]

  // Category filter
  if (category && category !== '全部') {
    filtered = filtered.filter(p => p.category === category)
  }

  // Keyword search
  if (keyword) {
    const kw = keyword.toLowerCase()
    filtered = filtered.filter(
      p => p.name.toLowerCase().includes(kw) || p.description.toLowerCase().includes(kw)
    )
  }

  const total = filtered.length
  const start = (pageNum - 1) * pageSize
  const end = start + pageSize
  const list = filtered.slice(start, end)

  return {
    code: 200,
    msg: 'success',
    data: {
      list,
      total,
      pageNum,
      pageSize,
      pages: Math.ceil(total / pageSize)
    }
  }
}

/**
 * Get mock categories
 */
export async function getMockCategories() {
  await mockDelay(100)
  return {
    code: 200,
    msg: 'success',
    data: CATEGORIES
  }
}

/**
 * Get product by ID (mock)
 */
export async function getMockProductById(id) {
  await mockDelay(150)
  const product = ALL_PRODUCTS.find(p => p.id === Number(id))
  if (product) {
    return { code: 200, msg: 'success', data: product }
  }
  return { code: 404, msg: '商品不存在', data: null }
}
