// pages/ops/alert/alert.js
const app = getApp();
const { get, put } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    levelFilter: 'all',
    sortDesc: true,
    rawAlertList: [],
    alertList: [],
    userInfo: null
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadUserInfo();
  },

  onShow() {
    if (this.data.userInfo && this.data.userInfo.userId) {
      this.loadAlerts();
    }
  },

  onPullDownRefresh() {
    this.loadAlerts().then(() => {
      wx.stopPullDownRefresh();
    });
  },

  async loadUserInfo() {
    try {
      const userInfo = wx.getStorageSync('userInfo');
      this.setData({ userInfo });
      if (userInfo && userInfo.userId) {
        await this.loadAlerts();
      }
    } catch (error) {
      console.error('加载用户信息失败:', error);
    }
  },

  selectLevel(e) {
    const level = e.currentTarget.dataset.level;
    this.setData({ levelFilter: level });
    this.applyFilterAndSort();
  },

  toggleSort() {
    this.setData({ sortDesc: !this.data.sortDesc });
    this.applyFilterAndSort();
  },

  async loadAlerts() {
    const { userInfo } = this.data;
    if (!userInfo || !userInfo.userId) {
      console.error('用户信息不存在');
      wx.showToast({ title: '请重新登录', icon: 'none' });
      return;
    }

    try {
      const res = await get(`/alert/getall/${userInfo.userId}`, {}, 'device');

      if (res.code === 200 && res.data && res.data.alertRecords) {
        const rawAlertList = this.formatAlertList(res.data.alertRecords);
        this.setData({ rawAlertList });
      } else {
        this.setData({ rawAlertList: [] });
      }
    } catch (error) {
      console.error('加载告警失败:', error);
      wx.showToast({ title: '加载告警失败', icon: 'none' });
      this.setData({ rawAlertList: [] });
    }
    this.applyFilterAndSort();
  },

  formatAlertList(alertRecords) {
    if (!alertRecords || !Array.isArray(alertRecords)) {
      return [];
    }

    const typeMap = {
      UNDER_VOLTAGE: '欠压告警',
      OVER_VOLTAGE: '过压告警',
      UNDER_CURRENT: '欠流告警',
      OVER_CURRENT: '过流告警',
      OVER_TEMP: '温度告警',
      WARM_TEMP: '过热告警'
    };

    const levelMap = {
      CRITICAL: { text: '严重', class: 'critical' },
      WARNING: { text: '警告', class: 'warning' },
      INFO: { text: '一般', class: 'info' }
    };

    const statusMap = {
      0: { text: '待处理', class: 'pending' },
      1: { text: '已确认', class: 'confirmed' },
      2: { text: '已解决', class: 'resolved' }
    };

    return alertRecords.map(record => ({
      id: record.id,
      deviceName: record.deviceCode || '未知设备',
      type: typeMap[record.alertType] || record.alertType,
      level: levelMap[record.severity]?.class || 'warning',
      levelText: levelMap[record.severity]?.text || record.severity || '警告',
      time: this.formatTime(record.alertTime),
      status: statusMap[record.readedStatus || 0]?.class || 'pending',
      statusText: statusMap[record.readedStatus || 0]?.text || '待处理',
      severity: record.severity,
      readedStatus: record.readedStatus || 0,
      alertValue: record.alertValue,
      thresholdValue: record.thresholdValue,
      alertType: record.alertType,
      remark: record.remark || ''
    }));
  },

  formatTime(dateStr) {
    if (!dateStr) return '未知时间';
    const date = new Date(dateStr);
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    const seconds = date.getSeconds().toString().padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  },

  applyFilterAndSort() {
    const { rawAlertList, levelFilter, sortDesc } = this.data;
    let list = [...rawAlertList];

    if (levelFilter !== 'all') {
      list = list.filter(item => item.level === levelFilter);
    }

    list.sort((a, b) => {
      const timeA = new Date(a.time).getTime();
      const timeB = new Date(b.time).getTime();
      return sortDesc ? timeB - timeA : timeA - timeB;
    });

    this.setData({ alertList: list });
  },

  async handleConfirm(e) {
    const id = e.currentTarget.dataset.id;
    try {
      const res = await put(`/alert/set_readed_status/${id}`, {}, 'device');
      if (res.code === 200) {
        const { rawAlertList } = this.data;
        const updated = rawAlertList.map(item => {
          if (item.id === id) {
            return { ...item, status: 'confirmed', statusText: '已确认', readedStatus: 1 };
          }
          return item;
        });
        this.setData({ rawAlertList: updated });
        this.applyFilterAndSort();
        wx.showToast({ title: '已确认告警', icon: 'success' });
      } else {
        wx.showToast({ title: res.message || '操作失败', icon: 'none' });
      }
    } catch (error) {
      console.error('确认告警失败:', error);
      wx.showToast({ title: '操作失败', icon: 'none' });
    }
  },

  async handleResolve(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '解决告警',
      content: '确定要标记该告警为已解决吗？',
      confirmColor: '#52c41a',
      success: async (res) => {
        if (res.confirm) {
          try {
            const res = await put(`/alert/set_resolved_status/${id}`, {}, 'device');
            if (res.code === 200) {
              const { rawAlertList } = this.data;
              const updated = rawAlertList.map(item => {
                if (item.id === id) {
                  return { ...item, status: 'resolved', statusText: '已解决', readedStatus: 2 };
                }
                return item;
              });
              this.setData({ rawAlertList: updated });
              this.applyFilterAndSort();
              wx.showToast({ title: '已解决告警', icon: 'success' });
            } else {
              wx.showToast({ title: res.message || '操作失败', icon: 'none' });
            }
          } catch (error) {
            console.error('解决告警失败:', error);
            wx.showToast({ title: '操作失败', icon: 'none' });
          }
        }
      }
    });
  },

  goHome() {
    wx.navigateBack({
      fail: () => {
        wx.redirectTo({ url: '/pages/ops/home/home' });
      }
    });
  },

  goToAlertDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/ops/alert/detail/detail?id=${id}`
    });
  }
});
