// pages/ops/report/report.js
const app = getApp();
const { get, post } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    lastReportTime: ''
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadLastReportTime();
  },

  loadLastReportTime() {
    try {
      const cached = wx.getStorageSync('lastReportTime');
      if (cached) {
        this.setData({ lastReportTime: cached });
      } else {
        const now = new Date();
        const defaultTime = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate() - 1).padStart(2, '0')} 18:30:00`;
        this.setData({ lastReportTime: defaultTime });
      }
    } catch (error) {
      console.error('加载失败:', error);
      this.setData({ lastReportTime: '2026-05-09 18:30:00' });
    }
  },

  exportReport(e) {
    const type = e.currentTarget.dataset.type;
    const typeText = type === 'weekly' ? '运维周报' : '运维月报';

    wx.showModal({
      title: '确认导出',
      content: `确定要导出${typeText}吗？`,
      confirmColor: '#1890ff',
      success: (res) => {
        if (res.confirm) {
          const baseUrl = 'https://storage.example.com/reports';
          const files = {
            weekly: `${baseUrl}/ops-weekly-report-2026-05-10.xlsx`,
            monthly: `${baseUrl}/ops-monthly-report-2026-04.xlsx`
          };

          wx.showModal({
            title: '导出成功',
            content: `下载链接：\n${files[type]}`,
            showCancel: false,
            confirmText: '知道了',
            confirmColor: '#1890ff'
          });

          const now = new Date();
          const timeStr = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`;
          this.setData({ lastReportTime: timeStr });
          wx.setStorageSync('lastReportTime', timeStr);
        }
      }
    });
  },

  goBack() {
    wx.navigateBack({
      fail: () => {
        wx.redirectTo({ url: '/pages/ops/home/home' });
      }
    });
  }
});
