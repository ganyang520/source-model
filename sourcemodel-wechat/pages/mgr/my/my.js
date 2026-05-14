const app = getApp();
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    username: '',
    nickName: '',
    version: '1.0.0'
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadUserInfo();
  },

  loadUserInfo() {
    const username = wx.getStorageSync('username') || '';
    const nickName = wx.getStorageSync('nickName') || '';

    // 尝试获取小程序版本号
    try {
      const accountInfo = wx.getAccountInfoSync();
      this.setData({ version: accountInfo.miniProgram.version || '1.0.0' });
    } catch (e) {
      // 开发工具中可能不可用，使用默认值
    }

    this.setData({ username, nickName });
  },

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

  goToLog() {
    wx.navigateTo({ url: '/pages/mgr/log/log' });
  },

  goToReport() {
    wx.navigateTo({ url: '/pages/mgr/report/export' });
  },

  handleLogout() {
    wx.showModal({
      title: '确认退出',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          app.logout();
        }
      }
    });
  }
});
