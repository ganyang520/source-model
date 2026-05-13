# wx-native-builder

`wx-native-builder` 是一个面向 AI 编码助手的微信小程序原生开发技能（Skill），用于在生成、重构、调试小程序代码时，强制执行原生规范与工程约束，避免出现 Web 思维下的错误实现。

## 项目目标

- 让 AI 输出更符合微信小程序原生最佳实践（WXML / WXSS / JS / TS / JSON）
- 统一视觉与布局规范（基于 `750rpx` 设计体系）
- 通过生命周期和配置约束，提升页面稳定性与可维护性
- 减少低级错误（如误用 HTML 标签）导致的返工

## 技能定位

- **技能名称**：`wx-native-builder`
- **适用场景**：开发、重构、调试微信小程序原生页面与组件
- **核心角色**：资深微信小程序原生开发专家
- **核心理念**：优先原生性能与规范，拒绝生搬硬套 Web 写法

## 核心规则（摘要）

### 1) 视觉适配：750rpx

- 布局尺寸、间距、字体统一使用 `rpx`
- 默认不使用 `px`、`rem`、`%`（全屏容器除外）
- 以 iPhone 6（750 宽）设计稿为基准：`1px = 1rpx`

### 2) 生命周期必须显式声明

- `Page` 至少包含：`onLoad`、`onShow`、`onShareAppMessage`
- `Component` 至少包含：`lifetimes.attached`、`lifetimes.detached`

### 3) JSON 配置完整性

新页面配置不能留空，需显式声明常用字段，例如：

- `navigationBarTitleText`
- `navigationBarBackgroundColor`
- `navigationBarTextStyle`
- `enablePullDownRefresh`
- `usingComponents`

### 4) 严禁 HTML 标签

必须使用小程序原生组件映射：

- `div/section` -> `view`
- `span/i/em` -> `text`
- `img` -> `image`
- `a` -> `navigator`
- `input type="button"` -> `button`

## 目录结构

当前项目核心技能文件：

```text
.agent/skills/wx-native-builder/SKILL.md
```

如需扩展能力，可在同技能目录追加参考文档、脚本和模板资源。

## 使用方式

当你在 AI 编码对话中提出以下需求时，可触发该技能：

- “帮我写一个微信小程序页面”
- “把这个页面改成原生小程序写法”
- “帮我检查这段 WXML/WXSS 是否规范”
- “重构页面并补齐生命周期和 JSON 配置”

建议在需求中明确：

- 页面/组件目标
- 数据结构与交互
- 视觉规范（是否严格 750rpx）
- 是否需要分享能力（`onShareAppMessage`）

## 质量检查清单

在提交代码前，建议按以下清单自检：

- [ ] 未出现 `div` / `span` 等 HTML 标签
- [ ] 样式单位统一为 `rpx`
- [ ] 页面包含 `onShareAppMessage`
- [ ] 页面 JSON 含 `navigationBarTitleText`
- [ ] 代码风格为小程序 Native 写法，而非 React/Vue 风格

## 后续建议

- 增加“页面脚手架模板”与“组件脚手架模板”
- 增加自动校验脚本（如标签与单位静态检查）
- 增加常见业务场景样例（列表页、详情页、表单页）

---

如果你希望，我可以继续帮你补一版 `CHANGELOG.md` 和“快速开始示例页面”，让这个 skill 项目可以直接发布和复用。
