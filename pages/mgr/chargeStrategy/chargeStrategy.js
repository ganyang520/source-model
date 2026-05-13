// pages/mgr/chargeStrategy/chargeStrategy.js
const app = getApp();
const { get, post, put, del } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

const MODE_MAP = {
  economic: '经济模式',
  backup: '备电模式'
};

const MODE_TAG_MAP = {
  economic: '经济',
  backup: '备电'
};

Page({
  data: {
    strategyList: [],
    showModal: false,
    editingId: null,
    modeOptions: ['经济模式', '备电模式'],
    modeTypeMap: ['economic', 'backup'],
    form: {
      modeIndex: 0,
      chargeStart: '23:00',
      chargeEnd: '07:00',
      dischargeStart: '10:00',
      dischargeEnd: '12:00',
      minSoc: 20
    }
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadData();
  },

  onShow() {
    this.loadData();
  },

  async loadData() {
    try {
      const res = await get('/chargeStrategy/listAll', {}, 'device');
      if (res.code === 200 && res.data && res.data.strategyList) {
        const strategyList = res.data.strategyList.map(item => ({
          id: item.id,
          mode: item.mode,
          modeText: MODE_MAP[item.mode] || item.mode,
          chargeStart: item.chargeStart,
          chargeEnd: item.chargeEnd,
          dischargeStart: item.dischargeStart,
          dischargeEnd: item.dischargeEnd,
          minSoc: item.minSoc
        }));
        this.setData({ strategyList });
      }
    } catch (error) {
      console.error('加载充放电策略失败:', error);
      wx.showToast({ title: '加载失败', icon: 'none' });
    }
  },

  addStrategy() {
    this.setData({
      showModal: true,
      editingId: null,
      form: {
        modeIndex: 0,
        chargeStart: '23:00',
        chargeEnd: '07:00',
        dischargeStart: '10:00',
        dischargeEnd: '12:00',
        minSoc: 20
      }
    });
  },

  editStrategy(e) {
    const id = e.currentTarget.dataset.id;
    const item = this.data.strategyList.find(s => s.id === id);
    if (!item) return;

    const modeIndex = this.data.modeTypeMap.indexOf(item.mode);
    this.setData({
      showModal: true,
      editingId: id,
      form: {
        modeIndex: modeIndex >= 0 ? modeIndex : 0,
        chargeStart: item.chargeStart,
        chargeEnd: item.chargeEnd,
        dischargeStart: item.dischargeStart,
        dischargeEnd: item.dischargeEnd,
        minSoc: item.minSoc
      }
    });
  },

  deleteStrategy(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '确认删除',
      content: '确定要删除该充放电策略吗？',
      confirmColor: '#f5222d',
      success: async (res) => {
        if (res.confirm) {
          try {
            const apiRes = await del(`/chargeStrategy/delete/${id}`, {}, 'device');
            if (apiRes.code === 200) {
              wx.showToast({ title: '已删除', icon: 'success' });
              this.loadData();
            } else {
              wx.showToast({ title: apiRes.message || '删除失败', icon: 'none' });
            }
          } catch (error) {
            console.error('删除失败:', error);
            wx.showToast({ title: '网络错误', icon: 'none' });
          }
        }
      }
    });
  },

  preventClose() {},

  closeModal() {
    this.setData({ showModal: false, editingId: null });
  },

  onModeChange(e) {
    this.setData({ 'form.modeIndex': parseInt(e.detail.value) });
  },
  onChargeStartChange(e) {
    this.setData({ 'form.chargeStart': e.detail.value });
  },
  onChargeEndChange(e) {
    this.setData({ 'form.chargeEnd': e.detail.value });
  },
  onDischargeStartChange(e) {
    this.setData({ 'form.dischargeStart': e.detail.value });
  },
  onDischargeEndChange(e) {
    this.setData({ 'form.dischargeEnd': e.detail.value });
  },
  onMinSocInput(e) {
    this.setData({ 'form.minSoc': e.detail.value });
  },

  async saveStrategy() {
    const { form, editingId, modeTypeMap } = this.data;

    if (!form.minSoc || parseInt(form.minSoc) < 0 || parseInt(form.minSoc) > 100) {
      wx.showToast({ title: 'SOC阈值需在0-100之间', icon: 'none' });
      return;
    }

    const modeIndex = parseInt(form.modeIndex);
    const payload = {
      id: editingId || null,
      mode: modeTypeMap[modeIndex],
      chargeStart: form.chargeStart,
      chargeEnd: form.chargeEnd,
      dischargeStart: form.dischargeStart,
      dischargeEnd: form.dischargeEnd,
      minSoc: parseInt(form.minSoc)
    };

    try {
      let apiRes;
      if (editingId) {
        apiRes = await put('/chargeStrategy/update', { data: payload }, 'device');
      } else {
        apiRes = await post('/chargeStrategy/add', { data: payload }, 'device');
      }

      if (apiRes.code === 200) {
        wx.showToast({ title: editingId ? '已更新' : '已添加', icon: 'success' });
        this.closeModal();
        this.loadData();
      } else {
        wx.showToast({ title: apiRes.message || '保存失败', icon: 'none' });
      }
    } catch (error) {
      console.error('保存失败:', error);
      wx.showToast({ title: '网络错误', icon: 'none' });
    }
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
