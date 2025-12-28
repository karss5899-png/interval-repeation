
// js/db.js

// 数据库配置
const DB_NAME = 'card'; // 数据库名称
const DB_PATH = '_doc/card.db'; // 存储路径 (_doc 为私有目录)

// 检查环境 (防止在 H5/小程序 运行报错)
const isApp = () => {
    // #ifdef APP-PLUS
    return true;
    // #endif
    return false;
}

const db = {
    // 1. 打开数据库
    open() {
        return new Promise((resolve, reject) => {
            if (!isApp()) {
                console.error("SQLite 仅支持 App 端");
                return resolve(false);
            }
            // 检查是否已打开
            if (plus.sqlite.isOpenDatabase({ name: DB_NAME, path: DB_PATH })) {
                resolve(true);
                return;
            }
            plus.sqlite.openDatabase({
                name: DB_NAME,
                path: DB_PATH,
                success: () => {
                    console.log(`[SQLite] ${DB_NAME} 打开成功`);
                    resolve(true);
                },
                fail: (e) => {
                    console.error(`[SQLite] 打开失败:`, e);
                    reject(e);
                }
            });
        });
    },

    // 2. 关闭数据库
    close() {
        return new Promise((resolve, reject) => {
            if (!isApp() || !plus.sqlite.isOpenDatabase({ name: DB_NAME, path: DB_PATH })) {
                resolve(true);
                return;
            }
            plus.sqlite.closeDatabase({
                name: DB_NAME,
                success: () => {
                    console.log(`[SQLite] ${DB_NAME} 关闭成功`);
                    resolve(true);
                },
                fail: (e) => {
                    reject(e);
                }
            });
        });
    },

    // 3. 执行增删改 (无返回值，或返回受影响行数)
    // 适合: CREATE, INSERT, UPDATE, DELETE
    execute(sql) {
        return new Promise(async (resolve, reject) => {
            await this.open(); // 确保打开
            plus.sqlite.executeSql({
                name: DB_NAME,
                sql: sql,
                success: (e) => {
                    resolve(e);
                },
                fail: (e) => {
                    console.error(`[SQL Error]`, sql, e);
                    reject(e);
                }
            });
        });
    },

    // 4. 执行查询 (返回数组)
    // 适合: SELECT
    select(sql) {
        return new Promise(async (resolve, reject) => {
            await this.open(); // 确保打开
            plus.sqlite.selectSql({
                name: DB_NAME,
                sql: sql,
                success: (res) => {
                    resolve(res); // 返回结果数组
                },
                fail: (e) => {
                    console.error(`[Select Error]`, sql, e);
                    reject(e);
                }
            });
        });
    },

    // 5. 开启事务 (批量执行) —— 背单词App导入词库核心方法
    // sqlArr: 字符串数组 ["INSERT...", "INSERT..."]
    transaction(sqlArr) {
        return new Promise(async (resolve, reject) => {
            await this.open();
            plus.sqlite.transaction({
                name: DB_NAME,
                operation: (tx) => {
                    // 必须在这里循环执行
                    sqlArr.forEach(sql => {
                        tx.executeSql(sql);
                    });
                },
                success: () => {
                    console.log(`[Transaction] 成功执行 ${sqlArr.length} 条语句`);
                    resolve(true);
                },
                fail: (e) => {
                    console.error(`[Transaction Failed]`, e);
                    reject(e);
                }
            });
        });
    },

    // --- 快捷 helper 方法 (不用手写 SQL) ---

    // 快捷插入对象
    // 用法: await db.insertTable('words', { en: 'apple', cn: '苹果' })
    insertTable(tableName, data) {
        const keys = Object.keys(data);
        const values = Object.values(data).map(v => {
            // 处理字符串中的单引号，防止报错
            if (typeof v === 'string') return `'${v.replace(/'/g, "''")}'`;
            return v;
        });
        const sql = `INSERT INTO ${tableName} (${keys.join(',')}) VALUES (${values.join(',')})`;
        return this.execute(sql);
    }
};

export default db;