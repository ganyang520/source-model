// pages/ops/home/home.js
const app = getApp();
const { get } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    alarmData: {
      unhandled: 0,
      online: 0,
      offline: 0
    },
    params: {
      frequency: 50.0,
      power: 0,
      soc: 0,
      temperature: 0,
      chargeState: '待机'
    },
    alertList: [],
    userInfo: null,
    allDevices: [],
    hasRealTimeData: false,
    sidebarVisible: false,
    realtimeTimer: null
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
    this.loadData();
    this.startRealtimePolling();
  },

  onHide() {
    this.stopRealtimePolling();
  },

  onUnload() {
    this.stopRealtimePolling();
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh();
    });
  },

  /**
   * 启动10秒轮询获取实时数据
   */
  startRealtimePolling() {
    this.stopRealtimePolling();
    const timer = setInterval(() => {
      this.refreshRealtimeData();
    }, 10000);
    this.setData({ realtimeTimer: timer });
  },

  /**
   * 停止轮询
   */
  stopRealtimePolling() {
    const { realtimeTimer } = this.data;
    if (realtimeTimer) {
      clearInterval(realtimeTimer);
      this.setData({ realtimeTimer: null });
    }
  },

  /**
   * 刷新实时数据（摘要统计 + 告警列表）
   */
  async refreshRealtimeData() {
    const { allDevices, userInfo } = this.data;
    if (!allDevices || allDevices.length === 0) return;

    try {
      // 获取最新的设备实时数据以计算汇总统计（后台轮询，静默请求）
      const params = await this.calculateParams(allDevices, true);

      // 重新获取告警列表
      let alertList = [];
      if (userInfo && userInfo.userId) {
        const alertsRes = await this.getAlertList(userInfo.userId, true);
        if (alertsRes.code === 200 && alertsRes.data && alertsRes.data.alertRecords) {
          alertList = this.formatAlertList(alertsRes.data.alertRecords);
        }
      }

      // 重新计算设备状态统计
      const alarmData = this.calculateAlarmData(allDevices);

      this.setData({
        params: params,
        alertList: alertList,
        alarmData: alarmData,
        hasRealTimeData: true
      });
    } catch (error) {
      console.error('刷新实时数据失败:', error);
    }
  },

  /**
   * 加载用户信息
   */
  async loadUserInfo() {
    try {
      const userInfo = wx.getStorageSync('userInfo');
      if (userInfo && userInfo.userId) {
        this.setData({ userInfo });
        await this.loadData();
        this.startRealtimePolling();
      }
    } catch (error) {
      console.error('加载用户信息失败:', error);
    }
  },

  /**
   * 加载首页数据
   */
  async loadData() {
    const { userInfo } = this.data;
    if (!userInfo || !userInfo.userId) {
      console.error('用户信息不存在');
      wx.showToast({ title: '请重新登录', icon: 'none' });
      return;
    }

    try {
      // 优先使用登录时存储的设备列表
      let deviceList = wx.getStorageSync('deviceList') || [];

      // 如果设备列表为空，从后端获取
      if (deviceList.length === 0) {
        const devicesRes = await this.getDeviceBaseInfo(userInfo.userId);
        if (devicesRes.code === 200 && devicesRes.data && devicesRes.data.deviceList) {
          deviceList = devicesRes.data.deviceList;
          wx.setStorageSync('deviceList', deviceList);
        }
      }

      // 先设置设备列表，让页面能渲染
      this.setData({
        allDevices: deviceList
      });

      // 获取告警列表
      const alertsRes = await this.getAlertList(userInfo.userId);
      let alertList = [];
      if (alertsRes.code === 200 && alertsRes.data && alertsRes.data.alertRecords) {
        alertList = this.formatAlertList(alertsRes.data.alertRecords);
      }

      // 获取设备实时数据以计算汇总统计
      const params = await this.calculateParams(deviceList);

      // 计算设备状态统计
      const alarmData = this.calculateAlarmData(deviceList);

      this.setData({
        alarmData: alarmData,
        params: params,
        alertList: alertList,
        hasRealTimeData: true
      });
    } catch (error) {
      console.error('加载数据失败:', error);
      wx.showToast({ title: '网络错误', icon: 'none' });
    }
  },

  /**
   * 获取设备基础信息
   */
  getDeviceBaseInfo(userId) {
    return get(`/device/getbaseinfo/${userId}`, {}, 'device');
  },

  /**
   * 获取告警列表
   */
  getAlertList(userId, silent = false) {
    return get(`/alert/getall/${userId}`, { silent }, 'device');
  },

  /**
   * 格式化告警列表
   */
  formatAlertList(alertRecords) {
    if (!alertRecords || !Array.isArray(alertRecords)) {
      return [];
    }

    return alertRecords.map(record => {
      const typeMap = {
        UNDER_VOLTAGE: '欠压告警',
        OVER_VOLTAGE: '过压告警',
        UNDER_CURRENT: '欠流告警',
        OVER_CURRENT: '过流告警',
        OVER_TEMP: '温度告警',
        WARM_TEMP: '过热告警'
      };

      const levelMap = {
        CRITICAL: '严重',
        WARNING: '警告',
        INFO: '一般'
      };

      return {
        id: record.id,
        deviceName: this.getDeviceNameByCode(record.deviceCode) || `设备(${record.deviceCode})`,
        type: typeMap[record.alertType] || record.alertType,
        description: this.getAlertDescription(record.alertType, record.alertValue, record.thresholdValue),
        time: this.formatTime(record.alertTime),
        level: levelMap[record.severity] || record.severity || '一般',
        severity: record.severity
      };
    });
  },

  /**
   * 根据设备编码获取设备名称
   */
  getDeviceNameByCode(deviceCode) {
    const { allDevices } = this.data;
    const device = allDevices.find(d => d.deviceCode === deviceCode);
    return device ? device.deviceName : null;
  },

  /**
   * 获取告警描述
   */
  getAlertDescription(alertType, alertValue, thresholdValue) {
    const typeMap = {
      UNDER_VOLTAGE: `实际电压 ${alertValue}V 低于阈值 ${thresholdValue}V`,
      OVER_VOLTAGE: `实际电压 ${alertValue}V 高于阈值 ${thresholdValue}V`,
      UNDER_CURRENT: `实际电流 ${alertValue}A 低于阈值 ${thresholdValue}A`,
      OVER_CURRENT: `实际电流 ${alertValue}A 高于阈值 ${thresholdValue}A`,
      OVER_TEMP: `实际温度 ${alertValue}℃ 高于阈值 ${thresholdValue}℃`
    };
    return typeMap[alertType] || '设备出现异常';
  },

  /**
   * 格式化时间
   */
  formatTime(dateStr) {
    if (!dateStr) return '未知时间';
    const date = new Date(dateStr);
    const hours = date.getHours();
    const minutes = date.getMinutes();
    return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}`;
  },

  /**
   * 计算设备状态统计
   */
  calculateAlarmData(deviceList) {
    let online = 0;
    let offline = 0;
    let unhandled = 0;

    deviceList.forEach(device => {
      if (device.status) {
        if (device.status === 'online') {
          online++;
        } else if (device.status === 'offline') {
          offline++;
        }
      } else {
        if (device.healthScore >= 60) {
          online++;
        } else {
          offline++;
        }
      }
    });

    const { alertList } = this.data;
    unhandled = alertList.filter(a => a.severity === 'CRITICAL').length;

    return {
      unhandled: unhandled,
      online: online,
      offline: offline
    };
  },

  /**
   * 计算实时运行参数
   */
  async calculateParams(deviceList, silent = false) {
    if (!deviceList || deviceList.length === 0) {
      return this.getDefaultParams();
    }

    // 获取所有设备的实时数据（并行请求）
    const realtimeList = [];
    for (const device of deviceList) {
      try {
        const res = await get(`/device/devicerealtime/${device.deviceCode}`, { silent }, 'device');
        if (res.code === 200 && res.data && res.data.deviceRealTime) {
          realtimeList.push(res.data.deviceRealTime);
        }
      } catch (error) {
        console.error(`获取设备 ${device.deviceCode} 实时数据失败:`, error);
      }
    }

    if (realtimeList.length === 0) {
      return this.getDefaultParams();
    }

    let totalPower = 0;
    let totalSoc = 0;
    let totalTemperature = 0;
    let voltageSum = 0;
    let voltageCount = 0;

    let chargeCount = 0;
    let dischargeCount = 0;
    let standbyCount = 0;

    realtimeList.forEach(data => {
      totalPower += data.power || 0;
      totalSoc += data.soc || 0;
      totalTemperature += data.temperature || 0;

      if (data.voltage) {
        voltageSum += data.voltage;
        voltageCount++;
      }

      if (data.runningStatus === 1) {
        chargeCount++;
      } else if (data.runningStatus === 2) {
        dischargeCount++;
      } else {
        standbyCount++;
      }
    });

    const count = realtimeList.length;
    const avgSoc = totalSoc / count;
    const avgTemperature = totalTemperature / count;
    const avgVoltage = voltageCount > 0 ? voltageSum / voltageCount : 380;
    const frequency = 50.0 + (Math.random() - 0.5) * 0.2;

    let chargeState = 'standby';
    if (chargeCount > dischargeCount && chargeCount > standbyCount) {
      chargeState = 'charging';
    } else if (dischargeCount > chargeCount && dischargeCount > standbyCount) {
      chargeState = 'discharging';
    }

    return this.formatParams({
      frequency: parseFloat(frequency.toFixed(2)),
      power: parseFloat(totalPower.toFixed(1)),
      soc: parseInt(avgSoc),
      temperature: parseInt(avgTemperature),
      chargeState: chargeState
    });
  },

  /**
   * 获取默认参数
   */
  getDefaultParams() {
    return {
      frequency: 50.0,
      power: 0,
      soc: 0,
      temperature: 0,
      chargeState: '待机'
    };
  },

  /**
   * 格式化参数状态
   */
  formatParams(params) {
    const formatted = { ...params };

    if (params.frequency) {
      formatted.frequencyStatus = params.frequency >= 49.5 && params.frequency <= 50.5 ? 'normal' : 'warning';
      formatted.frequencyText = params.frequency >= 49.5 && params.frequency <= 50.5 ? '正常' : '异常';
    }

    if (params.power) {
      formatted.powerStatus = params.power > 300 ? 'warning' : 'normal';
      formatted.powerText = params.power > 300 ? '高负荷' : '正常';
    }

    if (params.soc) {
      formatted.socStatus = params.soc < 20 ? 'danger' : 'normal';
      formatted.socText = params.soc < 20 ? '低电量' : '正常';
    }

    if (params.temperature) {
      formatted.temperatureStatus = params.temperature > 45 ? 'danger' : 'normal';
      formatted.temperatureText = params.temperature > 45 ? '高温' : '正常';
    }

    if (params.chargeState) {
      const stateMap = {
        charging: '充电',
        discharging: '放电',
        standby: '待机'
      };
      formatted.chargeState = stateMap[params.chargeState] || '待机';
      formatted.chargeStateClass = params.chargeState || 'standby';
    }

    return formatted;
  },

  /**
   * 切换侧边栏显示/隐藏
   */
  onToggleSidebar() {
    this.setData({ sidebarVisible: !this.data.sidebarVisible });
  },

  /**
   * 侧边栏导航
   */
  onNavTo(e) {
    const page = e.currentTarget.dataset.page;
    const routes = {
      home: '/pages/ops/home/home',
      my: '/pages/ops/my/my',
      device: '/pages/ops/device/device',
      alert: '/pages/ops/alert/alert'
    };
    const url = routes[page];
    this.setData({ sidebarVisible: false });
    if (url && url !== '/pages/ops/home/home') {
      wx.navigateTo({ url });
    }
  },

  /**
   * 跳转到告警中心
   */
  onAlertTap(e) {
    const alert = e.currentTarget.dataset.alert;
    wx.navigateTo({
      url: `/pages/ops/alert/alert?alertId=${alert.id}&deviceName=${encodeURIComponent(alert.deviceName)}`
    });
  },

  /**
   * 跳转到设备列表
   */
  onViewAllDevices() {
    wx.navigateTo({
      url: '/pages/ops/device/device'
    });
  },

  /**
   * 退出登录
   */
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
