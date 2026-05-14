// pages/ops/report/report.js
const app = getApp();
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

    const token = wx.getStorageSync('token');
    if (!token) {
      wx.showToast({ title: '登录已过期，请重新登录', icon: 'none' });
      return;
    }

    wx.showModal({
      title: '确认导出',
      content: `确定要导出${typeText}吗？`,
      confirmColor: '#1890ff',
      success: (res) => {
        if (res.confirm) {
          wx.showLoading({ title: '生成报表中...' });

          wx.downloadFile({
            url: `http://localhost:51610/device/deviceReport?token=${encodeURIComponent(token)}`,
            timeout: 30000,
            success: (downloadRes) => {
              wx.hideLoading();
              if (downloadRes.statusCode === 200) {
                wx.openDocument({
                  filePath: downloadRes.tempFilePath,
                  fileType: 'xlsx',
                  showMenu: true,
                  success: () => {
                    const now = new Date();
                    const timeStr = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')} ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`;
                    this.setData({ lastReportTime: timeStr });
                    wx.setStorageSync('lastReportTime', timeStr);
                    wx.showToast({ title: '报表导出成功', icon: 'success' });
                  },
                  fail: (err) => {
                    console.error('打开文件失败:', err);
                    wx.showToast({ title: '文件已下载，请在文件管理中查看', icon: 'none' });
                  }
                });
              } else {
                wx.showToast({ title: '导出失败，请重试', icon: 'none' });
              }
            },
            fail: (err) => {
              wx.hideLoading();
              console.error('下载失败:', err);
              wx.showToast({ title: '网络错误，下载失败', icon: 'none' });
            }
          });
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
