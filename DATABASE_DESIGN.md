# 数据库设计文档

## 概述

智学宝使用Room数据库进行本地数据持久化，包含4个核心表。

## 数据库版本

**当前版本**: 2  
**数据库名称**: study_app_database

## 表结构

### 1. questions表（题目表）

存储所有题目信息，支持多种题型和丰富的元数据。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | Long | 主键，自增 | - |
| **基本信息** |
| content | String | 题目内容 | - |
| type | String | 题型 | - |
| subject | String | 学科 | - |
| grade | Int | 年级(1-12) | - |
| difficulty | Int | 难度(1-4) | - |
| **答案和解析** |
| answer | String? | 答案 | null |
| analysis | String? | 解析 | null |
| options | String? | 选项(JSON) | null |
| **分类和标签** |
| knowledgePoints | String | 知识点(JSON) | - |
| tags | String | 标签(JSON) | "[]" |
| chapter | String? | 章节 | null |
| **媒体资源** |
| images | String | 图片URL(JSON) | - |
| audioUrl | String? | 音频URL | null |
| videoUrl | String? | 视频URL | null |
| **来源信息** |
| source | String? | 来源 | null |
| sourceDetail | String? | 来源详情 | null |
| isFromOcr | Boolean | 是否OCR | false |
| ocrConfidence | Float? | OCR置信度 | null |
| **统计信息** |
| viewCount | Int | 查看次数 | 0 |
| wrongCount | Int | 错误次数 | 0 |
| correctCount | Int | 正确次数 | 0 |
| lastViewedAt | Long? | 最后查看时间 | null |
| **关联信息** |
| folderId | Long? | 收藏夹ID | null |
| paperIds | String | 试卷ID列表(JSON) | "[]" |
| **状态标记** |
| isFavorite | Boolean | 是否收藏 | false |
| isWrong | Boolean | 是否错题 | false |
| isMarked | Boolean | 是否标记 | false |
| status | String | 状态 | "ACTIVE" |
| **时间戳** |
| createdAt | Long | 创建时间 | 当前时间 |
| updatedAt | Long | 更新时间 | 当前时间 |

**题型常量**:
- CHOICE: 选择题
- FILL: 填空题
- ANSWER: 简答题
- CALC: 计算题
- JUDGE: 判断题
- ESSAY: 作文题
- READING: 阅读理解
- TRANSLATE: 翻译题

**学科常量**:
- CHINESE: 语文
- MATH: 数学
- ENGLISH: 英语
- PHYSICS: 物理
- CHEMISTRY: 化学
- BIOLOGY: 生物
- POLITICS: 政治
- HISTORY: 历史
- GEOGRAPHY: 地理

**难度常量**:
- 1: 简单
- 2: 中等
- 3: 困难
- 4: 挑战

### 2. papers表（试卷表）

存储试卷、错题本等信息。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | Long | 主键，自增 | - |
| **基本信息** |
| name | String | 试卷名称 | - |
| type | String | 类型 | - |
| description | String? | 描述 | null |
| **题目信息** |
| questionIds | String | 题目ID列表(JSON) | - |
| questionCount | Int | 题目数量 | 0 |
| sections | String | 大题分组(JSON) | "[]" |
| **分数信息** |
| totalScore | Int? | 总分 | null |
| scoreDistribution | String? | 分数分布(JSON) | null |
| passingScore | Int? | 及格分 | null |
| **分类信息** |
| subject | String? | 学科 | null |
| grade | Int? | 年级 | null |
| difficulty | Int? | 平均难度 | null |
| tags | String | 标签(JSON) | "[]" |
| **时间信息** |
| duration | Int? | 考试时长(分钟) | null |
| examDate | Long? | 考试日期 | null |
| **来源信息** |
| source | String? | 来源 | null |
| sourceDetail | String? | 来源详情 | null |
| **统计信息** |
| useCount | Int | 使用次数 | 0 |
| lastUsedAt | Long? | 最后使用时间 | null |
| averageScore | Float? | 平均分 | null |
| completionRate | Float? | 完成率 | null |
| **状态信息** |
| status | String | 状态 | "DRAFT" |
| isPublic | Boolean | 是否公开 | false |
| isFavorite | Boolean | 是否收藏 | false |
| isTemplate | Boolean | 是否模板 | false |
| **配置信息** |
| config | String? | 配置(JSON) | null |
| coverImage | String? | 封面图片 | null |
| **时间戳** |
| createdAt | Long | 创建时间 | 当前时间 |
| updatedAt | Long | 更新时间 | 当前时间 |

**类型常量**:
- EXAM: 试卷
- WRONG_BOOK: 错题本
- PRACTICE: 练习
- HOMEWORK: 作业
- TEST: 测验

**状态常量**:
- DRAFT: 草稿
- PUBLISHED: 已发布
- ARCHIVED: 归档
- DELETED: 已删除

### 3. folders表（收藏夹表）

存储收藏夹信息，支持嵌套结构。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | Long | 主键，自增 | - |
| **基本信息** |
| name | String | 收藏夹名称 | - |
| type | String | 类型 | - |
| description | String? | 描述 | null |
| icon | String? | 图标 | null |
| color | String? | 颜色 | null |
| **题目信息** |
| questionIds | String | 题目ID列表(JSON) | - |
| questionCount | Int | 题目数量 | 0 |
| **分类信息** |
| subject | String? | 学科 | null |
| grade | Int? | 年级 | null |
| tags | String | 标签(JSON) | "[]" |
| **父级信息** |
| parentId | Long? | 父收藏夹ID | null |
| level | Int | 层级 | 0 |
| path | String | 路径 | "" |
| **排序信息** |
| sortOrder | Int | 排序顺序 | 0 |
| sortType | String | 排序类型 | "TIME_DESC" |
| **统计信息** |
| viewCount | Int | 查看次数 | 0 |
| lastViewedAt | Long? | 最后查看时间 | null |
| **状态信息** |
| isDefault | Boolean | 是否默认 | false |
| isSystem | Boolean | 是否系统 | false |
| isLocked | Boolean | 是否锁定 | false |
| status | String | 状态 | "ACTIVE" |
| **时间戳** |
| createdAt | Long | 创建时间 | 当前时间 |
| updatedAt | Long | 更新时间 | 当前时间 |

**类型常量**:
- COLLECTION: 收藏
- IMPORT: 导入
- WRONG: 错题
- FAVORITE: 收藏
- RECENT: 最近

**排序类型常量**:
- TIME_DESC: 时间降序
- TIME_ASC: 时间升序
- NAME_ASC: 名称升序
- NAME_DESC: 名称降序

### 4. study_records表（学习记录表）

存储用户的学习历史和答题情况。

| 字段名 | 类型 | 说明 | 默认值 |
|--------|------|------|--------|
| id | Long | 主键，自增 | - |
| **关联信息** |
| questionId | Long | 题目ID | - |
| paperId | Long? | 试卷ID | null |
| **答题信息** |
| userAnswer | String? | 用户答案 | null |
| isCorrect | Boolean | 是否正确 | - |
| score | Float? | 得分 | null |
| maxScore | Float? | 满分 | null |
| **时间信息** |
| startTime | Long | 开始时间 | - |
| endTime | Long | 结束时间 | - |
| duration | Long | 用时(秒) | - |
| **状态信息** |
| attemptCount | Int | 尝试次数 | 1 |
| isMarked | Boolean | 是否标记 | false |
| note | String? | 笔记 | null |
| **时间戳** |
| createdAt | Long | 创建时间 | 当前时间 |

## 索引设计

### questions表索引
```sql
CREATE INDEX idx_questions_subject ON questions(subject)
CREATE INDEX idx_questions_grade ON questions(grade)
CREATE INDEX idx_questions_difficulty ON questions(difficulty)
CREATE INDEX idx_questions_folder ON questions(folderId)
CREATE INDEX idx_questions_created ON questions(createdAt)
```

### papers表索引
```sql
CREATE INDEX idx_papers_type ON papers(type)
CREATE INDEX idx_papers_subject ON papers(subject)
CREATE INDEX idx_papers_status ON papers(status)
CREATE INDEX idx_papers_updated ON papers(updatedAt)
```

### folders表索引
```sql
CREATE INDEX idx_folders_type ON folders(type)
CREATE INDEX idx_folders_parent ON folders(parentId)
```

### study_records表索引
```sql
CREATE INDEX idx_records_question ON study_records(questionId)
CREATE INDEX idx_records_paper ON study_records(paperId)
CREATE INDEX idx_records_created ON study_records(createdAt)
```

## 数据关系

```
┌─────────────┐
│  folders    │
│  (收藏夹)   │
└──────┬──────┘
       │ 1:N
       ▼
┌─────────────┐      N:M      ┌─────────────┐
│  questions  │◄──────────────►│   papers    │
│  (题目)     │                │  (试卷)     │
└──────┬──────┘                └─────────────┘
       │ 1:N
       ▼
┌─────────────┐
│study_records│
│ (学习记录)  │
└─────────────┘
```

## JSON字段格式

### questionIds (题目ID列表)
```json
[1, 2, 3, 4, 5]
```

### knowledgePoints (知识点)
```json
["平方差公式", "因式分解", "代数运算"]
```

### tags (标签)
```json
["重点", "易错", "高频"]
```

### options (选项)
```json
["A. 选项1", "B. 选项2", "C. 选项3", "D. 选项4"]
```

### sections (大题分组)
```json
[
  {
    "name": "一、选择题",
    "questionIds": [1, 2, 3],
    "score": 30
  },
  {
    "name": "二、填空题",
    "questionIds": [4, 5],
    "score": 20
  }
]
```

## 数据迁移策略

当前使用 `fallbackToDestructiveMigration()` 进行破坏性迁移（开发阶段）。

生产环境应提供迁移策略：

```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // 添加新字段
        database.execSQL("ALTER TABLE questions ADD COLUMN tags TEXT NOT NULL DEFAULT '[]'")
        // 创建新表
        database.execSQL("CREATE TABLE study_records (...)")
    }
}
```

## 性能优化建议

1. **批量操作**: 使用 `@Transaction` 注解
2. **分页加载**: 使用 Paging 3 库
3. **索引优化**: 为常用查询字段添加索引
4. **缓存策略**: 使用 Flow 进行响应式更新
5. **数据清理**: 定期清理过期数据

## 备份和恢复

### 导出数据
```kotlin
val dbFile = context.getDatabasePath("study_app_database")
// 复制到外部存储
```

### 导入数据
```kotlin
// 从外部存储复制回数据库目录
// 重启应用
```

---

**版本**: 2  
**最后更新**: 2024年12月19日
