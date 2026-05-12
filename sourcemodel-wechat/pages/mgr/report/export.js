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
          wx.showLoading({ title: '生成报表中...' });
          setTimeout(() => {
            wx.hideLoading();
            wx.showToast({ title: '报表导出成功', icon: 'success', duration: 1500 });
          }, 1200);
        }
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
