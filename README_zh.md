# No Eye Dip / 蹲下不低头

Fabric 1.21.11 客户端小模组：**蹲下时镜头不再下浮**，视线保持站立时的高度（1.62），碰撞箱仍然是原版的 0.6 × 1.5，不影响正常游戏判定。

## 怎么装

1. 客户端装好 Fabric Loader（0.20.x 或更新）和对应版本的 Fabric API 可以不用装，本模组不依赖 Fabric API。
2. 把 `no-eye-dip-1.0.0.jar` 丢进 `.minecraft/mods`。
3. 启动游戏，蹲下试试，视角不会沉。

> 纯客户端模组，服务端不需要安装；多人服也可以用。

## 原理

原版 `PlayerLikeEntity.POSE_DIMENSIONS` 里，蹲下姿势的尺寸是：

```
0.6 x 1.5，眼睛高度 1.27
```

`Camera.updateEyeHeight()` 每帧把相机高度平滑地拉向 `Entity.getStandingEyeHeight()`，而这个字段在 `Entity.reinitDimensions()` 里就是从当前姿势的 `EntityDimensions.eyeHeight()` 读出来的。所以蹲下 → 眼睛 1.27 → 镜头下沉。

本模组用一条 Mixin 注入 `PlayerLikeEntity.getBaseDimensions(EntityPose)`，当姿势是 `CROUCHING` 且实体是玩家时，把返回的 `EntityDimensions` 的眼睛高度按比例换回站立值（1.62），宽高不动。于是：

- 相机不再下浮（站立/蹲下无缝切换）
- 准星射线起点也跟着眼睛高度走，不会出现"看得到打不到"
- 潜行判定、碰撞箱、服务端校验全都不变

## 源码说明

```
src/main/java/cc/noeyedip/mixin/PlayerLikeEntityMixin.java   # 唯一的核心逻辑
src/main/resources/fabric.mod.json
src/main/resources/noeyedip.mixins.json
```

相关方法（1.21.11 Yarn）：

- `PlayerLikeEntity#getBaseDimensions(EntityPose)` → 蹲下尺寸 `0.6 x 1.5`，眼睛 `1.27`
- `Entity#getEyeHeight(EntityPose)` 就是 `getDimensions(pose).eyeHeight()`
- `Camera#updateEyeHeight()` 用 `getStandingEyeHeight()` 做平滑

## 自己改

想要"蹲下稍微下浮一点"，把 `1.62F / 1.27F` 的系数改小一些即可，例如 `1.45F / 1.27F`。

## 构建

```bash
./gradlew build
# 产物在 build/libs/
```

需要 **JDK 25**（Loom 1.19.6 在更低版本 JVM 上会拒绝加载），Gradle 9.x，Loom 1.19.6。产出的 jar 目标字节码是 Java 21。

## 许可

MIT
