// pages/mgr/report/export.js
const app = getApp();

Page({
  data: {
    startDate: '',
    endDate: ''
  },

  onLoad() {
    const now = new Date();
    const weekAgo = new Date(now.getTime() - 7 * 24 * 3600 * 1000);
    this.setData({
      endDate: this.fmt(now),
      startDate: this.fmt(weekAgo)
    });
  },

  fmt(d) {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  },

  onStartDateChange(e) {
    this.setData({ startDate: e.detail.value });
  },

  onEndDateChange(e) {
    this.setData({ endDate: e.detail.value });
  },

  handleExport() {
    const { startDate, endDate } = this.data;

    if (new Date(startDate).getTime() > new Date(endDate).getTime()) {
      wx.showToast({ title: '开始日期不能晚于结束日期', icon: 'none' });
      return;
    }

    wx.showModal({
      title: '确认导出',
      content: `导出 ${startDate} 至 ${endDate} 的收益分析报表？`,
      confirmColor: '#52c41a',
      success: (res) => {
        if (res.confirm) {
          this.doExport();
        }
      }
    });
  },

  doExport() {
    const { startDate, endDate } = this.data;
    const token = wx.getStorageSync('token');
    if (!token) {
      wx.showToast({ title: '登录已过期，请重新登录', icon: 'none' });
      return;
    }

    wx.showLoading({ title: '生成报表中...' });

    wx.downloadFile({
      url: `http://localhost:51610/revenue/report?startDate=${startDate}&endDate=${endDate}&token=${encodeURIComponent(token)}`,
      timeout: 30000,
      success: (res) => {
        wx.hideLoading();
        if (res.statusCode === 200) {
          wx.openDocument({
            filePath: res.tempFilePath,
            fileType: 'xlsx',
            showMenu: true,
            success: () => {
              wx.showToast({ title: '报表导出成功', icon: 'success', duration: 1500 });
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
  },

  goBack() {
    const pages = getCurrentPages();
    if (pages.length > 1) {
      wx.navigateBack();
    } else {
      wx.redirectTo({ url: '/pages/mgr/home/home' });
    }
  },

  goBackHome() {
    wx.redirectTo({ url: '/pages/mgr/home/home' });
  }
});
