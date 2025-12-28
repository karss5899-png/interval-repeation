// services/CardService.js
import request from './request.js';

export default {
    async initTable() {
        // 不再需要初始化本地表，直接返回
        return Promise.resolve(true);
    },
    
    async addCard(data) {
        if (!data.bookId) return Promise.reject(new Error("Requires bookId"));
        
        const record = {
            bookId: data.bookId,
            cardTitle: data.cardTitle || data.title || '无标题',
            cardContent: data.cardContent || data.content || ''
        };
        return request.post('/cards', record);
    },
    
    async getCardsByBookId(bookId) {
        if (!bookId) return Promise.reject(new Error("Requires bookId for query"));
        return request.get('/cards', { bookId });
    },
    
    async getCardById(id) {
        return request.get(`/cards/${id}`);
    },
    
    async updateCard(data) {
        if (!data.id) return Promise.reject(new Error("Card Update requires ID"));
        
        const record = {
            id: data.id,
            cardTitle: data.cardTitle || data.title,
            cardContent: data.cardContent || data.content
        };
        return request.put('/cards', record);
    },
    
    async deleteCard(id) {
        return request.delete(`/cards/${id}`);
    }
}
