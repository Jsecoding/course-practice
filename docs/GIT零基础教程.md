# Git 零基础教程

> 给第一次使用 Git 的成员看的快速入门。结合本项目的分支模型说明。

## 1. Git 是什么

Git 是版本管理工具，可以记录代码每次修改，也方便多人协作。远程仓库在 GitHub，本地电脑上是一份克隆。每个人在本地修改、提交，再推送到 GitHub，最后通过 PR 合并。

## 2. 常用概念

| 概念 | 简单理解 |
|---|---|
| 仓库 repository | 存放项目文件和历史记录的地方 |
| 分支 branch | 一条独立的开发线，例如 `feature/frontend-ops` |
| 提交 commit | 一次保存记录，带有说明 |
| 远程 remote | GitHub 上的仓库，名字通常叫 `origin` |
| 暂存区 stage | 准备提交的文件列表 |
| pull | 把远程更新拉到本地 |
| push | 把本地提交推到远程 |
| PR | 在 GitHub 上请求把自己的分支合并到目标分支 |

## 3. 第一次使用

### 3.1 配置用户名和邮箱

```bash
git config --global user.name "你的名字"
git config --global user.email "你的邮箱"
```

### 3.2 克隆仓库

```bash
git clone git@github.com:Jsecoding/course-practice.git
cd course-practice
```

如果使用的是 HTTPS，也可以：

```bash
git clone https://github.com/Jsecoding/course-practice.git
```

### 3.3 切换并创建自己的分支

```bash
git checkout develop
git pull origin develop
git checkout -b feature/你的分支名
```

## 4. 每天的工作流程

### 4.1 先同步

```bash
git fetch origin
git checkout develop
git pull origin develop
git checkout feature/你的分支名
git merge origin/develop
```

### 4.2 修改文件后查看状态

```bash
git status
git diff
```

### 4.3 添加和提交

```bash
git add 文件名
# 或添加所有修改（先确认 status，不要把不该提交的文件也加进去）
git add .
git commit -m "feat(模块): 做了什么"
```

### 4.4 推送到远程

```bash
git push -u origin feature/你的分支名
```

第一次推送后，以后可以直接：

```bash
git push
```

## 5. 提交前一定要看

```bash
git status
```

确认没有：

- `target/`；
- 日志；
- IDE 配置；
- 密码、token；
- 别人的模块代码；
- 自己看不懂的自动生成文件。

当前仓库已经有 `.gitignore`，但执行 `git add .` 前仍然要看 `git status`。

## 6. 创建 PR

1. 打开 GitHub 仓库；
2. 进入自己的分支；
3. 点击 `Compare & pull request`；
4. 目标分支选择 `develop`；
5. 填写 PR 模板；
6. 选择评审人；
7. 等 CI 和评审通过后合并。

## 7. 常见错误

### 7.1 改错分支

先看当前分支：

```bash
git branch
```

如果发现修改在 `develop` 上，先不要提交，切到自己分支再继续；已经修改的文件通常会被带到新分支。

### 7.2 提交了 target 或日志

先确认 `.gitignore` 是否生效，然后：

```bash
git rm -r --cached target
git commit -m "chore: 移除误提交的构建产物"
```

### 7.3 忘记写提交信息

```bash
git commit -m "fix(frontend): 修复筛选条件未重置"
```

### 7.4 想撤销本地修改

先看清楚会丢哪些修改：

```bash
git diff
```

确认后再：

```bash
git restore 文件名
```

### 7.5 合并冲突

不要直接覆盖对方的代码。打开冲突文件，保留双方正确内容，删除 `<<<<<<<`、`=======`、`>>>>>>>` 标记，然后：

```bash
git add 文件
git commit
```

不确定时先问对应负责人。

## 8. 本项目的分支

| 成员 | 分支 |
|---|---|
| A | `feature/auth-foundation` |
| B | `feature/employee` |
| C | `feature/department` |
| D | `feature/statistics` |
| E | `feature/frontend-ops` |
| F | `feature/database` |

稳定版本在 `main`，集成分支是 `develop`，不要直接 push 这两个分支。

## 9. 推荐日常口令

```bash
git status
git fetch origin
git merge origin/develop
git add 改过的文件
git commit -m "feat(frontend): 简短说明"
git push
```

记住：**先同步，再修改；先看 status，再 add；写清 commit；PR 到 develop。**
