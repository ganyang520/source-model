const app = getApp();
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    logList: [],
    page: 1,
    pageSize: 10,
    hasMore: true,
    loadingMore: false
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadLogs(true);
  },

  onPullDownRefresh() {
    this.setData({ page: 1, hasMore: true });
    this.loadLogs(true).then(() => {
      wx.stopPullDownRefresh();
    });
  },

  onReachBottom() {
    if (!this.data.hasMore || this.data.loadingMore) return;
    this.setData({ loadingMore: true });
    this.loadLogs(false).finally(() => {
      this.setData({ loadingMore: false });
    });
  },

  async loadLogs(reset) {
    try {
      // TODO: 调用后端接口
      // const res = await get('/mgr/logs', { page: this.data.page, pageSize: this.data.pageSize });
      await this.mockLoadLogs(reset);
    } catch (error) {
      console.error('加载日志失败:', error);
      wx.showToast({ title: '加载失败', icon: 'none' });
    }
  },

  mockLoadLogs(reset) {
    const allLogs = [
      { id: 1,  operator: '李运营', time: '2026-05-10 11:30:25', typeText: '策略修改', typeClass: 'strategy', content: '修改了充放电策略，将运行模式从经济模式切换为备电模式' },
      { id: 2,  operator: '李运营', time: '2026-05-10 09:15:00', typeText: '报表导出', typeClass: 'export',   content: '导出了收益分析周报（2026-05-03 至 2026-05-09）' },
      { id: 3,  operator: '李运营', time: '2026-05-09 16:45:30', typeText: '电价调整', typeClass: 'price',    content: '调整了谷时段电价，从 0.35 元/kWh 调整为 0.32 元/kWh' },
      { id: 4,  operator: '李运营', time: '2026-05-09 14:20:15', typeText: '充放电',   typeClass: 'charge',   content: '添加了新的放电时段：18:00-20:00' },
      { id: 5,  operator: '张运营', time: '2026-05-09 10:08:42', typeText: '报表导出', typeClass: 'export',   content: '导出了月度收益汇总报表（2026年4月）' },
      { id: 6,  operator: '李运营', time: '2026-05-08 17:30:00', typeText: '策略修改', typeClass: 'strategy', content: '将峰时段电价从 1.25 元/kWh 调整为 1.30 元/kWh' },
      { id: 7,  operator: '张运营', time: '2026-05-08 15:12:33', typeText: '电价调整', typeClass: 'price',    content: '新增了尖峰时段（12:00-14:00）电价 1.50 元/kWh' },
      { id: 8,  operator: '李运营', time: '2026-05-08 11:00:18', typeText: '充放电',   typeClass: 'charge',   content: '调整了充电时段：从 23:00-07:00 扩展为 22:00-08:00' },
      { id: 9,  operator: '张运营', time: '2026-05-07 16:45:55', typeText: '报表导出', typeClass: 'export',   content: '导出了设备收益排行报表' },
      { id: 10, operator: '李运营', time: '2026-05-07 14:20:30', typeText: '策略修改', typeClass: 'strategy', content: '设置了默认电价策略为"夏季峰谷电价"方案' },
      { id: 11, operator: '张运营', time: '2026-05-07 09:35:12', typeText: '充放电',   typeClass: 'charge',   content: '将备电模式下的最低SOC阈值从20%调整为30%' },
      { id: 12, operator: '李运营', time: '2026-05-06 16:10:44', typeText: '电价调整', typeClass: 'price',    content: '批量调整了平时段电价，统一上调 0.05 元/kWh' }
    ];

    return new Promise((resolve) => {
      setTimeout(() => {
        if (reset) {
          this.setData({ logList: allLogs.slice(0, this.data.pageSize), page: 1, hasMore: allLogs.length > this.data.pageSize });
        } else {
          const nextPage = this.data.page + 1;
          const start = this.data.logList.length;
          const end = start + this.data.pageSize;
          const more = allLogs.slice(start, end);
          const hasMore = end < allLogs.length;

          this.setData({
            logList: [...this.data.logList, ...more],
            page: nextPage,
            hasMore
          });
        }
        resolve();
      }, 500);
    });
  }
});
