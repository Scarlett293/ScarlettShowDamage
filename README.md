# ScarlettShowDamage

## 简介

这个插件基于 AttributePlus 和 Holographic Displays

1. 可以让怪物头顶显示伤害
2. 可以自定义伤害和暴击显示的数字


```
# 重载配置文件
/ScarlettShowDamage reload
/ssd reload
```

## 配置文件


```
# 重载时的提示
reload-message: "ScarlettShowDamage 插件已重载"
# 是否开启头顶显示伤害
isHeadShow: true
# 是否开启ActionBar显示伤害
isActionBar: false
# X轴偏移量
offSetX: 1
# Y轴偏移量
offSetY: 1
# Z轴偏移量
offSetZ: 1
# 伤害显示时间: 秒
timer: 2
# 普通伤害显示
number-replace:
  0: "零"
  1: "一"
  2: "二"
  3: "三"
  4: "四"
  5: "五"
  6: "六"
  7: "七"
  8: "八"
  9: "九"
# 暴击伤害显示
crit-number-replace:
  0: "零"
  1: "一"
  2: "二"
  3: "三"
  4: "四"
  5: "五"
  6: "六"
  7: "七"
  8: "八"
  9: "九"
# 缩进
indentations:
  - damage: "亿"
    crit: "亿"
    num: 100000000
  - damage: "万"
    crit: "万"
    num: 10000
```