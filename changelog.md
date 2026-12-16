# Changelog - v0.1.4-alpha
### Changed
- The trail now starts inside the broom's bristles and follows the broom's rotation and bobbing.
- The trail curves more smoothly through turns and tapers to a fine point.

### Fixed
- The summon / recall key now works correctly
- Reduced ripples in the trail's bright core and smoothed out jumps at both ends.

### 调整
- 拖尾起点移入帚穗内部，随扫帚旋转和上下浮动。
- 转弯时拖尾曲线更平滑，末端逐渐收尖。

### 修复
- 修复了召唤／召回快捷键失效的问题。
- 减少了拖尾亮芯的波纹，修复了头部闪现和尾尖跳动的问题。

# Changelog - v0.1.3-alpha
### Added
- Updated the GUI — that's exhausting...
- The broom now steps up slopes and low obstacles (auto-step height: 1 block)
- The broom auto-floats a tiny distance above the ground
- Soul Lantern can also be used as a pendant. It's decorative only and will only glow if lambDynamicLights is installed
- Optimized trail code and adjusted trail visuals (still looks rough; will be completely rewritten later)
- Added the "Always" hover mode
- Adjusted the "Smart" hover mode's logic

### 新增
- 更新了GUI————画GUI累死我了，燃尽了
- 灵魂灯笼也可作为挂件，同样本身只做装饰，只有装了lambDynamicLights才会发光
- 扫帚现在具有1格的上坡高度
- 扫帚在近地面会自动保持一小段离地高度
- 优化拖尾代码，调整了拖尾表现（但看起来还是很难受，以后会彻底重做）
- 增加了“一直”的悬停模式
- 调整了“智能”悬停模式的判定

# Changelog - v0.1.2-alpha.2
### Fixed
- Fixed the crash that occurs on a dedicated server (peak alpha behavior 😅)

### *A suggestion*
- At this stage, I don't recommend putting this mod on a public server – just start **a fresh singleplayer world** instead.
- If you run into any bugs, please do report them – that would be hugely appreciated 🙏
- Once I get to a proper Release version, I'll be happy to guarantee its stability.

### 修复
- 修了独立服务器崩溃的问题（确实是 alpha 的样子 😅）

### *一个建议*
- 现阶段不建议大家把这模组丢公开服务器里玩，推荐开一个**全新的单人存档**来体验
- 如果遇到任何奇怪的问题，能帮我报个 Bug 就太好了 🙏
- 等我更新到 Release 版本，到时候再向大家保证稳定性

# Changelog - v0.1.2-alpha.1
A hotfix, new features will be updated this weekend
修复几个BUG，新内容周末更新

### Fixed
- Bounding box now only injects in collide(), **no longer blocks riding interaction**
- Shrunk bounding box — fits through 1×2 gaps
- Fixed broom summon failing when standing on ground
- Block inputs when GUI/chat/dead/sleeping/spectator

### 修复
- 碰撞箱改为只注入 collide() 中的 getBoundingBox()，**不再阻挡骑乘交互**
- 调小碰撞箱，现在可通过 1×2 格通道
- 修复地面召唤扫帚失败的问题
- 玩家打开界面/聊天框/死亡/睡觉/旁观者时屏蔽快捷键输入

# Changelog — v0.1.2-alpha

### Added
- Lantern pendant (vanilla lantern in pendant slot)
- Conditional dynamic light integration (LambDynamicLights) — lights up the lantern
- Tag-based pendant slot filtering, UniqueSlot refactor, stack limit
- Dynamic collision box adjustment to prevent wall clipping

### Fixed
- **Canceled fall damage** (sorry :( only tested in creative mode)
- EffectMode now persists correctly through entity→item→entity cycles

### 新增
- 灯笼挂件（原版灯笼入槽）
- 安装有动态光源模组（LambDynamicLights）时使灯笼发光
- 挂件槽标签过滤、UniqueSlot 重构、堆叠数限制
- 动态调整碰撞箱，防止玩家卡墙

### 修复
- **取消了摔落伤害**，（很抱歉:( 之前只在创造模式测试没注意这个）
- 特效模式现在正常保存了

# Changelog — v0.1.1-alpha

### Added
- Custom tooltips: Broom Bell UUID info, pendant Touhou Project attribution (CN/EN)
- Pendant physics rendering

### Changed
- Adjusted particle effects
- Removed unused textures

### Fixed
- PARTICLES_ONLY mode now correctly emits particles

### 新增
- Tooltip: 扫帚铃铛的绑定uuid信息，挂件显示东方Project二创声明
- 挂件的物理效果渲染

### 修改
- 调整了粒子效果
- 移除了没有使用到的纹理

### 修复
- 特效模式的"仅粒子"现在正常释放粒子了

# Changelog — v0.1.0-alpha

### Added
- Rideable magic broom with flight physics, boost capability, and 3 seating positions 
- Broom Bell for remote summoning and recall 
- Floating platform on dismount, switchable between 2 modes 
- Rough visual effects 
- In-game GUI for mode switching 
- Localization: English & Chinese 
- A broom pendant

### 新增
- 可骑乘的魔法扫帚，包含飞行物理、加速功能及 3 种乘骑坐姿
- 扫帚铃铛，用于远程召唤与召回 
- 下车后扫帚可作为浮空平台，支持 2 种模式切换 
- 粗糙的视觉特效 
- 游戏内模式切换 GUI 
- 中英双语本地化 
- 一个扫帚挂件
