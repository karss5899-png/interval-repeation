if (typeof Promise !== "undefined" && !Promise.prototype.finally) {
  Promise.prototype.finally = function(callback) {
    const promise = this.constructor;
    return this.then(
      (value) => promise.resolve(callback()).then(() => value),
      (reason) => promise.resolve(callback()).then(() => {
        throw reason;
      })
    );
  };
}
;
if (typeof uni !== "undefined" && uni && uni.requireGlobal) {
  const global = uni.requireGlobal();
  ArrayBuffer = global.ArrayBuffer;
  Int8Array = global.Int8Array;
  Uint8Array = global.Uint8Array;
  Uint8ClampedArray = global.Uint8ClampedArray;
  Int16Array = global.Int16Array;
  Uint16Array = global.Uint16Array;
  Int32Array = global.Int32Array;
  Uint32Array = global.Uint32Array;
  Float32Array = global.Float32Array;
  Float64Array = global.Float64Array;
  BigInt64Array = global.BigInt64Array;
  BigUint64Array = global.BigUint64Array;
}
;
if (uni.restoreGlobal) {
  uni.restoreGlobal(Vue, weex, plus, setTimeout, clearTimeout, setInterval, clearInterval);
}
(function(vue) {
  "use strict";
  const fontData = [
    {
      "font_class": "arrow-down",
      "unicode": ""
    },
    {
      "font_class": "arrow-left",
      "unicode": ""
    },
    {
      "font_class": "arrow-right",
      "unicode": ""
    },
    {
      "font_class": "arrow-up",
      "unicode": ""
    },
    {
      "font_class": "auth",
      "unicode": ""
    },
    {
      "font_class": "auth-filled",
      "unicode": ""
    },
    {
      "font_class": "back",
      "unicode": ""
    },
    {
      "font_class": "bars",
      "unicode": ""
    },
    {
      "font_class": "calendar",
      "unicode": ""
    },
    {
      "font_class": "calendar-filled",
      "unicode": ""
    },
    {
      "font_class": "camera",
      "unicode": ""
    },
    {
      "font_class": "camera-filled",
      "unicode": ""
    },
    {
      "font_class": "cart",
      "unicode": ""
    },
    {
      "font_class": "cart-filled",
      "unicode": ""
    },
    {
      "font_class": "chat",
      "unicode": ""
    },
    {
      "font_class": "chat-filled",
      "unicode": ""
    },
    {
      "font_class": "chatboxes",
      "unicode": ""
    },
    {
      "font_class": "chatboxes-filled",
      "unicode": ""
    },
    {
      "font_class": "chatbubble",
      "unicode": ""
    },
    {
      "font_class": "chatbubble-filled",
      "unicode": ""
    },
    {
      "font_class": "checkbox",
      "unicode": ""
    },
    {
      "font_class": "checkbox-filled",
      "unicode": ""
    },
    {
      "font_class": "checkmarkempty",
      "unicode": ""
    },
    {
      "font_class": "circle",
      "unicode": ""
    },
    {
      "font_class": "circle-filled",
      "unicode": ""
    },
    {
      "font_class": "clear",
      "unicode": ""
    },
    {
      "font_class": "close",
      "unicode": ""
    },
    {
      "font_class": "closeempty",
      "unicode": ""
    },
    {
      "font_class": "cloud-download",
      "unicode": ""
    },
    {
      "font_class": "cloud-download-filled",
      "unicode": ""
    },
    {
      "font_class": "cloud-upload",
      "unicode": ""
    },
    {
      "font_class": "cloud-upload-filled",
      "unicode": ""
    },
    {
      "font_class": "color",
      "unicode": ""
    },
    {
      "font_class": "color-filled",
      "unicode": ""
    },
    {
      "font_class": "compose",
      "unicode": ""
    },
    {
      "font_class": "contact",
      "unicode": ""
    },
    {
      "font_class": "contact-filled",
      "unicode": ""
    },
    {
      "font_class": "down",
      "unicode": ""
    },
    {
      "font_class": "bottom",
      "unicode": ""
    },
    {
      "font_class": "download",
      "unicode": ""
    },
    {
      "font_class": "download-filled",
      "unicode": ""
    },
    {
      "font_class": "email",
      "unicode": ""
    },
    {
      "font_class": "email-filled",
      "unicode": ""
    },
    {
      "font_class": "eye",
      "unicode": ""
    },
    {
      "font_class": "eye-filled",
      "unicode": ""
    },
    {
      "font_class": "eye-slash",
      "unicode": ""
    },
    {
      "font_class": "eye-slash-filled",
      "unicode": ""
    },
    {
      "font_class": "fire",
      "unicode": ""
    },
    {
      "font_class": "fire-filled",
      "unicode": ""
    },
    {
      "font_class": "flag",
      "unicode": ""
    },
    {
      "font_class": "flag-filled",
      "unicode": ""
    },
    {
      "font_class": "folder-add",
      "unicode": ""
    },
    {
      "font_class": "folder-add-filled",
      "unicode": ""
    },
    {
      "font_class": "font",
      "unicode": ""
    },
    {
      "font_class": "forward",
      "unicode": ""
    },
    {
      "font_class": "gear",
      "unicode": ""
    },
    {
      "font_class": "gear-filled",
      "unicode": ""
    },
    {
      "font_class": "gift",
      "unicode": ""
    },
    {
      "font_class": "gift-filled",
      "unicode": ""
    },
    {
      "font_class": "hand-down",
      "unicode": ""
    },
    {
      "font_class": "hand-down-filled",
      "unicode": ""
    },
    {
      "font_class": "hand-up",
      "unicode": ""
    },
    {
      "font_class": "hand-up-filled",
      "unicode": ""
    },
    {
      "font_class": "headphones",
      "unicode": ""
    },
    {
      "font_class": "heart",
      "unicode": ""
    },
    {
      "font_class": "heart-filled",
      "unicode": ""
    },
    {
      "font_class": "help",
      "unicode": ""
    },
    {
      "font_class": "help-filled",
      "unicode": ""
    },
    {
      "font_class": "home",
      "unicode": ""
    },
    {
      "font_class": "home-filled",
      "unicode": ""
    },
    {
      "font_class": "image",
      "unicode": ""
    },
    {
      "font_class": "image-filled",
      "unicode": ""
    },
    {
      "font_class": "images",
      "unicode": ""
    },
    {
      "font_class": "images-filled",
      "unicode": ""
    },
    {
      "font_class": "info",
      "unicode": ""
    },
    {
      "font_class": "info-filled",
      "unicode": ""
    },
    {
      "font_class": "left",
      "unicode": ""
    },
    {
      "font_class": "link",
      "unicode": ""
    },
    {
      "font_class": "list",
      "unicode": ""
    },
    {
      "font_class": "location",
      "unicode": ""
    },
    {
      "font_class": "location-filled",
      "unicode": ""
    },
    {
      "font_class": "locked",
      "unicode": ""
    },
    {
      "font_class": "locked-filled",
      "unicode": ""
    },
    {
      "font_class": "loop",
      "unicode": ""
    },
    {
      "font_class": "mail-open",
      "unicode": ""
    },
    {
      "font_class": "mail-open-filled",
      "unicode": ""
    },
    {
      "font_class": "map",
      "unicode": ""
    },
    {
      "font_class": "map-filled",
      "unicode": ""
    },
    {
      "font_class": "map-pin",
      "unicode": ""
    },
    {
      "font_class": "map-pin-ellipse",
      "unicode": ""
    },
    {
      "font_class": "medal",
      "unicode": ""
    },
    {
      "font_class": "medal-filled",
      "unicode": ""
    },
    {
      "font_class": "mic",
      "unicode": ""
    },
    {
      "font_class": "mic-filled",
      "unicode": ""
    },
    {
      "font_class": "micoff",
      "unicode": ""
    },
    {
      "font_class": "micoff-filled",
      "unicode": ""
    },
    {
      "font_class": "minus",
      "unicode": ""
    },
    {
      "font_class": "minus-filled",
      "unicode": ""
    },
    {
      "font_class": "more",
      "unicode": ""
    },
    {
      "font_class": "more-filled",
      "unicode": ""
    },
    {
      "font_class": "navigate",
      "unicode": ""
    },
    {
      "font_class": "navigate-filled",
      "unicode": ""
    },
    {
      "font_class": "notification",
      "unicode": ""
    },
    {
      "font_class": "notification-filled",
      "unicode": ""
    },
    {
      "font_class": "paperclip",
      "unicode": ""
    },
    {
      "font_class": "paperplane",
      "unicode": ""
    },
    {
      "font_class": "paperplane-filled",
      "unicode": ""
    },
    {
      "font_class": "person",
      "unicode": ""
    },
    {
      "font_class": "person-filled",
      "unicode": ""
    },
    {
      "font_class": "personadd",
      "unicode": ""
    },
    {
      "font_class": "personadd-filled",
      "unicode": ""
    },
    {
      "font_class": "personadd-filled-copy",
      "unicode": ""
    },
    {
      "font_class": "phone",
      "unicode": ""
    },
    {
      "font_class": "phone-filled",
      "unicode": ""
    },
    {
      "font_class": "plus",
      "unicode": ""
    },
    {
      "font_class": "plus-filled",
      "unicode": ""
    },
    {
      "font_class": "plusempty",
      "unicode": ""
    },
    {
      "font_class": "pulldown",
      "unicode": ""
    },
    {
      "font_class": "pyq",
      "unicode": ""
    },
    {
      "font_class": "qq",
      "unicode": ""
    },
    {
      "font_class": "redo",
      "unicode": ""
    },
    {
      "font_class": "redo-filled",
      "unicode": ""
    },
    {
      "font_class": "refresh",
      "unicode": ""
    },
    {
      "font_class": "refresh-filled",
      "unicode": ""
    },
    {
      "font_class": "refreshempty",
      "unicode": ""
    },
    {
      "font_class": "reload",
      "unicode": ""
    },
    {
      "font_class": "right",
      "unicode": ""
    },
    {
      "font_class": "scan",
      "unicode": ""
    },
    {
      "font_class": "search",
      "unicode": ""
    },
    {
      "font_class": "settings",
      "unicode": ""
    },
    {
      "font_class": "settings-filled",
      "unicode": ""
    },
    {
      "font_class": "shop",
      "unicode": ""
    },
    {
      "font_class": "shop-filled",
      "unicode": ""
    },
    {
      "font_class": "smallcircle",
      "unicode": ""
    },
    {
      "font_class": "smallcircle-filled",
      "unicode": ""
    },
    {
      "font_class": "sound",
      "unicode": ""
    },
    {
      "font_class": "sound-filled",
      "unicode": ""
    },
    {
      "font_class": "spinner-cycle",
      "unicode": ""
    },
    {
      "font_class": "staff",
      "unicode": ""
    },
    {
      "font_class": "staff-filled",
      "unicode": ""
    },
    {
      "font_class": "star",
      "unicode": ""
    },
    {
      "font_class": "star-filled",
      "unicode": ""
    },
    {
      "font_class": "starhalf",
      "unicode": ""
    },
    {
      "font_class": "trash",
      "unicode": ""
    },
    {
      "font_class": "trash-filled",
      "unicode": ""
    },
    {
      "font_class": "tune",
      "unicode": ""
    },
    {
      "font_class": "tune-filled",
      "unicode": ""
    },
    {
      "font_class": "undo",
      "unicode": ""
    },
    {
      "font_class": "undo-filled",
      "unicode": ""
    },
    {
      "font_class": "up",
      "unicode": ""
    },
    {
      "font_class": "top",
      "unicode": ""
    },
    {
      "font_class": "upload",
      "unicode": ""
    },
    {
      "font_class": "upload-filled",
      "unicode": ""
    },
    {
      "font_class": "videocam",
      "unicode": ""
    },
    {
      "font_class": "videocam-filled",
      "unicode": ""
    },
    {
      "font_class": "vip",
      "unicode": ""
    },
    {
      "font_class": "vip-filled",
      "unicode": ""
    },
    {
      "font_class": "wallet",
      "unicode": ""
    },
    {
      "font_class": "wallet-filled",
      "unicode": ""
    },
    {
      "font_class": "weibo",
      "unicode": ""
    },
    {
      "font_class": "weixin",
      "unicode": ""
    }
  ];
  const _export_sfc = (sfc, props) => {
    const target = sfc.__vccOpts || sfc;
    for (const [key, val] of props) {
      target[key] = val;
    }
    return target;
  };
  const getVal = (val) => {
    const reg = /^[0-9]*$/g;
    return typeof val === "number" || reg.test(val) ? val + "px" : val;
  };
  const _sfc_main$9 = {
    name: "UniIcons",
    emits: ["click"],
    props: {
      type: {
        type: String,
        default: ""
      },
      color: {
        type: String,
        default: "#333333"
      },
      size: {
        type: [Number, String],
        default: 16
      },
      customPrefix: {
        type: String,
        default: ""
      },
      fontFamily: {
        type: String,
        default: ""
      }
    },
    data() {
      return {
        icons: fontData
      };
    },
    computed: {
      unicode() {
        let code = this.icons.find((v) => v.font_class === this.type);
        if (code) {
          return code.unicode;
        }
        return "";
      },
      iconSize() {
        return getVal(this.size);
      },
      styleObj() {
        if (this.fontFamily !== "") {
          return `color: ${this.color}; font-size: ${this.iconSize}; font-family: ${this.fontFamily};`;
        }
        return `color: ${this.color}; font-size: ${this.iconSize};`;
      }
    },
    methods: {
      _onClick() {
        this.$emit("click");
      }
    }
  };
  function _sfc_render$8(_ctx, _cache, $props, $setup, $data, $options) {
    return vue.openBlock(), vue.createElementBlock(
      "text",
      {
        style: vue.normalizeStyle($options.styleObj),
        class: vue.normalizeClass(["uni-icons", ["uniui-" + $props.type, $props.customPrefix, $props.customPrefix ? $props.type : ""]]),
        onClick: _cache[0] || (_cache[0] = (...args) => $options._onClick && $options._onClick(...args))
      },
      [
        vue.renderSlot(_ctx.$slots, "default", {}, void 0, true)
      ],
      6
      /* CLASS, STYLE */
    );
  }
  const __easycom_0 = /* @__PURE__ */ _export_sfc(_sfc_main$9, [["render", _sfc_render$8], ["__scopeId", "data-v-d31e1c47"], ["__file", "D:/project/project-js/Project/UniApp/Learn01/uni_modules/uni-icons/components/uni-icons/uni-icons.vue"]]);
  function formatAppLog(type, filename, ...args) {
    if (uni.__log__) {
      uni.__log__(type, filename, ...args);
    } else {
      console[type].apply(console, [...args, filename]);
    }
  }
  function resolveEasycom(component, easycom) {
    return typeof component === "string" ? easycom : component;
  }
  const _sfc_main$8 = {
    data() {
      return {};
    },
    methods: {
      gotoStudy() {
        uni.navigateTo({
          url: "/pages/page2/page1"
        });
      }
    }
  };
  function _sfc_render$7(_ctx, _cache, $props, $setup, $data, $options) {
    const _component_uni_icons = resolveEasycom(vue.resolveDynamicComponent("uni-icons"), __easycom_0);
    return vue.openBlock(), vue.createElementBlock("view", { class: "page-wrapper" }, [
      vue.createElementVNode("view", { class: "custom-header" }, [
        vue.createElementVNode("view", { class: "status-bar" }),
        vue.createElementVNode("view", { class: "search-container" }, [
          vue.createElementVNode("view", { class: "search-box" }, [
            vue.createVNode(_component_uni_icons, {
              type: "search",
              size: "22",
              color: "#999",
              class: "search-icon"
            }),
            vue.createElementVNode("input", {
              class: "search-input",
              placeholder: "输入中英文 | 查词、翻译...",
              "placeholder-class": "placeholder-style"
            })
          ]),
          vue.createElementVNode("view", { class: "bell-box" }, [
            vue.createVNode(_component_uni_icons, {
              type: "bell",
              size: "28",
              color: "#333"
            }),
            vue.createElementVNode("view", { class: "notification-dot" })
          ])
        ])
      ]),
      vue.createElementVNode("scroll-view", {
        "scroll-y": "",
        class: "content-area"
      }, [
        vue.createElementVNode("view", { class: "content-padding" }, [
          vue.createElementVNode("view", { class: "checkin-section" }, [
            vue.createElementVNode("text", { class: "checkin-label" }, "已坚持打卡"),
            vue.createElementVNode("view", { class: "checkin-number-box" }, [
              vue.createElementVNode("text", { class: "checkin-count" }, "99"),
              vue.createElementVNode("text", { class: "checkin-unit" }, "天")
            ]),
            vue.createElementVNode("text", { class: "checkin-tips" }, "击败了 82% 的考研人")
          ]),
          vue.createElementVNode("view", { class: "vocab-card elevation" }, [
            vue.createElementVNode("view", { class: "vocab-header" }, [
              vue.createElementVNode("view", { class: "vocab-info" }, [
                vue.createElementVNode("text", { class: "vocab-tag" }, "当前计划"),
                vue.createElementVNode("text", { class: "vocab-title" }, "考研英语识记词汇(定制版)")
              ]),
              vue.createElementVNode("view", { class: "vocab-btn" }, "切换")
            ]),
            vue.createElementVNode("view", { class: "progress-section" }, [
              vue.createElementVNode("view", { class: "progress-info" }, [
                vue.createElementVNode("text", { class: "progress-text" }, [
                  vue.createTextVNode("已学 "),
                  vue.createElementVNode("text", { class: "highlight" }, "0.8%")
                ]),
                vue.createElementVNode("text", { class: "word-count" }, "70 / 7811 词")
              ]),
              vue.createElementVNode("view", { class: "progress-track" }, [
                vue.createElementVNode("view", {
                  class: "progress-fill",
                  style: { width: "15%" }
                })
              ])
            ])
          ]),
          vue.createElementVNode("view", { class: "task-grid" }, [
            vue.createElementVNode("view", { class: "task-item elevation" }, [
              vue.createElementVNode("text", { class: "task-value text-blue" }, "5"),
              vue.createElementVNode("text", { class: "task-label" }, "今日新词")
            ]),
            vue.createElementVNode("view", { class: "task-item elevation" }, [
              vue.createElementVNode("text", { class: "task-value text-green" }, "20"),
              vue.createElementVNode("text", { class: "task-label" }, "待复习")
            ]),
            vue.createElementVNode("view", { class: "task-item elevation" }, [
              vue.createElementVNode("text", { class: "task-value text-orange" }, "12"),
              vue.createElementVNode("text", { class: "task-label" }, "剩余天数")
            ])
          ]),
          vue.createElementVNode("view", { class: "btn-container" }, [
            vue.createElementVNode("button", {
              class: "start-btn",
              "hover-class": "btn-hover",
              onClick: _cache[0] || (_cache[0] = (...args) => $options.gotoStudy && $options.gotoStudy(...args))
            }, [
              vue.createVNode(_component_uni_icons, {
                type: "fire-filled",
                size: "24",
                color: "#fff",
                class: "btn-icon"
              }),
              vue.createElementVNode("text", { class: "btn-text" }, "开始今日学习")
            ])
          ]),
          vue.createElementVNode("view", { class: "safe-spacer" })
        ])
      ])
    ]);
  }
  const PagesIndexIndex = /* @__PURE__ */ _export_sfc(_sfc_main$8, [["render", _sfc_render$7], ["__scopeId", "data-v-1cf27b2a"], ["__file", "D:/project/project-js/Project/UniApp/Learn01/pages/index/index.vue"]]);
  const DB_NAME = "card";
  const DB_PATH = "_doc/card.db";
  const isApp = () => {
    return true;
  };
  const db = {
    // 1. 打开数据库
    open() {
      return new Promise((resolve, reject) => {
        if (!isApp()) {
          formatAppLog("error", "at services/db.js:21", "SQLite 仅支持 App 端");
          return resolve(false);
        }
        if (plus.sqlite.isOpenDatabase({ name: DB_NAME, path: DB_PATH })) {
          resolve(true);
          return;
        }
        plus.sqlite.openDatabase({
          name: DB_NAME,
          path: DB_PATH,
          success: () => {
            formatAppLog("log", "at services/db.js:33", `[SQLite] ${DB_NAME} 打开成功`);
            resolve(true);
          },
          fail: (e) => {
            formatAppLog("error", "at services/db.js:37", `[SQLite] 打开失败:`, e);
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
            formatAppLog("log", "at services/db.js:54", `[SQLite] ${DB_NAME} 关闭成功`);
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
        await this.open();
        plus.sqlite.executeSql({
          name: DB_NAME,
          sql,
          success: (e) => {
            resolve(e);
          },
          fail: (e) => {
            formatAppLog("error", "at services/db.js:76", `[SQL Error]`, sql, e);
            reject(e);
          }
        });
      });
    },
    // 4. 执行查询 (返回数组)
    // 适合: SELECT
    select(sql) {
      return new Promise(async (resolve, reject) => {
        await this.open();
        plus.sqlite.selectSql({
          name: DB_NAME,
          sql,
          success: (res) => {
            resolve(res);
          },
          fail: (e) => {
            formatAppLog("error", "at services/db.js:95", `[Select Error]`, sql, e);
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
            sqlArr.forEach((sql) => {
              tx.executeSql(sql);
            });
          },
          success: () => {
            formatAppLog("log", "at services/db.js:116", `[Transaction] 成功执行 ${sqlArr.length} 条语句`);
            resolve(true);
          },
          fail: (e) => {
            formatAppLog("error", "at services/db.js:120", `[Transaction Failed]`, e);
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
      const values = Object.values(data).map((v) => {
        if (typeof v === "string")
          return `'${v.replace(/'/g, "''")}'`;
        return v;
      });
      const sql = `INSERT INTO ${tableName} (${keys.join(",")}) VALUES (${values.join(",")})`;
      return this.execute(sql);
    }
  };
  const TABLE_NAME$1 = "custom_cards";
  const CardService = {
    /**
     * 1. 初始化卡片表 (CREATE)
     * 注意：bookId 是外键，但 SQLite 默认不强制约束
     */
    async initTable() {
      const sql = `
            CREATE TABLE IF NOT EXISTS ${TABLE_NAME$1} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                bookId INTEGER NOT NULL,  -- 外键关联 book.id
                title TEXT,
                content TEXT,
                createDate TEXT NOT NULL
            );
        `;
      return db.execute(sql);
    },
    /**
     * 2. 新增卡片 (CREATE)
     * 必须传入 bookId
     */
    async addCard(data) {
      if (!data.bookId)
        return Promise.reject(new Error("Card requires bookId"));
      const record = {
        bookId: data.bookId,
        title: data.title || "无标题卡片",
        content: data.content || "",
        createDate: (/* @__PURE__ */ new Date()).toISOString()
      };
      return db.insertTable(TABLE_NAME$1, record);
    },
    /**
     * 3. 根据书籍ID获取所有卡片 (READ)
     */
    async getCardsByBookId(bookId) {
      if (!bookId)
        return Promise.reject(new Error("Requires bookId for query"));
      const sql = `
            SELECT * FROM ${TABLE_NAME$1} 
            WHERE bookId = ${bookId} 
            ORDER BY createDate ASC
        `;
      return db.select(sql);
    },
    /**
     * 4. 获取单张卡片 (READ by ID)
     */
    async getCardById(id) {
      const sql = `SELECT * FROM ${TABLE_NAME$1} WHERE id = ${id}`;
      const res = await db.select(sql);
      return res.length > 0 ? res[0] : null;
    },
    /**
     * 5. 更新卡片信息 (UPDATE)
     */
    async updateCard(data) {
      if (!data.id)
        return Promise.reject(new Error("Card Update requires ID"));
      const updates = [];
      if (data.title !== void 0)
        updates.push(`title = '${data.title.replace(/'/g, "''")}'`);
      if (data.content !== void 0)
        updates.push(`content = '${data.content.replace(/'/g, "''")}'`);
      if (updates.length === 0)
        return Promise.resolve(true);
      const sql = `UPDATE ${TABLE_NAME$1} SET ${updates.join(", ")} WHERE id = ${data.id}`;
      return db.execute(sql);
    },
    /**
     * 6. 删除卡片 (DELETE)
     */
    async deleteCard(id) {
      const sql = `DELETE FROM ${TABLE_NAME$1} WHERE id = ${id}`;
      return db.execute(sql);
    }
  };
  const TABLE_NAME = "books";
  const CARD_TABLE_NAME = "custom_cards";
  const BookService = {
    /**
     * 1. 初始化书籍表 (CREATE)
     */
    async initTable() {
      const sql = `
            CREATE TABLE IF NOT EXISTS ${TABLE_NAME} (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT,
                author TEXT,
                createDate TEXT NOT NULL
            );
        `;
      return db.execute(sql);
    },
    /**
     * 2. 新增书籍 (CREATE)
     */
    async addBook(data) {
      const record = {
        name: data.name || "未命名书籍",
        description: data.description || "",
        author: data.author || "佚名",
        createDate: (/* @__PURE__ */ new Date()).toISOString()
      };
      return db.insertTable(TABLE_NAME, record);
    },
    /**
     * 3. 获取所有书籍 (READ) - 附带卡片数量
     */
    async getBooks() {
      const sql = `
            SELECT 
                b.*, 
                COUNT(c.id) as cardCount 
            FROM ${TABLE_NAME} b
            LEFT JOIN ${CARD_TABLE_NAME} c ON b.id = c.bookId
            GROUP BY b.id
            ORDER BY b.createDate DESC;
        `;
      return db.select(sql);
    },
    /**
     * 4. 更新书籍信息 (UPDATE)
     */
    async updateBook(data) {
      if (!data.id)
        return Promise.reject(new Error("Book Update requires ID"));
      const updates = [];
      if (data.name !== void 0)
        updates.push(`name = '${data.name.replace(/'/g, "''")}'`);
      if (data.description !== void 0)
        updates.push(`description = '${data.description.replace(/'/g, "''")}'`);
      if (data.author !== void 0)
        updates.push(`author = '${data.author.replace(/'/g, "''")}'`);
      if (updates.length === 0)
        return Promise.resolve(true);
      const sql = `UPDATE ${TABLE_NAME} SET ${updates.join(", ")} WHERE id = ${data.id}`;
      return db.execute(sql);
    },
    /**
     * 5. 删除书籍 (DELETE) - 必须使用事务处理级联删除
     */
    async deleteBook(id) {
      if (!id)
        return Promise.reject(new Error("Book Delete requires ID"));
      const sqlArr = [
        // 1. 删除书籍本身
        `DELETE FROM ${TABLE_NAME} WHERE id = ${id}`,
        // 2. 级联删除所有相关的卡片
        `DELETE FROM ${CARD_TABLE_NAME} WHERE bookId = ${id}`
      ];
      return db.transaction(sqlArr);
    }
  };
  const _sfc_main$7 = {
    name: "question",
    // 命名组件
    props: {
      bookId: {
        type: Number,
        default: 1
      }
    },
    data() {
      return {
        allCards: [],
        currentCard: null,
        currentIndex: 0,
        totalCards: 0,
        isAnswerVisible: false
      };
    },
    computed: {
      progressPercent() {
        if (this.totalCards === 0)
          return 0;
        return (this.currentIndex + 1) / this.totalCards * 100;
      }
    },
    async mounted() {
      await this.initData();
    },
    methods: {
      async initData() {
        try {
          const cards = await CardService.getCardsByBookId(this.bookId);
          this.allCards = cards;
          this.totalCards = cards.length;
          this.loadNextCard();
        } catch (e) {
          formatAppLog("error", "at pages/review/question.vue:72", "加载卡片失败", e);
        }
      },
      loadNextCard() {
        this.isAnswerVisible = false;
        this.$emit("status-change", { showAnswer: false, finished: false });
        if (this.currentIndex < this.totalCards) {
          this.currentCard = this.allCards[this.currentIndex];
        } else {
          this.currentCard = null;
          this.$emit("status-change", { showAnswer: false, finished: true });
        }
      },
      // --- 供父组件调用的方法 ---
      // 1. 显示答案
      showAnswer() {
        this.isAnswerVisible = true;
        this.$emit("status-change", { showAnswer: true, finished: false });
      },
      // 2. 处理打分并跳到下一张
      // score: 1(不认识/重来), 3(一般), 5(认识/简单)
      async handleScore(score) {
        formatAppLog("log", "at pages/review/question.vue:100", `Card ID: ${this.currentCard.id}, Score: ${score}`);
        this.currentIndex++;
        this.loadNextCard();
      }
    }
  };
  function _sfc_render$6(_ctx, _cache, $props, $setup, $data, $options) {
    const _component_uni_icons = resolveEasycom(vue.resolveDynamicComponent("uni-icons"), __easycom_0);
    return vue.openBlock(), vue.createElementBlock("view", { class: "question-component" }, [
      vue.createElementVNode("view", { class: "progress-section" }, [
        vue.createElementVNode("view", { class: "progress-track" }, [
          vue.createElementVNode(
            "view",
            {
              class: "progress-fill",
              style: vue.normalizeStyle({ width: $options.progressPercent + "%" })
            },
            null,
            4
            /* STYLE */
          )
        ]),
        vue.createElementVNode(
          "text",
          { class: "progress-text" },
          vue.toDisplayString($data.currentIndex + 1) + " / " + vue.toDisplayString($data.totalCards),
          1
          /* TEXT */
        )
      ]),
      $data.currentCard ? (vue.openBlock(), vue.createElementBlock("view", {
        key: 0,
        class: "card-wrapper"
      }, [
        vue.createElementVNode("view", { class: "question-box" }, [
          vue.createElementVNode("view", { class: "label-tag" }, "Question"),
          vue.createElementVNode(
            "text",
            { class: "question-text" },
            vue.toDisplayString($data.currentCard.title),
            1
            /* TEXT */
          )
        ]),
        $data.isAnswerVisible ? (vue.openBlock(), vue.createElementBlock("view", {
          key: 0,
          class: "answer-box fade-in-up"
        }, [
          vue.createElementVNode("view", { class: "divider" }),
          vue.createElementVNode("view", { class: "label-tag answer-tag" }, "Answer"),
          vue.createElementVNode(
            "text",
            { class: "answer-text" },
            vue.toDisplayString($data.currentCard.content),
            1
            /* TEXT */
          )
        ])) : vue.createCommentVNode("v-if", true)
      ])) : (vue.openBlock(), vue.createElementBlock("view", {
        key: 1,
        class: "empty-state"
      }, [
        vue.createVNode(_component_uni_icons, {
          type: "checkbox-filled",
          size: "80",
          color: "#00cc99"
        }),
        vue.createElementVNode("text", { class: "finish-title" }, "复习完成!"),
        vue.createElementVNode("text", { class: "finish-sub" }, "今天又是进步的一天")
      ]))
    ]);
  }
  const PagesReviewQuestion = /* @__PURE__ */ _export_sfc(_sfc_main$7, [["render", _sfc_render$6], ["__scopeId", "data-v-e7a64466"], ["__file", "D:/project/project-js/Project/UniApp/Learn01/pages/review/question.vue"]]);
  const _sfc_main$6 = {
    data() {
      return {
        isAnswerShown: false,
        // 答案是否已显示
        isFinished: false,
        // 是否全部复习完
        bookId: 1
        // 示例ID，应从onLoad获取
      };
    },
    components: {
      "question": PagesReviewQuestion
    },
    methods: {
      goBack() {
        uni.navigateBack({ delta: 1 });
      },
      // 监听子组件的状态变化
      onStatusChange(status) {
        this.isAnswerShown = status.showAnswer;
        this.isFinished = status.finished;
      },
      // 点击“不认识” (打分 1)
      handleUnknow() {
        if (!this.isAnswerShown) {
          this.$refs.reviewCard.showAnswer();
        } else {
          this.$refs.reviewCard.handleScore(1);
        }
      },
      // 点击“我认识” (打分 5)
      handleKnow() {
        if (!this.isAnswerShown) {
          this.$refs.reviewCard.showAnswer();
        } else {
          this.$refs.reviewCard.handleScore(5);
        }
      }
      // showHint 已被移除，因为卡片组件已包含答案
    }
  };
  function _sfc_render$5(_ctx, _cache, $props, $setup, $data, $options) {
    const _component_uni_icons = resolveEasycom(vue.resolveDynamicComponent("uni-icons"), __easycom_0);
    const _component_question = vue.resolveComponent("question");
    return vue.openBlock(), vue.createElementBlock("view", { class: "page-wrapper" }, [
      vue.createElementVNode("view", { class: "custom-header" }, [
        vue.createElementVNode("view", { class: "status-bar" }),
        vue.createElementVNode("view", { class: "nav-box" }, [
          vue.createElementVNode("view", {
            class: "nav-back",
            onClick: _cache[0] || (_cache[0] = (...args) => $options.goBack && $options.goBack(...args))
          }, [
            vue.createVNode(_component_uni_icons, {
              type: "back",
              size: "30",
              color: "#333"
            })
          ]),
          vue.createElementVNode("view", { class: "nav-icons" }, [
            vue.createVNode(_component_uni_icons, {
              type: "brush",
              size: "26",
              color: "#333"
            }),
            vue.createVNode(_component_uni_icons, {
              type: "search",
              size: "26",
              color: "#333",
              class: "icon-margin"
            }),
            vue.createVNode(_component_uni_icons, {
              type: "star",
              size: "26",
              color: "#333",
              class: "icon-margin"
            }),
            vue.createVNode(_component_uni_icons, {
              type: "more",
              size: "26",
              color: "#333",
              class: "icon-margin"
            })
          ])
        ])
      ]),
      vue.createElementVNode("view", { class: "content-area" }, [
        vue.createElementVNode("view", { class: "md-wrapper" }, [
          vue.createVNode(_component_question, {
            ref: "reviewCard",
            bookId: $data.bookId,
            onStatusChange: $options.onStatusChange
          }, null, 8, ["bookId", "onStatusChange"])
        ])
      ]),
      !$data.isFinished ? (vue.openBlock(), vue.createElementBlock("view", {
        key: 0,
        class: "footer-area"
      }, [
        vue.createElementVNode("view", { class: "btn-group" }, [
          vue.createElementVNode(
            "button",
            {
              class: "action-btn unknow-btn",
              onClick: _cache[1] || (_cache[1] = (...args) => $options.handleUnknow && $options.handleUnknow(...args))
            },
            vue.toDisplayString($data.isAnswerShown ? "不认识 (Next)" : "不认识"),
            1
            /* TEXT */
          ),
          vue.createElementVNode(
            "button",
            {
              class: "action-btn know-btn",
              onClick: _cache[2] || (_cache[2] = (...args) => $options.handleKnow && $options.handleKnow(...args))
            },
            vue.toDisplayString($data.isAnswerShown ? "我认识 (Next)" : "我认识"),
            1
            /* TEXT */
          )
        ])
      ])) : vue.createCommentVNode("v-if", true)
    ]);
  }
  const PagesPage1Page1 = /* @__PURE__ */ _export_sfc(_sfc_main$6, [["render", _sfc_render$5], ["__scopeId", "data-v-3a396a66"], ["__file", "D:/project/project-js/Project/UniApp/Learn01/pages/page1/page1.vue"]]);
  const _sfc_main$5 = {
    components: {
      question: PagesReviewQuestion
    },
    data() {
      return {
        bookId: 1,
        // 可以从 onLoad options 获取
        isAnswerShown: false,
        // 答案是否已显示
        isFinished: false
        // 是否全部复习完
      };
    },
    onLoad(options) {
      if (options.bookId) {
        this.bookId = parseInt(options.bookId);
      }
    },
    methods: {
      goBack() {
        uni.navigateBack({ delta: 1 });
      },
      // 监听子组件的状态变化
      onStatusChange(status) {
        this.isAnswerShown = status.showAnswer;
        this.isFinished = status.finished;
      },
      // 点击“不认识”
      handleUnknow() {
        if (!this.isAnswerShown) {
          this.$refs.reviewCard.showAnswer();
        } else {
          this.$refs.reviewCard.handleScore(1);
        }
      },
      // 点击“我认识”
      handleKnow() {
        if (!this.isAnswerShown) {
          this.$refs.reviewCard.showAnswer();
        } else {
          this.$refs.reviewCard.handleScore(5);
        }
      }
    }
  };
  function _sfc_render$4(_ctx, _cache, $props, $setup, $data, $options) {
    const _component_uni_icons = resolveEasycom(vue.resolveDynamicComponent("uni-icons"), __easycom_0);
    const _component_question = vue.resolveComponent("question");
    return vue.openBlock(), vue.createElementBlock("view", { class: "page-wrapper" }, [
      vue.createElementVNode("view", { class: "custom-header" }, [
        vue.createElementVNode("view", { class: "status-bar" }),
        vue.createElementVNode("view", { class: "nav-box" }, [
          vue.createElementVNode("view", {
            class: "nav-back",
            onClick: _cache[0] || (_cache[0] = (...args) => $options.goBack && $options.goBack(...args))
          }, [
            vue.createVNode(_component_uni_icons, {
              type: "back",
              size: "30",
              color: "#333"
            })
          ]),
          vue.createElementVNode("view", { class: "nav-icons" }, [
            vue.createVNode(_component_uni_icons, {
              type: "more",
              size: "26",
              color: "#333"
            })
          ])
        ])
      ]),
      vue.createElementVNode("view", { class: "content-area" }, [
        vue.createElementVNode("view", { class: "md-wrapper" }, [
          vue.createVNode(_component_question, {
            ref: "reviewCard",
            bookId: $data.bookId,
            onStatusChange: $options.onStatusChange
          }, null, 8, ["bookId", "onStatusChange"])
        ])
      ]),
      !$data.isFinished ? (vue.openBlock(), vue.createElementBlock("view", {
        key: 0,
        class: "footer-area"
      }, [
        vue.createElementVNode("view", { class: "btn-group" }, [
          vue.createElementVNode(
            "button",
            {
              class: "action-btn unknow-btn",
              onClick: _cache[1] || (_cache[1] = (...args) => $options.handleUnknow && $options.handleUnknow(...args))
            },
            vue.toDisplayString($data.isAnswerShown ? "不认识 (Next)" : "不认识"),
            1
            /* TEXT */
          ),
          vue.createElementVNode(
            "button",
            {
              class: "action-btn know-btn",
              onClick: _cache[2] || (_cache[2] = (...args) => $options.handleKnow && $options.handleKnow(...args))
            },
            vue.toDisplayString($data.isAnswerShown ? "下一个 (Next)" : "我认识 (Show)"),
            1
            /* TEXT */
          )
        ])
      ])) : vue.createCommentVNode("v-if", true)
    ]);
  }
  const PagesPage2Page1 = /* @__PURE__ */ _export_sfc(_sfc_main$5, [["render", _sfc_render$4], ["__scopeId", "data-v-6f06f4af"], ["__file", "D:/project/project-js/Project/UniApp/Learn01/pages/page2/page1.vue"]]);
  const _sfc_main$4 = {
    data() {
      return { books: [] };
    },
    onShow() {
      this.loadData();
    },
    methods: {
      async loadData() {
        await BookService.initTable();
        this.books = await BookService.getBooks();
      },
      goAddBook() {
        uni.navigateTo({ url: "/pages/test/book-form" });
      },
      goEditBook(book) {
        uni.navigateTo({
          url: `/pages/test/book-form?id=${book.id}`
        });
      },
      goCardList(book) {
        uni.navigateTo({
          url: `/pages/test/card-list?bookId=${book.id}&bookName=${book.name}`
        });
      },
      handleDelete(book) {
        uni.showModal({
          title: "确认删除",
          content: `确定删除《${book.name}》及其所有卡片吗？`,
          success: async (res) => {
            if (res.confirm) {
              await BookService.deleteBook(book.id);
              this.loadData();
              uni.showToast({ title: "删除成功" });
            }
          }
        });
      }
    }
  };
  function _sfc_render$3(_ctx, _cache, $props, $setup, $data, $options) {
    return vue.openBlock(), vue.createElementBlock("view", { class: "container" }, [
      vue.createElementVNode("view", { class: "header-bar" }, [
        vue.createElementVNode("text", { class: "title" }, "我的书架"),
        vue.createElementVNode("button", {
          class: "add-btn",
          size: "mini",
          onClick: _cache[0] || (_cache[0] = (...args) => $options.goAddBook && $options.goAddBook(...args))
        }, "+ 新建书籍")
      ]),
      vue.createElementVNode("view", { class: "list-content" }, [
        $data.books.length === 0 ? (vue.openBlock(), vue.createElementBlock("view", {
          key: 0,
          class: "empty-state"
        }, " 暂无书籍，快去创建一本吧！ ")) : vue.createCommentVNode("v-if", true),
        (vue.openBlock(true), vue.createElementBlock(
          vue.Fragment,
          null,
          vue.renderList($data.books, (book, index) => {
            return vue.openBlock(), vue.createElementBlock("view", {
              key: book.id,
              class: "book-item",
              onClick: ($event) => $options.goCardList(book)
            }, [
              vue.createElementVNode("view", { class: "book-main" }, [
                vue.createElementVNode("view", { class: "book-title-row" }, [
                  vue.createElementVNode(
                    "text",
                    { class: "book-name" },
                    vue.toDisplayString(book.name),
                    1
                    /* TEXT */
                  ),
                  vue.createElementVNode(
                    "text",
                    { class: "book-count" },
                    vue.toDisplayString(book.cardCount || 0) + "张卡片",
                    1
                    /* TEXT */
                  )
                ]),
                vue.createElementVNode(
                  "text",
                  { class: "book-desc" },
                  vue.toDisplayString(book.description || "暂无描述"),
                  1
                  /* TEXT */
                ),
                vue.createElementVNode(
                  "text",
                  { class: "book-author" },
                  "作者: " + vue.toDisplayString(book.author),
                  1
                  /* TEXT */
                )
              ]),
              vue.createElementVNode("view", { class: "book-actions" }, [
                vue.createElementVNode("button", {
                  size: "mini",
                  class: "edit-btn",
                  onClick: vue.withModifiers(($event) => $options.goEditBook(book), ["stop"])
                }, "编辑", 8, ["onClick"]),
                vue.createElementVNode("button", {
                  size: "mini",
                  class: "del-btn",
                  onClick: vue.withModifiers(($event) => $options.handleDelete(book), ["stop"])
                }, "删除", 8, ["onClick"])
              ])
            ], 8, ["onClick"]);
          }),
          128
          /* KEYED_FRAGMENT */
        ))
      ])
    ]);
  }
  const PagesTestBookList = /* @__PURE__ */ _export_sfc(_sfc_main$4, [["render", _sfc_render$3], ["__scopeId", "data-v-cba3bd75"], ["__file", "D:/project/project-js/Project/UniApp/Learn01/pages/test/book-list.vue"]]);
  const _sfc_main$3 = {
    data() {
      return {
        isEdit: false,
        form: {
          id: null,
          name: "",
          author: "",
          description: ""
        }
      };
    },
    async onLoad(options) {
      if (options.id) {
        this.isEdit = true;
        uni.setNavigationBarTitle({ title: "编辑书籍" });
        const books = await BookService.getBooks();
        const book = books.find((b) => b.id == options.id);
        if (book) {
          this.form = { ...book };
        }
      }
    },
    methods: {
      async handleSave() {
        if (!this.form.name)
          return uni.showToast({ title: "书名不能为空", icon: "none" });
        try {
          if (this.isEdit) {
            await BookService.updateBook(this.form);
          } else {
            await BookService.addBook(this.form);
          }
          uni.showToast({ title: "保存成功" });
          setTimeout(() => uni.navigateBack(), 800);
        } catch (e) {
          uni.showToast({ title: "操作失败", icon: "none" });
          formatAppLog("error", "at pages/test/book-form.vue:63", e);
        }
      }
    }
  };
  function _sfc_render$2(_ctx, _cache, $props, $setup, $data, $options) {
    return vue.openBlock(), vue.createElementBlock("view", { class: "container" }, [
      vue.createElementVNode("view", { class: "form-group" }, [
        vue.createElementVNode("view", { class: "form-item" }, [
          vue.createElementVNode("text", { class: "label" }, "书籍名称"),
          vue.withDirectives(vue.createElementVNode(
            "input",
            {
              class: "input",
              "onUpdate:modelValue": _cache[0] || (_cache[0] = ($event) => $data.form.name = $event),
              placeholder: "请输入书籍名称 (必填)"
            },
            null,
            512
            /* NEED_PATCH */
          ), [
            [vue.vModelText, $data.form.name]
          ])
        ]),
        vue.createElementVNode("view", { class: "form-item" }, [
          vue.createElementVNode("text", { class: "label" }, "作者"),
          vue.withDirectives(vue.createElementVNode(
            "input",
            {
              class: "input",
              "onUpdate:modelValue": _cache[1] || (_cache[1] = ($event) => $data.form.author = $event),
              placeholder: "请输入作者"
            },
            null,
            512
            /* NEED_PATCH */
          ), [
            [vue.vModelText, $data.form.author]
          ])
        ]),
        vue.createElementVNode("view", { class: "form-item" }, [
          vue.createElementVNode("text", { class: "label" }, "描述"),
          vue.withDirectives(vue.createElementVNode(
            "textarea",
            {
              class: "textarea",
              "onUpdate:modelValue": _cache[2] || (_cache[2] = ($event) => $data.form.description = $event),
              placeholder: "请输入书籍描述"
            },
            null,
            512
            /* NEED_PATCH */
          ), [
            [vue.vModelText, $data.form.description]
          ])
        ])
      ]),
      vue.createElementVNode("button", {
        class: "save-btn",
        onClick: _cache[3] || (_cache[3] = (...args) => $options.handleSave && $options.handleSave(...args))
      }, "保存")
    ]);
  }
  const PagesTestBookForm = /* @__PURE__ */ _export_sfc(_sfc_main$3, [["render", _sfc_render$2], ["__scopeId", "data-v-ad483b52"], ["__file", "D:/project/project-js/Project/UniApp/Learn01/pages/test/book-form.vue"]]);
  const _sfc_main$2 = {
    data() {
      return {
        bookId: null,
        bookName: "",
        cards: []
      };
    },
    onLoad(options) {
      this.bookId = parseInt(options.bookId);
      this.bookName = options.bookName || "未知书籍";
    },
    onShow() {
      this.loadData();
    },
    methods: {
      async loadData() {
        if (this.bookId) {
          this.cards = await CardService.getCardsByBookId(this.bookId);
        }
      },
      goAddCard() {
        uni.navigateTo({
          url: `/pages/test/card-form?bookId=${this.bookId}`
        });
      },
      goEditCard(card) {
        uni.navigateTo({
          url: `/pages/test/card-form?id=${card.id}&bookId=${this.bookId}`
        });
      },
      handleDelete(card) {
        uni.showModal({
          title: "删除",
          content: "确定删除这张卡片吗？",
          success: async (res) => {
            if (res.confirm) {
              await CardService.deleteCard(card.id);
              this.loadData();
              uni.showToast({ title: "已删除" });
            }
          }
        });
      }
    }
  };
  function _sfc_render$1(_ctx, _cache, $props, $setup, $data, $options) {
    const _component_uni_icons = resolveEasycom(vue.resolveDynamicComponent("uni-icons"), __easycom_0);
    return vue.openBlock(), vue.createElementBlock("view", { class: "container" }, [
      vue.createElementVNode("view", { class: "header" }, [
        vue.createElementVNode(
          "text",
          { class: "subtitle" },
          "所属书籍: " + vue.toDisplayString($data.bookName),
          1
          /* TEXT */
        ),
        vue.createElementVNode("button", {
          class: "add-btn",
          size: "mini",
          onClick: _cache[0] || (_cache[0] = (...args) => $options.goAddCard && $options.goAddCard(...args))
        }, "+ 添加卡片")
      ]),
      vue.createElementVNode("view", { class: "list" }, [
        $data.cards.length === 0 ? (vue.openBlock(), vue.createElementBlock("view", {
          key: 0,
          class: "empty-state"
        }, "这本书还是空的")) : vue.createCommentVNode("v-if", true),
        (vue.openBlock(true), vue.createElementBlock(
          vue.Fragment,
          null,
          vue.renderList($data.cards, (card, index) => {
            return vue.openBlock(), vue.createElementBlock("view", {
              key: card.id,
              class: "card-item"
            }, [
              vue.createElementVNode("view", { class: "card-content" }, [
                vue.createElementVNode(
                  "text",
                  { class: "card-title" },
                  vue.toDisplayString(card.title),
                  1
                  /* TEXT */
                ),
                vue.createElementVNode(
                  "text",
                  { class: "card-detail" },
                  vue.toDisplayString(card.content),
                  1
                  /* TEXT */
                )
              ]),
              vue.createElementVNode("view", { class: "card-actions" }, [
                vue.createVNode(_component_uni_icons, {
                  type: "compose",
                  size: "24",
                  color: "#007aff",
                  onClick: ($event) => $options.goEditCard(card)
                }, null, 8, ["onClick"]),
                vue.createVNode(_component_uni_icons, {
                  type: "trash",
                  size: "24",
                  color: "#ff4d4f",
                  style: { "margin-left": "30rpx" },
                  onClick: ($event) => $options.handleDelete(card)
                }, null, 8, ["onClick"])
              ])
            ]);
          }),
          128
          /* KEYED_FRAGMENT */
        ))
      ])
    ]);
  }
  const PagesTestCardList = /* @__PURE__ */ _export_sfc(_sfc_main$2, [["render", _sfc_render$1], ["__scopeId", "data-v-2178f141"], ["__file", "D:/project/project-js/Project/UniApp/Learn01/pages/test/card-list.vue"]]);
  const _sfc_main$1 = {
    data() {
      return {
        isEdit: false,
        form: {
          id: null,
          bookId: null,
          title: "",
          content: ""
        }
      };
    },
    async onLoad(options) {
      this.form.bookId = parseInt(options.bookId);
      if (options.id) {
        this.isEdit = true;
        this.form.id = parseInt(options.id);
        uni.setNavigationBarTitle({ title: "编辑卡片" });
        const card = await CardService.getCardById(this.form.id);
        if (card) {
          this.form.title = card.title;
          this.form.content = card.content;
        }
      }
    },
    methods: {
      async handleSave() {
        if (!this.form.title)
          return uni.showToast({ title: "标题不能为空", icon: "none" });
        try {
          if (this.isEdit) {
            await CardService.updateCard({
              id: this.form.id,
              title: this.form.title,
              content: this.form.content
            });
          } else {
            await CardService.addCard({
              bookId: this.form.bookId,
              title: this.form.title,
              content: this.form.content
            });
          }
          uni.showToast({ title: "保存成功" });
          setTimeout(() => uni.navigateBack(), 800);
        } catch (e) {
          formatAppLog("error", "at pages/test/card-form.vue:70", e);
          uni.showToast({ title: "保存失败", icon: "none" });
        }
      }
    }
  };
  function _sfc_render(_ctx, _cache, $props, $setup, $data, $options) {
    return vue.openBlock(), vue.createElementBlock("view", { class: "container" }, [
      vue.createElementVNode("view", { class: "form-group" }, [
        vue.createElementVNode("view", { class: "form-item" }, [
          vue.createElementVNode("text", { class: "label" }, "标题 (问题/正面)"),
          vue.withDirectives(vue.createElementVNode(
            "input",
            {
              class: "input",
              "onUpdate:modelValue": _cache[0] || (_cache[0] = ($event) => $data.form.title = $event),
              placeholder: "例如: Abandon"
            },
            null,
            512
            /* NEED_PATCH */
          ), [
            [vue.vModelText, $data.form.title]
          ])
        ]),
        vue.createElementVNode("view", { class: "form-item" }, [
          vue.createElementVNode("text", { class: "label" }, "内容 (答案/背面)"),
          vue.withDirectives(vue.createElementVNode(
            "textarea",
            {
              class: "textarea",
              "onUpdate:modelValue": _cache[1] || (_cache[1] = ($event) => $data.form.content = $event),
              placeholder: "例如: v. 放弃，遗弃"
            },
            null,
            512
            /* NEED_PATCH */
          ), [
            [vue.vModelText, $data.form.content]
          ])
        ])
      ]),
      vue.createElementVNode("button", {
        class: "save-btn",
        onClick: _cache[2] || (_cache[2] = (...args) => $options.handleSave && $options.handleSave(...args))
      }, "保存卡片")
    ]);
  }
  const PagesTestCardForm = /* @__PURE__ */ _export_sfc(_sfc_main$1, [["render", _sfc_render], ["__scopeId", "data-v-d4aed97c"], ["__file", "D:/project/project-js/Project/UniApp/Learn01/pages/test/card-form.vue"]]);
  __definePage("pages/index/index", PagesIndexIndex);
  __definePage("pages/page1/page1", PagesPage1Page1);
  __definePage("pages/page2/page1", PagesPage2Page1);
  __definePage("pages/review/question", PagesReviewQuestion);
  __definePage("pages/test/book-list", PagesTestBookList);
  __definePage("pages/test/book-form", PagesTestBookForm);
  __definePage("pages/test/card-list", PagesTestCardList);
  __definePage("pages/test/card-form", PagesTestCardForm);
  const _sfc_main = {
    onLaunch: function() {
      formatAppLog("warn", "at App.vue:4", "当前组件仅支持 uni_modules 目录结构 ，请升级 HBuilderX 到 3.1.0 版本以上！");
      formatAppLog("log", "at App.vue:5", "App Launch");
    },
    onShow: function() {
      formatAppLog("log", "at App.vue:8", "App Show");
    },
    onHide: function() {
      formatAppLog("log", "at App.vue:11", "App Hide");
    }
  };
  const App = /* @__PURE__ */ _export_sfc(_sfc_main, [["__file", "D:/project/project-js/Project/UniApp/Learn01/App.vue"]]);
  function createApp() {
    const app = vue.createVueApp(App);
    return {
      app
    };
  }
  const { app: __app__, Vuex: __Vuex__, Pinia: __Pinia__ } = createApp();
  uni.Vuex = __Vuex__;
  uni.Pinia = __Pinia__;
  __app__.provide("__globalStyles", __uniConfig.styles);
  __app__._component.mpType = "app";
  __app__._component.render = () => {
  };
  __app__.mount("#app");
})(Vue);
