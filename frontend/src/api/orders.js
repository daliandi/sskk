import request from '../utils/request'

export function createOrder(data) {
  return request.post('/api/orders/create', data)
}

export function getOrders() {
  return request.get('/api/orders/list')
}
