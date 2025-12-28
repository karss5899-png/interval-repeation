import request from '@/services/request';

export default {
    async initTable() {
        return Promise.resolve(true);
    },

    async addBook(data) {
        // For backend, createTime/updateTime are handled automatically by server/DB
        // We just send business data
        const record = {
            bookName: data.bookName || data.name || '未命名书籍',
            bookDescription: data.bookDescription || data.description || '',
            bookAuthor: data.bookAuthor || data.author || '佚名'
        };
        return request({
            url: '/books',
            method: 'post',
            data: record
        });
    },
    
    async getBooks() {
        // Backend returns createTime / updateTime now
        return request({
            url: '/books',
            method: 'get'
        });
    },
    
    async updateBook(data) {
        if (!data.id) return Promise.reject(new Error("Book Update requires ID"));
        // Pass data as is; updateTime handled by server
        return request({
            url: '/books',
            method: 'put',
            data
        });
    },
    
    async deleteBook(id) {
        if (!id) return Promise.reject(new Error("Book Delete requires ID"));
        return request({
            url: `/books/${id}`,
            method: 'delete'
        });
    },
    
    /**
     * 获取所有书籍（不按用户过滤），用于选择书籍功能
     */
    async getAllBooks() {
        return request({
            url: '/books/all',
            method: 'get'
        });
    },
    
    /**
     * 用户选择书籍，添加到关联表
     */
    async selectBook(bookId) {
        if (!bookId) return Promise.reject(new Error("Book ID is required"));
        return request({
            url: `/books/select/${bookId}`,
            method: 'post'
        });
    },
    
    /**
     * 从用户书架中移除书籍（只删除关联关系，不删除书籍本身）
     */
    async removeBookFromUser(id) {
        if (!id) return Promise.reject(new Error("Book ID is required"));
        return request({
            url: `/books/${id}/remove`,
            method: 'delete'
        });
    },
    
    /**
     * 分页查询所有书籍（管理员功能，支持搜索条件）
     */
    async getBooksPage(params) {
        return request({
            url: '/books/page',
            method: 'get',
            params
        });
    }
}
