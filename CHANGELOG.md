# 更新日志

## [1.0.0] - 2026-05-15

### 新增
- WB（Wrap as Written Book）核心功能：处理样板输出自动转为成书
- 样板编码终端内 WB 切换按钮（渲染 + 点击处理）
- EMI 配方界面 WB 按钮（仅在编码终端中打开时显示）
- JEI 配方界面 WB 按钮（仅在编码终端中打开时显示）
- 通用样板编码钩子（EncodingHelperMixin），与配方查看器无关
- JEI 混入的 parentScreen 自捕获回退机制

### 技术细节
- 基于 Mixin 注入 AE2 编码终端的渲染与点击事件
- EMI/JEI 配方界面按钮均通过 parentScreen 判断来源
- 使用独立的 optional 混入配置，无硬依赖
