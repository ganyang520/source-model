// pages/ops/my/my.js
const app = getApp();
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    userInfo: {
      name: '',
      username: '',
      role: 'operator'
    }
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadUserInfo();
  },

  /**
   * 加载用户信息
   */
  loadUserInfo() {
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo) {
      this.setData({ userInfo });
    }
  },

  /**
   * 跳转到报表页
   */
  goToReport() {
    wx.navigateTo({
      url: '/pages/ops/report/report'
    });
  },

  /**
   * 跳转到设备页
   */
  goToDevice() {
    wx.switchTab({
      url: '/pages/ops/device/device'
    });
  },

  /**
   * 跳转到告警页
   */
  goToAlert() {
    wx.switchTab({
      url: '/pages/ops/alert/alert'
    });
  },

  /**
   * 退出登录
   */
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
