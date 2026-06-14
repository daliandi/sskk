import request from '../utils/request'

export function getProducts(params) {
  return request.get('/products/query', { params })
}

export function getProductById(id) {
  return request.get(`/products/query/${id}`)
}
