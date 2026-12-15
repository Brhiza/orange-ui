name: Bug 反馈
description: 反馈组件渲染异常、折叠屏适配或动效交互问题
title: "[Bug]: "
labels: ["bug"]
body:
  - type: textarea
    id: description
    attributes:
      label: 问题描述
      description: 简述遇到的问题及预期表现
    validations:
      required: true
  - type: input
    id: version
    attributes:
      label: Orange UI 版本
      placeholder: "例如：0.5.0-alpha01"
    validations:
      required: true
  - type: input
    id: device
    attributes:
      label: 设备与系统版本
      placeholder: "例如：vivo X Fold6 / Android 17（API 36）"
    validations:
      required: true
  - type: textarea
    id: repro
    attributes:
      label: 复现代码或步骤
      description: 附上最小可复现 Compose 代码段或 logcat 报错
    validations:
      required: false
