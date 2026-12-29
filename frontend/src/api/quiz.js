import request from './request'

export const categories = () => request.get('/category/list')

export const randomQuestion = (params) => request.get('/question/random', { params })

export const questionDetail = (id) => request.get(`/question/${id}`)

export const submitAnswer = (data) => request.post('/practice/submit', data)

export const myStats = () => request.get('/practice/stats')

export const wrongList = (limit = 20) => request.get('/practice/wrong', { params: { limit } })

export const addFavorite = (questionId) => request.post(`/favorite/${questionId}`)

export const removeFavorite = (questionId) => request.delete(`/favorite/${questionId}`)

export const favoriteList = (params) => request.get('/favorite/list', { params })
