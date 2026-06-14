import request from '../utils/request'

/**
 * Get product list with pagination and category filter
 * @param {Object} params - Query parameters
 * @param {number} params.pageNum - Page number (default: 1)
 * @param {number} params.pageSize - Page size (default: 8)
 * @param {string} params.category - Category filter
 * @param {string} params.keyword - Search keyword
 */
export function getProducts(params) {
  return request.get('/products/query', { params })
}

/**
 * Get product by ID
 * @param {number} id - Product ID
 */
export function getProductById(id) {
  return request.get(`/products/query/${id}`)
}

/**
 * Get all product categories
 */
export function getCategories() {
  return request.get('/products/categories')
}
