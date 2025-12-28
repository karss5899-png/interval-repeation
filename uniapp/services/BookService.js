// services/BookService.js
import request from './request.js';

export default {
    async initTable() {
        // 不再需要初始化本地表，直接返回
        return Promise.resolve(true);
    },

    async addBook(data) {
        const record = {
            bookName: data.bookName || data.name || '未命名书籍',
            bookDescription: data.bookDescription || data.description || '',
            bookAuthor: data.bookAuthor || data.author || '佚名'
        };
        return request.post('/books', record);
    },
    
    async getBooks() {
        // 调用后端 API，获取当前用户的书籍
        return request.get('/books');
    },
    
    async updateBook(data) {
        if (!data.id) return Promise.reject(new Error("Book Update requires ID"));
        return request.put('/books', data);
    },
    
    async deleteBook(id) {
        if (!id) return Promise.reject(new Error("Book Delete requires ID"));
        return request.delete(`/books/${id}`);
    },
    
    /**
     * 获取所有书籍（不按用户过滤），用于选择书籍功能
     */
    async getAllBooks() {
        return request.get('/books/all');
    },
    
    /**
     * 用户选择书籍，添加到关联表
     */
    async selectBook(bookId) {
        if (!bookId) return Promise.reject(new Error("Book ID is required"));
        return request.post(`/books/select/${bookId}`);
    }
}
