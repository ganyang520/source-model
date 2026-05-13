// pages/ops/device/device.js
const app = getApp();
const { get, post } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    currentFilter: 'all',
    deviceList: [],
    filteredList: [],
    userInfo: null,
    loading: true,
    realtimeTimer: null,
    searchType: 'all',
    searchValue: '',
    hasSearched: false,
    showAlertModal: false,
    alertTypeOptions: ['欠压告警', '过压告警', '欠流告警', '过流告警', '过热告警', '温度告警'],
    alertSeverityOptions: ['严重', '警告', '一般'],
    alertForm: {
      deviceCode: '',
      deviceName: '',
      alertTypeIndex: 0,
      severityIndex: 0,
      alertValue: '',
      thresholdValue: '',
      remark: ''
    }
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadUserInfo();
  },

  onShow() {
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      this.loadUserInfo();
      return;
    }
    this.loadDevices();
    this.startRealtimePolling();
  },

  onHide() {
    this.stopRealtimePolling();
  },

  onUnload() {
    this.stopRealtimePolling();
  },

  onPullDownRefresh() {
    this.loadDevices().then(() => {
      wx.stopPullDownRefresh();
    });
  },

  onShareAppMessage() {
    return {
      title: '设备列表',
      path: '/pages/ops/device/device'
    };
  },

  async loadUserInfo() {
    try {
      const userInfo = wx.getStorageSync('userInfo');
      if (userInfo && userInfo.userId) {
        this.setData({ userInfo });
        await this.loadDevices();
        this.startRealtimePolling();
      } else {
        this.setData({ loading: false });
        wx.showToast({ title: '请先登录', icon: 'none' });
      }
    } catch (error) {
      console.error('加载用户信息失败:', error);
      this.setData({ loading: false });
      wx.showToast({ title: '加载失败，请重试', icon: 'none' });
    }
  },

  selectFilter(e) {
    const filter = e.currentTarget.dataset.filter;
    this.setData({ currentFilter: filter });
    this.filterDevices();
  },

  selectSearchType(e) {
    const type = e.currentTarget.dataset.type;
    this.setData({ searchType: type });
  },

  onSearchInput(e) {
    this.setData({ searchValue: e.detail.value });
  },

  async doSearch() {
    const { searchType, searchValue } = this.data;
    const trimmed = searchValue.trim();

    if (!trimmed) {
      wx.showToast({ title: '请输入搜索关键词', icon: 'none' });
      return;
    }

    const username = wx.getStorageSync('username') || '';
    if (!username) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }

    this.setData({ loading: true });

    try {
      const res = await get('/device/searchinfo', {
        data: {
          data: trimmed,
          type: searchType,
          userName: username
        }
      }, 'device');

      if (res.code === 200 && res.data && res.data.deviceList) {
        const deviceList = res.data.deviceList.map(device => ({
          id: device.id,
          deviceName: device.deviceName,
          deviceCode: device.deviceCode,
          status: 'offline',
          health: device.healthScore != null ? device.healthScore : 0,
          region: device.region,
          deviceModel: device.deviceModel,
          soc: 0
        }));

        this.setData({
          deviceList,
          loading: false,
          hasSearched: true
        });
        this.filterDevices();
        this.refreshRealtimeData();
      } else {
        this.setData({
          deviceList: [],
          loading: false,
          hasSearched: true
        });
        this.filterDevices();
        wx.showToast({ title: '未找到匹配设备', icon: 'none' });
      }
    } catch (error) {
      console.error('搜索设备失败:', error);
      this.setData({ loading: false });
      wx.showToast({ title: '搜索失败', icon: 'none' });
    }
  },

  async loadDevices() {
    const { userInfo } = this.data;
    if (!userInfo || !userInfo.userId) {
      console.error('用户信息不存在');
      wx.showToast({ title: '请重新登录', icon: 'none' });
      return;
    }

    this.setData({ loading: true });

    try {
      const baseRes = await get(`/device/getbaseinfo/${userInfo.userId}`, {}, 'device');
      if (baseRes.code === 200 && baseRes.data && baseRes.data.deviceList) {
        const deviceList = baseRes.data.deviceList;

        const basicList = deviceList.map(device => ({
          id: device.id,
          deviceName: device.deviceName,
          deviceCode: device.deviceCode,
          status: 'offline',
          health: device.healthScore != null ? device.healthScore : 0,
          region: device.region,
          deviceModel: device.deviceModel,
          soc: 0
        }));

        this.setData({
          deviceList: basicList,
          loading: false,
          hasSearched: false
        });
        this.filterDevices();

        this.refreshRealtimeData();
      } else {
        wx.showToast({ title: '获取设备列表失败', icon: 'none' });
        this.setData({ loading: false });
      }
    } catch (error) {
      console.error('加载设备失败:', error);
      this.setData({ loading: false });
      wx.showToast({ title: '网络错误', icon: 'none' });
    }
  },

  startRealtimePolling() {
    this.stopRealtimePolling();
    const timer = setInterval(() => {
      this.refreshRealtimeData();
    }, 10000);
    this.setData({ realtimeTimer: timer });
  },

  stopRealtimePolling() {
    const { realtimeTimer } = this.data;
    if (realtimeTimer) {
      clearInterval(realtimeTimer);
      this.setData({ realtimeTimer: null });
    }
  },

  async refreshRealtimeData() {
    const { deviceList } = this.data;
    if (!deviceList || deviceList.length === 0) return;

    const promises = deviceList.map(async (device) => {
      try {
        const realtimeRes = await get(`/device/devicerealtime/${device.deviceCode}`, { silent: true }, 'device');
        let status = device.status || 'offline';
        let health = device.health;

        if (realtimeRes.code === 200 && realtimeRes.data && realtimeRes.data.deviceRealTime) {
          const realtime = realtimeRes.data.deviceRealTime;
          status = this.mapStatus(realtime.status);
          if (realtime.health != null) {
            health = realtime.health;
          }
          if (realtime.soc != null) {
            device.soc = Math.round(realtime.soc * 100) || 0;
          }
        }

        return {
          ...device,
          status: status,
          health: health
        };
      } catch (error) {
        console.error(`获取设备 ${device.deviceCode} 实时数据失败:`, error);
        return device;
      }
    });

    const enhancedList = await Promise.all(promises);
    this.setData({ deviceList: enhancedList });
    this.filterDevices();
  },

  mapStatus(status) {
    const statusMap = {
      1: 'online',
      2: 'offline',
      3: 'alert'
    };
    return statusMap[status] || 'offline';
  },

  filterDevices() {
    const { currentFilter, deviceList } = this.data;
    let filtered;
    if (currentFilter === 'all') {
      filtered = deviceList;
    } else {
      filtered = deviceList.filter(device => device.status === currentFilter);
    }
    this.setData({ filteredList: filtered });
  },

  getStatusText(status) {
    const map = {
      online: '在线',
      offline: '离线',
      alert: '告警'
    };
    return map[status] || '未知';
  },

  getHealthColor(health) {
    if (health >= 80) return 'linear-gradient(90deg, #52c41a 0%, #95de64 100%)';
    if (health >= 60) return 'linear-gradient(90deg, #faad14 0%, #ffc53d 100%)';
    return 'linear-gradient(90deg, #f5222d 0%, #ff7875 100%)';
  },

  getHealthClass(health) {
    if (health >= 80) return 'good';
    if (health >= 60) return 'warning';
    return 'poor';
  },

  getSocColor(soc) {
    if (soc >= 50) return 'linear-gradient(90deg, #1890ff 0%, #69c0ff 100%)';
    if (soc >= 20) return 'linear-gradient(90deg, #faad14 0%, #ffc53d 100%)';
    return 'linear-gradient(90deg, #f5222d 0%, #ff7875 100%)';
  },

  getSocClass(soc) {
    if (soc >= 50) return 'good';
    if (soc >= 20) return 'warning';
    return 'poor';
  },

  goToDeviceDetail(e) {
    const id = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/ops/deviceDetail/deviceDetail?id=${id}`
    });
  },

  showCreateAlert(e) {
    const { deviceCode, deviceName } = e.currentTarget.dataset;
    this.setData({
      showAlertModal: true,
      alertForm: {
        deviceCode,
        deviceName,
        alertTypeIndex: 0,
        severityIndex: 0,
        alertValue: '',
        thresholdValue: '',
        remark: ''
      }
    });
  },

  hideCreateAlert() {
    this.setData({ showAlertModal: false });
  },

  noop() {},

  onAlertTypeChange(e) {
    this.setData({ 'alertForm.alertTypeIndex': parseInt(e.detail.value) });
  },

  onAlertSeverityChange(e) {
    this.setData({ 'alertForm.severityIndex': parseInt(e.detail.value) });
  },

  onAlertValueInput(e) {
    this.setData({ 'alertForm.alertValue': e.detail.value });
  },

  onThresholdValueInput(e) {
    this.setData({ 'alertForm.thresholdValue': e.detail.value });
  },

  onRemarkInput(e) {
    this.setData({ 'alertForm.remark': e.detail.value });
  },

  async submitAlert() {
    const { alertForm, alertTypeOptions, alertSeverityOptions } = this.data;

    if (!alertForm.alertValue) {
      wx.showToast({ title: '请输入触发值', icon: 'none' });
      return;
    }
    if (!alertForm.thresholdValue) {
      wx.showToast({ title: '请输入阈值', icon: 'none' });
      return;
    }

    const alertTypeMap = ['UNDER_VOLTAGE', 'OVER_VOLTAGE', 'UNDER_CURRENT', 'OVER_CURRENT', 'WARM_TEMP', 'OVER_TEMP'];
    const severityMap = ['CRITICAL', 'WARNING', 'INFO'];

    const body = {
      deviceCode: alertForm.deviceCode,
      alertType: alertTypeMap[alertForm.alertTypeIndex],
      severity: severityMap[alertForm.severityIndex],
      alertValue: parseFloat(alertForm.alertValue),
      thresholdValue: parseFloat(alertForm.thresholdValue),
      remark: alertForm.remark || ''
    };

    try {
      const res = await post('/alert/create', { data: body }, 'device');
      if (res.code === 200) {
        wx.showToast({ title: '告警已创建', icon: 'success' });
        this.hideCreateAlert();
      } else {
        wx.showToast({ title: res.message || '创建失败', icon: 'none' });
      }
    } catch (error) {
      console.error('创建告警失败:', error);
      wx.showToast({ title: '创建失败', icon: 'none' });
    }
  },

  onBackHome() {
    wx.switchTab({
      url: '/pages/ops/home/home'
    });
  }
});
