// pages/mgr/home/home.js
const app = getApp();
const { get } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    sidebarVisible: false,
    revenue: {
      today: '0.00',
      week: '0.00',
      month: '0.00'
    },
    chartData: [],
    chartMax: 0,
    chartReady: false,
    currentPage: 'home'
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadRevenueData();
  },

  onShow() {
    this.loadRevenueData();
    this.startPolling();
  },

  onHide() {
    this.stopPolling();
  },

  onUnload() {
    this.stopPolling();
  },

  startPolling() {
    if (this._pollTimer) return;
    this._pollTimer = setInterval(() => {
      this.loadRevenueData();
    }, 30000);
  },

  stopPolling() {
    if (this._pollTimer) {
      clearInterval(this._pollTimer);
      this._pollTimer = null;
    }
  },

  onPullDownRefresh() {
    this.loadRevenueData().then(() => {
      wx.stopPullDownRefresh();
    });
  },

  async loadRevenueData() {
    try {
      const res = await get('/revenue/summary', {}, 'device');
      if (res.code === 200 && res.data) {
        const { today, week, month, chartData } = res.data;
        const max = chartData && chartData.length > 0
          ? Math.max(...chartData.map(d => d.value))
          : 0;
        this.setData({
          revenue: {
            today: Number(today).toFixed(2),
            week: Number(week).toFixed(2),
            month: Number(month).toFixed(2)
          },
          chartData: chartData || [],
          chartMax: max,
          chartReady: true
        });
      } else {
        this.setData({ chartReady: true });
      }
    } catch (error) {
      console.error('加载收益数据失败:', error);
      this.setData({ chartReady: true });
    }
  },

  // 侧边栏
  onToggleSidebar() {
    this.setData({ sidebarVisible: !this.data.sidebarVisible });
  },

  onNavTo(e) {
    const page = e.currentTarget.dataset.page;
    const routes = {
      home: '/pages/mgr/home/home',
      priceStrategy: '/pages/mgr/priceStrategy/priceStrategy',
      chargeStrategy: '/pages/mgr/chargeStrategy/chargeStrategy',
      revenue: '/pages/mgr/revenue/revenue',
      ranking: '/pages/mgr/ranking/ranking',
      report: '/pages/mgr/report/export'
    };
    const url = routes[page];
    this.setData({ sidebarVisible: false, currentPage: page });
    if (url && url !== '/pages/mgr/home/home') {
      wx.navigateTo({ url });
    }
  },

  // 快捷入口
  goToPriceStrategy() {
    wx.navigateTo({ url: '/pages/mgr/priceStrategy/priceStrategy' });
  },
  goToChargeStrategy() {
    wx.navigateTo({ url: '/pages/mgr/chargeStrategy/chargeStrategy' });
  },
  goToRevenue() {
    wx.navigateTo({ url: '/pages/mgr/revenue/revenue' });
  },
  goToRanking() {
    wx.navigateTo({ url: '/pages/mgr/ranking/ranking' });
  },

  // 退出登录
  onLogout() {
    wx.showModal({
      title: '确认退出',
      content: '确定要退出登录吗？',
      confirmColor: '#f5222d',
      success: (res) => {
        if (res.confirm) {
          app.logout();
        }
      }
    });
  }
});
