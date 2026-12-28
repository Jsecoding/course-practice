# Git 协作指南

> 本文档面向六人协作开发，说明分支、提交、PR 和冲突处理流程。

## 1. 分支模型

```text
main          稳定版本
  ▲
  └─ release PR
develop       集成分支
  ▲
  └─ PR
feature/auth-foundation   A
feature/employee          B
feature/department        C
feature/statistics        D
feature/frontend-ops      E
feature/database          F
```

规则：

- 禁止直接 push `main`、`develop`；
- 每个人只在自己的 `feature/*` 分支开发；
- PR 从 `feature/*` 合并到 `develop`；
- 至少一名评审人；
- CI 通过后合并；
- 最终 `develop → main` 发布。

## 2. 第一次拉取代码

```bash
git clone git@github.com:Jsecoding/course-practice.git
cd course-practice
git checkout develop
git pull origin develop
git checkout -b feature/frontend-ops
```

如果本地已经克隆过：

```bash
cd course-practice
git fetch origin
git checkout develop
git pull origin develop
git checkout feature/frontend-ops
git merge origin/develop
```

## 3. 日常开发流程

```bash
# 1. 查看当前状态
git status

# 2. 查看改了什么
git diff

# 3. 添加文件
git add README.md docs/API.md

# 4. 提交
git commit -m "feat(frontend): 适配员工管理页面"

# 5. 推送自己的分支
git push -u origin feature/frontend-ops
```

提交信息建议使用：

```text
feat(frontend): 新增员工管理页面
fix(frontend): 修复分页越界显示
test(emp): 补充员工批量删除单元测试
docs: 补充部署文档
chore: 添加 .gitignore
```

## 4. 提交前检查

- [ ] 没有把 `target/`、日志、IDE 配置、密码和 token 加进暂存区；
- [ ] 没有修改其他成员负责的模块代码（除非是预留接口）；
- [ ] 新文件已加入 Git，空目录可放 `.gitkeep`；
- [ ] 运行过 `mvn -B clean test`；
- [ ] 文档和代码一致，没运行的测试没有写成已通过；
- [ ] 先同步过 `develop`，减少冲突。

`.gitignore` 已经忽略构建产物、IDE、日志、环境变量和临时文件；如果发现还有需要忽略的文件，先和 E 沟通。

## 5. 提交 PR

1. 确认自己的分支已推送；
2. 在 GitHub 上从 `feature/*` 向 `develop` 发起 PR；
3. 填写 `.github/PULL_REQUEST_TEMPLATE.md`；
4. 选择评审人（A↔F、B↔C、D↔E）；
5. 等 CI 运行完成；
6. 评审人确认后合并；
7. 合并后删除自己的远程 feature 分支（可选）。

PR 描述中要写清楚：

- 做了什么；
- 怎么验证的；
- 哪些内容还没有验证；
- 是否修改了公共文件。

## 6. 冲突处理

合并 `develop` 时出现冲突：

```bash
git checkout feature/frontend-ops
git fetch origin
git merge origin/develop
```

Git 提示冲突的文件后，用编辑器打开文件，保留双方都需要的内容，删除冲突标记：

- `<<<<<<< HEAD` 到 `=======` 之间是当前分支的内容；
- `=======` 到 `>>>>>>> origin/develop` 之间是 develop 的内容；
- 保留双方都需要的内容后，删除这些冲突标记。

解决后：

```bash
git add 冲突文件
git commit
git push
```

解决不了时不要强行覆盖，先和对方确认接口和公共文件应该以哪边为准。

## 7. 常见操作

查看历史：

```bash
git log --oneline --graph --decorate -10
```

查看某次提交：

```bash
git show <提交号>
```

撤回未提交的修改（危险，会丢修改）：

```bash
git restore 文件路径
```

临时保存修改：

```bash
git stash push -m "临时保存"
git stash list
git stash pop
```

不要使用 `git push --force` 覆盖别人的分支；如果确实需要调整历史，先和团队确认。

## 8. 当前仓库的 .gitignore

当前仓库补了 `.gitignore`，主要忽略：

```text
target/
.idea/
*.iml
.vscode/
logs/
*.log
app.pid
.env
*.pem
*.key
node_modules/
dist/
```

这样构建产物、IDE 配置、日志、密钥和本地前端依赖不会误提交。
