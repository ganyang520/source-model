Component({
  properties: {
    showHome: { type: Boolean, value: true },
    showBack: { type: Boolean, value: false },
    homeUrl: { type: String, value: '/pages/mgr/home/home' }
  },

  methods: {
    onHome() {
      wx.redirectTo({ url: this.data.homeUrl });
    },

    onBack() {
      const pages = getCurrentPages();
      if (pages.length > 1) {
        wx.navigateBack();
      } else {
        wx.redirectTo({ url: this.data.homeUrl });
      }
    }
  }
});
