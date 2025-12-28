import request from '@/services/request';

export default {
    async initTable() {
        return Promise.resolve(true);
    },
    
    async addCard(data) {
        if (!data.bookId) return Promise.reject(new Error("Card requires bookId"));
        
        // createTime/updateTime handled by server
        const record = {
            bookId: data.bookId,
            cardTitle: data.cardTitle || data.title || '无标题卡片',
            cardContent: data.cardContent || data.content || ''
        };
        return request({
            url: '/cards',
            method: 'post',
            data: record
        });
    },
    
    async getCardsByBookId(bookId) {
        if (!bookId) return Promise.reject(new Error("Requires bookId for query"));
        
        return request({
            url: '/cards',
            method: 'get',
            params: { bookId }
        });
    },
    
    async getCardById(id) {
        return request({
            url: `/cards/${id}`,
            method: 'get'
        });
    },
    
    async updateCard(data) {
        if (!data.id) return Promise.reject(new Error("Card Update requires ID"));
        
        const record = {
            id: data.id,
            cardTitle: data.cardTitle || data.title,
            cardContent: data.cardContent || data.content
        };
        
        return request({
            url: '/cards',
            method: 'put',
            data: record
        });
    },
    
    async deleteCard(id) {
        return request({
            url: `/cards/${id}`,
            method: 'delete'
        });
    },
    
    /**
     * 分页查询所有卡片（管理员功能，支持搜索条件）
     */
    async getCardsPage(params) {
        return request({
            url: '/cards/page',
            method: 'get',
            params
        });
    }
}
