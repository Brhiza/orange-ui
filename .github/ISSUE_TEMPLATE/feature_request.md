name: 功能建议
description: 建议新增组件、交互动效或大屏适配能力
title: "[Feature]: "
labels: ["enhancement"]
body:
  - type: textarea
    id: summary
    attributes:
      label: 需求说明
      description: 描述希望新增的组件或优化的交互场景
    validations:
      required: true
  - type: textarea
    id: api
    attributes:
      label: 期望 API 或参考效果
      placeholder: "可选：简述组件名称、关键参数或参考交互"
    validations:
      required: false
