// services/SyncService.js
import db from '@/services/db.js';
import request from '@/services/request.js';

const SYNC_KEY = 'last_sync_time';
const SETTINGS_KEY = 'sync_settings';

export default {
    
    // Default Settings
    settings: {
        autoSync: true,
        wifiOnly: false
    },
    
    // Load Settings
    loadSettings() {
        const saved = uni.getStorageSync(SETTINGS_KEY);
        if (saved) {
            this.settings = saved;
        }
        return this.settings;
    },
    
    // Save Settings
    saveSettings(newSettings) {
        this.settings = { ...this.settings, ...newSettings };
        uni.setStorageSync(SETTINGS_KEY, this.settings);
    },
    
    // Check if we should sync based on strategy
    shouldSync() {
        this.loadSettings();
        if (!this.settings.autoSync) return false;
        
        if (this.settings.wifiOnly) {
            return new Promise((resolve) => {
                uni.getNetworkType({
                    success: (res) => {
                        resolve(res.networkType === 'wifi');
                    },
                    fail: () => resolve(false)
                });
            });
        }
        return Promise.resolve(true);
    },

    async tryAutoSync() {
        const should = await this.shouldSync();
        if (should) {
            console.log('Triggering Auto Sync...');
            return this.sync();
        }
    },

    async sync() {
        const lastSyncTime = uni.getStorageSync(SYNC_KEY) || '';
        
        // 1. Gather Local Changes
        const books = await this.getDirtyItems('book');
        const cards = await this.getDirtyItems('card');
        
        // Optimization: If no local changes and recently synced, maybe skip?
        // But we need to pull server changes.
        
        const payload = {
            lastSyncTime,
            books: books.map(this.mapToDTO),
            cards: cards.map(this.mapToDTO)
        };
        
        try {
            // 2. Send to Server
            const res = await request.post('/sync', payload);
            const { syncTime, bookMapping, cardMapping, serverBooks, serverCards } = res;
            
            // 3. Process Response
            await this.processMappings('book', books, bookMapping);
            await this.processMappings('card', cards, cardMapping);
            
            await this.processServerChanges('book', serverBooks);
            await this.processServerChanges('card', serverCards);
            
            // 4. Update Sync Time
            uni.setStorageSync(SYNC_KEY, syncTime);
            
            return { success: true, count: (serverBooks ? serverBooks.length : 0) + (serverCards ? serverCards.length : 0) };
        } catch (e) {
            console.error('Sync failed:', e);
            throw e;
        }
    },
    
    async getDirtyItems(table) {
        // sync_status: 1 (new/modified), 2 (deleted)
        const sql = `SELECT * FROM ${table} WHERE sync_status > 0`;
        return await db.select(sql);
    },
    
    mapToDTO(item) {
        return {
            localId: item.id,
            serverId: item.server_id ? Number(item.server_id) : null,
            status: item.sync_status,
            updateTime: item.update_time,
            data: item
        };
    },
    
    async processMappings(table, localItems, mapping) {
        if (!mapping || Object.keys(mapping).length === 0) return;
        
        for (const item of localItems) {
            const serverId = mapping[item.id.toString()];
            if (serverId) {
                let sql;
                if (item.sync_status === 2) {
                    sql = `DELETE FROM ${table} WHERE id = ${item.id}`;
                } else {
                    sql = `UPDATE ${table} SET server_id = '${serverId}', sync_status = 0 WHERE id = ${item.id}`;
                }
                await db.execute(sql);
            }
        }
    },
    
    async processServerChanges(table, items) {
        if (!items || items.length === 0) return;
        
        for (const item of items) {
            // Check if exists locally by server_id
            const existing = await db.select(`SELECT id FROM ${table} WHERE server_id = '${item.id}'`);
            
            if (table === 'book') {
                await this.upsertBook(item, existing);
            } else if (table === 'card') {
                await this.upsertCard(item, existing);
            }
        }
    },
    
    async upsertBook(serverBook, existing) {
        const now = new Date().toISOString();
        // Check if deleted on server (isDeleted flag from PO)
        if (serverBook.isDeleted === 1) {
            if (existing && existing.length > 0) {
                 await db.execute(`DELETE FROM book WHERE id = ${existing[0].id}`);
            }
            return;
        }
        
        const name = serverBook.bookName.replace(/'/g, "''");
        const desc = (serverBook.bookDescription || '').replace(/'/g, "''");
        const auth = (serverBook.bookAuthor || '').replace(/'/g, "''");
        
        if (existing && existing.length > 0) {
            const sql = `UPDATE book SET 
                bookName = '${name}', 
                bookDescription = '${desc}', 
                bookAuthor = '${auth}', 
                update_time = '${now}',
                sync_status = 0 
                WHERE id = ${existing[0].id}`;
            await db.execute(sql);
        } else {
            const sql = `INSERT INTO book 
                (bookName, bookDescription, bookAuthor, create_time, update_time, server_id, sync_status) 
                VALUES ('${name}', '${desc}', '${auth}', '${now}', '${now}', '${serverBook.id}', 0)`;
            await db.execute(sql);
        }
    },
    
    async upsertCard(serverCard, existing) {
        const now = new Date().toISOString();
        if (serverCard.isDeleted === 1) {
             if (existing && existing.length > 0) {
                 await db.execute(`DELETE FROM card WHERE id = ${existing[0].id}`);
             }
             return;
        }
        
        const title = (serverCard.cardTitle || '').replace(/'/g, "''");
        const content = (serverCard.cardContent || '').replace(/'/g, "''");
        
        if (existing && existing.length > 0) {
            const sql = `UPDATE card SET 
                cardTitle = '${title}', 
                cardContent = '${content}', 
                update_time = '${now}',
                sync_status = 0
                WHERE id = ${existing[0].id}`;
            await db.execute(sql);
        } else {
             const sql = `INSERT INTO card 
                (cardTitle, cardContent, create_time, update_time, server_id, sync_status) 
                VALUES ('${title}', '${content}', '${now}', '${now}', '${serverCard.id}', 0)`;
             await db.execute(sql);
        }
    },

    async ensureColumns() {
        const tables = ['book', 'card', 'card_label'];
        for (const table of tables) {
            try {
                await db.execute(`ALTER TABLE ${table} ADD COLUMN server_id TEXT`);
            } catch (e) {}
            try {
                await db.execute(`ALTER TABLE ${table} ADD COLUMN sync_status INTEGER DEFAULT 0`);
            } catch (e) {}
            try {
                await db.execute(`ALTER TABLE ${table} ADD COLUMN is_deleted INTEGER DEFAULT 0`);
            } catch (e) {}
        }
    }
}
