# Thunder Fighter

Spring Boot + MyBatis 重构版雷霆战机。项目启动后先进入账号登录/注册界面，登录成功后进入 Swing 游戏窗口。

## 功能

- 账号注册、登录和退出登录
- BCrypt 密码哈希存储
- MyBatis 连接 MySQL
- 游戏分数保存和排行榜
- 开始、暂停/继续、重新开始、核弹清屏
- 图片资源随 jar 一起打包，不依赖原素材目录
- 调整后的前期难度：5 条生命、更慢的初始刷怪、更低的初始敌机速度、更平滑的升级曲线

## 环境

- JDK 8
- Maven 3
- MySQL 8

默认数据库名是 `fly_game_boot`，默认用户是 `root`。数据库密码不提交到仓库，请通过环境变量 `FLYGAME_DB_PASSWORD` 提供。

## 初始化数据库

Windows 下可以直接运行：

```bat
init-db.bat
```

或者用 PowerShell：

```powershell
$env:FLYGAME_DB_PASSWORD='你的MySQL密码'
$env:MYSQL_PWD=$env:FLYGAME_DB_PASSWORD
Get-Content -Raw -Encoding UTF8 .\sql\init.sql | & "$env:MYSQL_HOME\bin\mysql.exe" -uroot --default-character-set=utf8mb4
Remove-Item Env:MYSQL_PWD
```

## 构建

```powershell
mvn clean package
```

构建产物：

```text
target\fly-game-springboot.jar
```

## 运行

PowerShell：

```powershell
$env:FLYGAME_DB_PASSWORD='你的MySQL密码'
java -jar target\fly-game-springboot.jar
```

也可以双击：

```text
run.bat
```

如果没有提前设置 `FLYGAME_DB_PASSWORD`，`run.bat` 会提示输入 MySQL 密码。

## 操作

- `W/A/S/D`: 移动
- `J`: 射击
- `H`: 使用核弹
- `P`: 暂停/继续
- `R`: 重新开始
- `Space`: 开始

右侧面板也提供开始、暂停/继续、重新开始、排行榜和退出登录按钮。

## 图片资源

游戏使用的图片放在：

```text
src/main/resources/assets
```

Maven 打包后会进入 jar 的：

```text
BOOT-INF/classes/assets
```

代码通过 classpath 读取，例如 `/assets/hero.png`，所以发布 jar 时不需要额外复制原素材目录。

## 难度参数

当前难度调整集中在：

- 初始生命：`5`
- 初始刷怪间隔：约 `70 - level * 3` 帧，最低 24 帧
- 敌机速度：前期约 `2-4 px/frame`
- 升级节奏：每 20 分提升 1 级
- 核弹奖励：每 15 分奖励 1 个

相关代码：

```text
src/main/java/com/flygame/ui/GamePanel.java
src/main/java/com/flygame/game/Enemy.java
```

## 常见问题

如果启动后没有登录/注册窗口，而是直接进入旧游戏，说明运行的是旧项目入口。请确认当前目录是本项目根目录，并使用：

```powershell
java -jar target\fly-game-springboot.jar
```

如果提示数据库连接失败，请检查：

- MySQL 服务是否启动
- `fly_game_boot` 数据库是否已初始化
- `FLYGAME_DB_PASSWORD` 是否设置正确
- `src/main/resources/application.yml` 中的数据库地址和用户是否匹配本机环境
