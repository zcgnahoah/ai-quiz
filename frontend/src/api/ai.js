import request from './request'

export const askAi = (data) => request.post('/ai/chat', data)

export const chatHistory = (limit = 20) => request.get('/ai/history', { params: { limit } })

export const aiStatus = () => request.get('/ai/status')
