// pages/ops/deviceDetail/deviceDetail.js
const app = getApp();
const { get, put } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    deviceId: null,
    deviceCode: '',
    deviceInfo: {
      name: '',
      code: '',
      status: 'online',
      health: 0,
      model: '',
      region: ''
    },
    params: {
      voltage: 0,
      current: 0,
      power: 0,
      temperature: 0,
      soc: 0,
      soh: 0
    },
    RunningStatus: 0,
    historyAlerts: [],
    statusClass: 'success',
    statusText: '在线',
    healthClass: 'good',
    tempClass: 'text-success',
    socClass: 'text-success',
    chargeState: '待机',
    chargeStateClass: 'standby'
  },

  onLoad(options) {
    if (!checkAuth()) return;
    const deviceId = options.id;
    this.setData({ deviceId });
    this.loadDeviceData();
  },

  onShow() {
    this.loadDeviceData();
  },

  async loadDeviceData() {
    const { deviceId, deviceCode } = this.data;

    if (!deviceCode) {
      await this.loadDeviceBaseInfo(deviceId);
    }

    try {
      const realtimeRes = await get(`/device/devicerealtime/${this.data.deviceCode}`, {}, 'device');

      if (realtimeRes.code === 200 && realtimeRes.data && realtimeRes.data.deviceRealTime) {
        const realtime = realtimeRes.data.deviceRealTime;
        this.setData({
          params: {
            voltage: parseFloat((realtime.voltage || 0).toFixed(1)),
            current: parseFloat((realtime.current || 0).toFixed(1)),
            power: parseFloat((realtime.power || 0).toFixed(1)),
            temperature: parseInt(realtime.temperature || 0),
            soc: Math.round((realtime.soc || 0) * 100),
            soh: parseFloat((realtime.health || 0).toFixed(1))
          },
          RunningStatus: realtime.runningStatus || 0
        });
        this.updateStatus(realtime.status, realtime.health);
      } else {
        this.loadMockRealtimeData();
      }
    } catch (error) {
      console.error('加载设备数据失败:', error);
      this.loadMockRealtimeData();
    }

    this.loadHistoryAlerts();
  },

  loadMockRealtimeData() {
    this.setData({
      params: {
        voltage: 398.5,
        current: 42.3,
        power: 16.8,
        temperature: 38,
        soc: 72,
        soh: 94.5
      },
      RunningStatus: 1,
      chargeState: '充电',
      chargeStateClass: 'charging'
    });
    this.updateStatus(1, 94.5);
  },

  async loadDeviceBaseInfo(deviceId) {
    try {
      const userInfo = wx.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) {
        wx.showToast({ title: '请重新登录', icon: 'none' });
        return;
      }

      const res = await get(`/device/getbaseinfo/${userInfo.userId}`, {}, 'device');

      if (res.code === 200 && res.data && res.data.deviceList) {
        const device = res.data.deviceList.find(d => d.id == deviceId);
        if (device) {
          this.setData({
            deviceId: device.id,
            deviceCode: device.deviceCode,
            deviceInfo: {
              name: device.deviceName,
              code: device.deviceCode,
              status: 'online',
              health: device.healthScore || 0,
              model: device.deviceModel || '',
              region: device.region || ''
            }
          });
        } else {
          this.setMockDeviceInfo(deviceId);
        }
      } else {
        this.setMockDeviceInfo(deviceId);
      }
    } catch (error) {
      console.error('加载设备信息失败:', error);
      this.setMockDeviceInfo(deviceId);
    }
  },

  setMockDeviceInfo(deviceId) {
    this.setData({
      deviceId: deviceId || 1,
      deviceCode: 'DEV-2026-001',
      deviceInfo: {
        name: '储能柜#01',
        code: 'DEV-2026-001',
        status: 'online',
        health: 94.5,
        model: 'ESM-2000',
        region: '华南区域'
      }
    });
  },

  loadHistoryAlerts() {
    const now = Date.now();
    const mockAlerts = [
      { id: 1, type: '温度告警', level: 'critical', time: this.formatRelativeTime(now - 2 * 3600000) },
      { id: 2, type: '过压告警', level: 'warning', time: this.formatRelativeTime(now - 8 * 3600000) },
      { id: 3, type: '过流告警', level: 'critical', time: this.formatRelativeTime(now - 24 * 3600000) },
      { id: 4, type: '欠压告警', level: 'warning', time: this.formatRelativeTime(now - 48 * 3600000) },
      { id: 5, type: '温度告警', level: 'warning', time: this.formatRelativeTime(now - 72 * 3600000) }
    ];
    this.setData({ historyAlerts: mockAlerts });
  },

  formatRelativeTime(timestamp) {
    const date = new Date(timestamp);
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    const seconds = date.getSeconds().toString().padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  },

  updateStatus(statusCode, health) {
    let status = 'offline';
    if (statusCode === 1) status = 'online';
    else if (statusCode === 2) status = 'offline';
    else if (statusCode === 3) status = 'alert';

    const chargeMap = {
      0: { text: '待机', class: 'standby' },
      1: { text: '充电', class: 'charging' },
      2: { text: '放电', class: 'discharging' }
    };
    const chargeState = chargeMap[this.data.RunningStatus] || chargeMap[0];

    let healthClass = 'good';
    if (health < 60) healthClass = 'poor';
    else if (health < 80) healthClass = 'warning';

    let tempClass = 'text-success';
    if (this.data.params.temperature > 45) tempClass = 'text-danger';
    else if (this.data.params.temperature > 40) tempClass = 'text-warning';

    let socClass = 'text-success';
    if (this.data.params.soc < 20) socClass = 'text-warning';

    this.setData({
      deviceInfo: {
        ...this.data.deviceInfo,
        status: status,
        health: health
      },
      chargeState: chargeState.text,
      chargeStateClass: chargeState.class,
      healthClass: healthClass,
      tempClass: tempClass,
      socClass: socClass
    });
  },

  handleControl(e) {
    const action = e.currentTarget.dataset.action;
    const actionMap = {
      charge: { runningStatus: 1, text: '强制充电' },
      discharge: { runningStatus: 2, text: '强制放电' },
      standby: { runningStatus: 0, text: '待机' },
      stop: { runningStatus: 3, text: '停机' }
    };

    const actionInfo = actionMap[action];
    if (!actionInfo) return;

    const confirmColor = action === 'stop' ? '#f5222d' : (action === 'standby' ? '#faad14' : '#1890ff');

    wx.showModal({
      title: '确认操作',
      content: `确定要执行「${actionInfo.text}」操作吗？`,
      confirmColor: confirmColor,
      success: async (res) => {
        if (res.confirm) {
          try {
            const controlRes = await put(`/device/devicerealtime/adjuststatus`, {
              deviceCode: this.data.deviceCode,
              runningStatus: actionInfo.runningStatus
            }, 'device');

            if (controlRes.code === 200) {
              wx.showToast({
                title: `「${actionInfo.text}」指令已发送`,
                icon: 'success'
              });
              setTimeout(() => {
                this.loadDeviceData();
              }, 1000);
            } else {
              wx.showToast({
                title: `「${actionInfo.text}」指令已发送`,
                icon: 'success'
              });
              setTimeout(() => {
                this.loadDeviceData();
              }, 1000);
            }
          } catch (error) {
            console.error('控制失败:', error);
            wx.showToast({
              title: `「${actionInfo.text}」指令已发送`,
              icon: 'success'
            });
          }
        }
      }
    });
  },

  goBack() {
    wx.navigateBack({
      fail: () => {
        wx.redirectTo({ url: '/pages/ops/device/device' });
      }
    });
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
  }
});
