# 智学宝 - AI能力需求分析

## 一、项目计划 vs 当前实现对比

### 已完成功能 ✅

| 功能模块 | 计划要求 | 当前状态 | 完成度 |
|---------|---------|---------|--------|
| 项目架构 | MVVM + Hilt + Room | ✅ 已完成 | 100% |
| 底部导航 | 4个Tab | ✅ 已完成（5个Tab含设置） | 100% |
| 数据库设计 | Question/Paper/Folder | ✅ 已完成（含StudyRecord） | 100% |
| 我的书包-列表 | 网格展示、添加、删除 | ✅ 已完成 | 100% |
| 我的书包-编辑器 | 拖拽排序、题目管理 | ✅ 已完成 | 90% |
| 我的题库-列表 | 题目展示、收藏夹 | ✅ 已完成 | 100% |
| 我的题库-导入 | 拍照、相册 | ✅ 框架完成 | 70% |
| 拍照功能 | CameraX集成 | ✅ 已完成 | 100% |
| OCR识别 | ML Kit集成 | ✅ 已完成 | 80% |
| AI切分 | 智能切分 | ⚠️ 模拟实现 | 30% |
| 题海模块 | 筛选、列表 | ⚠️ UI框架 | 30% |
| 试卷库模块 | 筛选、下载 | ⚠️ UI框架 | 30% |

### 缺失功能 ❌

| 功能 | 计划描述 | 缺失原因 |
|------|---------|---------|
| **AI多题智能切分** | 自动检测题目边界 | 需要AI模型/API |
| **AI题型识别** | 自动识别选择/填空/简答 | 需要AI模型/API |
| **AI答案分离** | 从题目中分离答案 | 需要AI模型/API |
| **AI知识点标注** | 自动标注知识点 | 需要AI模型/API |
| **切分边界调整UI** | 拖动分隔线调整 | 需要开发 |
| **富文本编辑器** | 支持公式、图片 | 需要集成库 |
| **PDF导出** | 导出为PDF文件 | 需要集成库 |
| **Word导出** | 导出为Word文件 | 需要集成库 |
| **题海数据** | 公共题库数据 | 需要后端API |
| **试卷库数据** | 公共试卷数据 | 需要后端API |
| **图片预处理** | 倾斜校正、去噪 | 需要图像处理 |

---

## 二、需要的AI能力清单

### 🔥 核心AI能力（必需）

#### 1. OCR文字识别 AI
**功能**: 识别图片中的文字
**当前状态**: ✅ 已集成Google ML Kit
**推荐方案**:
- 方案A: Google ML Kit（已集成，免费，离线）
- 方案B: 百度OCR API（更准确，需联网，有免费额度）
- 方案C: 阿里云OCR（企业级，付费）

**API示例（百度OCR）**:
```
POST https://aip.baidubce.com/rest/2.0/ocr/v1/general_basic
参数: image (base64编码的图片)
返回: { "words_result": [{"words": "识别的文字"}] }
```

#### 2. AI多题智能切分 ⭐核心亮点
**功能**: 从一张图片中检测并切分多道题目
**当前状态**: ❌ 仅模拟实现
**推荐方案**:

| 方案 | 技术 | 优点 | 缺点 | 推荐度 |
|------|------|------|------|--------|
| A | 百度OCR+版面分析 | 准确率高 | 需联网 | ⭐⭐⭐⭐⭐ |
| B | YOLO目标检测 | 离线可用 | 需训练模型 | ⭐⭐⭐ |
| C | 规则+OpenCV | 轻量级 | 准确率低 | ⭐⭐ |

**推荐API（百度版面分析）**:
```
POST https://aip.baidubce.com/rest/2.0/ocr/v1/doc_analysis
功能: 文档版面分析，自动检测段落、表格、图片区域
返回: 每个区域的坐标和类型
```

#### 3. AI题型识别
**功能**: 自动识别题目类型（选择题/填空题/简答题等）
**当前状态**: ❌ 未实现
**推荐方案**:
- 方案A: 规则匹配（简单，准确率70%）
- 方案B: 文本分类模型（准确率90%+）
- 方案C: GPT/文心一言API（最准确，成本高）

**规则匹配示例**:
```kotlin
fun detectQuestionType(text: String): String {
    return when {
        text.contains(Regex("[A-D]\\s*[.、]")) -> "CHOICE"  // 选择题
        text.contains(Regex("_{2,}|（\\s*）")) -> "FILL"    // 填空题
        text.contains(Regex("判断|对错|√|×")) -> "JUDGE"   // 判断题
        text.contains(Regex("计算|求|解")) -> "CALC"       // 计算题
        else -> "ANSWER"                                    // 简答题
    }
}
```

#### 4. AI答案分离
**功能**: 从题目文本中分离出答案部分
**当前状态**: ❌ 未实现
**推荐方案**:
- 规则匹配: 识别"答案:"、"Answer:"等关键词
- NLP模型: 使用序列标注模型

**规则匹配示例**:
```kotlin
fun separateAnswer(text: String): Pair<String, String?> {
    val patterns = listOf(
        "答案[：:]\\s*(.+)",
        "Answer[：:]\\s*(.+)",
        "参考答案[：:]\\s*(.+)"
    )
    for (pattern in patterns) {
        val match = Regex(pattern).find(text)
        if (match != null) {
            val question = text.substring(0, match.range.first)
            val answer = match.groupValues[1]
            return Pair(question, answer)
        }
    }
    return Pair(text, null)
}
```

---

### 🌟 增强AI能力（可选）

#### 5. AI知识点标注
**功能**: 自动为题目标注知识点
**推荐方案**: 
- 关键词匹配 + 知识点库
- 文本分类模型
- GPT API

#### 6. AI智能组卷
**功能**: 根据知识点、难度自动推荐题目组成试卷
**推荐方案**:
- 规则引擎（按知识点覆盖率、难度分布）
- 推荐算法（协同过滤）

#### 7. AI错题分析
**功能**: 分析用户错题，找出薄弱知识点
**推荐方案**:
- 统计分析（错误率、知识点分布）
- 机器学习（预测易错题）

#### 8. AI学科/年级推断
**功能**: 根据题目内容推断学科和年级
**推荐方案**:
- 关键词匹配
- 文本分类模型

---

## 三、推荐的AI服务商

### 1. 百度AI开放平台 ⭐推荐
**网址**: https://ai.baidu.com/
**服务**:
- 通用文字识别（OCR）
- 文档版面分析
- 表格识别
- 公式识别

**价格**:
- 免费额度: 50,000次/天
- 超出: 0.002元/次

**集成方式**:
```kotlin
// 1. 获取Access Token
val tokenUrl = "https://aip.baidubce.com/oauth/2.0/token"
val params = mapOf(
    "grant_type" to "client_credentials",
    "client_id" to API_KEY,
    "client_secret" to SECRET_KEY
)

// 2. 调用OCR接口
val ocrUrl = "https://aip.baidubce.com/rest/2.0/ocr/v1/general_basic"
val response = httpClient.post(ocrUrl) {
    parameter("access_token", accessToken)
    body = FormDataContent(Parameters.build {
        append("image", base64Image)
    })
}
```

### 2. 阿里云OCR
**网址**: https://www.aliyun.com/product/ocr
**服务**: 通用OCR、表格OCR、票据OCR
**价格**: 0.01元/次起

### 3. 腾讯云OCR
**网址**: https://cloud.tencent.com/product/ocr
**服务**: 通用OCR、手写体识别
**价格**: 0.008元/次起

### 4. Google ML Kit（已集成）
**服务**: 本地OCR识别
**价格**: 免费
**优点**: 离线可用
**缺点**: 中文识别准确率一般

---

## 四、AI集成优先级

### Phase 1: 核心功能（1-2天）
1. ✅ OCR文字识别（已完成）
2. 🔄 AI题型识别（规则匹配）
3. 🔄 AI答案分离（规则匹配）

### Phase 2: 智能切分（2-3天）
4. 🔄 集成百度版面分析API
5. 🔄 实现题目边界检测
6. 🔄 实现智能切分算法

### Phase 3: 增强功能（可选）
7. AI知识点标注
8. AI智能组卷
9. AI错题分析

---

## 五、具体实现建议

### 1. 题型识别实现


```kotlin
// QuestionTypeDetector.kt
object QuestionTypeDetector {
    
    fun detect(text: String): String {
        val lowerText = text.lowercase()
        
        // 选择题特征
        if (hasChoicePattern(text)) {
            return QuestionEntity.TYPE_CHOICE
        }
        
        // 填空题特征
        if (hasFillPattern(text)) {
            return QuestionEntity.TYPE_FILL
        }
        
        // 判断题特征
        if (hasJudgePattern(lowerText)) {
            return QuestionEntity.TYPE_JUDGE
        }
        
        // 计算题特征
        if (hasCalcPattern(lowerText)) {
            return QuestionEntity.TYPE_CALC
        }
        
        // 翻译题特征
        if (hasTranslatePattern(lowerText)) {
            return QuestionEntity.TYPE_TRANSLATE
        }
        
        // 默认简答题
        return QuestionEntity.TYPE_ANSWER
    }
    
    private fun hasChoicePattern(text: String): Boolean {
        // A. B. C. D. 或 A、B、C、D
        return text.contains(Regex("[A-D]\\s*[.、．]"))
    }
    
    private fun hasFillPattern(text: String): Boolean {
        // 下划线或括号
        return text.contains(Regex("_{3,}|（\\s*）|\\(\\s*\\)"))
    }
    
    private fun hasJudgePattern(text: String): Boolean {
        return text.contains("判断") || 
               text.contains("对错") ||
               text.contains("正确") && text.contains("错误")
    }
    
    private fun hasCalcPattern(text: String): Boolean {
        return text.contains("计算") || 
               text.contains("求") ||
               text.contains(Regex("[=+\\-×÷]"))
    }
    
    private fun hasTranslatePattern(text: String): Boolean {
        return text.contains("翻译") || 
               text.contains("translate") ||
               text.contains("英译中") ||
               text.contains("中译英")
    }
}
```

### 2. 答案分离实现

```kotlin
// AnswerSeparator.kt
object AnswerSeparator {
    
    private val answerPatterns = listOf(
        Regex("【答案】\\s*(.+?)(?=【|$)", RegexOption.DOT_MATCHES_ALL),
        Regex("答案[：:]\\s*(.+?)(?=解析|分析|$)", RegexOption.DOT_MATCHES_ALL),
        Regex("Answer[：:]\\s*(.+?)(?=Analysis|$)", RegexOption.IGNORE_CASE),
        Regex("参考答案[：:]\\s*(.+?)(?=解析|$)", RegexOption.DOT_MATCHES_ALL)
    )
    
    private val analysisPatterns = listOf(
        Regex("【解析】\\s*(.+?)$", RegexOption.DOT_MATCHES_ALL),
        Regex("解析[：:]\\s*(.+?)$", RegexOption.DOT_MATCHES_ALL),
        Regex("分析[：:]\\s*(.+?)$", RegexOption.DOT_MATCHES_ALL)
    )
    
    data class SeparatedQuestion(
        val content: String,
        val answer: String?,
        val analysis: String?
    )
    
    fun separate(text: String): SeparatedQuestion {
        var content = text
        var answer: String? = null
        var analysis: String? = null
        
        // 提取答案
        for (pattern in answerPatterns) {
            val match = pattern.find(text)
            if (match != null) {
                answer = match.groupValues[1].trim()
                content = text.substring(0, match.range.first).trim()
                break
            }
        }
        
        // 提取解析
        for (pattern in analysisPatterns) {
            val match = pattern.find(text)
            if (match != null) {
                analysis = match.groupValues[1].trim()
                if (answer == null) {
                    content = text.substring(0, match.range.first).trim()
                }
                break
            }
        }
        
        return SeparatedQuestion(content, answer, analysis)
    }
}
```

### 3. 学科识别实现

```kotlin
// SubjectDetector.kt
object SubjectDetector {
    
    private val subjectKeywords = mapOf(
        QuestionEntity.SUBJECT_CHINESE to listOf(
            "词语", "成语", "拼音", "阅读", "作文", "文言文", "诗词"
        ),
        QuestionEntity.SUBJECT_MATH to listOf(
            "计算", "方程", "函数", "几何", "三角", "概率", "向量"
        ),
        QuestionEntity.SUBJECT_ENGLISH to listOf(
            "translate", "english", "grammar", "vocabulary", "reading"
        ),
        QuestionEntity.SUBJECT_PHYSICS to listOf(
            "力", "速度", "加速度", "电流", "电压", "能量", "牛顿"
        ),
        QuestionEntity.SUBJECT_CHEMISTRY to listOf(
            "化学", "元素", "反应", "分子", "原子", "酸碱", "氧化"
        ),
        QuestionEntity.SUBJECT_BIOLOGY to listOf(
            "细胞", "基因", "遗传", "生物", "蛋白质", "DNA"
        ),
        QuestionEntity.SUBJECT_HISTORY to listOf(
            "历史", "朝代", "战争", "革命", "改革"
        ),
        QuestionEntity.SUBJECT_GEOGRAPHY to listOf(
            "地理", "气候", "地形", "河流", "经纬度"
        ),
        QuestionEntity.SUBJECT_POLITICS to listOf(
            "政治", "法律", "公民", "权利", "义务"
        )
    )
    
    fun detect(text: String): String {
        val lowerText = text.lowercase()
        var maxScore = 0
        var detectedSubject = QuestionEntity.SUBJECT_CHINESE // 默认语文
        
        for ((subject, keywords) in subjectKeywords) {
            var score = 0
            for (keyword in keywords) {
                if (lowerText.contains(keyword.lowercase())) {
                    score++
                }
            }
            if (score > maxScore) {
                maxScore = score
                detectedSubject = subject
            }
        }
        
        return detectedSubject
    }
}
```

---

## 六、百度OCR集成代码

```kotlin
// BaiduOcrService.kt
class BaiduOcrService(
    private val apiKey: String,
    private val secretKey: String
) {
    private var accessToken: String? = null
    private var tokenExpireTime: Long = 0
    
    private val client = OkHttpClient()
    private val gson = Gson()
    
    // 获取Access Token
    suspend fun getAccessToken(): String {
        if (accessToken != null && System.currentTimeMillis() < tokenExpireTime) {
            return accessToken!!
        }
        
        return withContext(Dispatchers.IO) {
            val url = "https://aip.baidubce.com/oauth/2.0/token" +
                "?grant_type=client_credentials" +
                "&client_id=$apiKey" +
                "&client_secret=$secretKey"
            
            val request = Request.Builder().url(url).post("".toRequestBody()).build()
            val response = client.newCall(request).execute()
            val json = gson.fromJson(response.body?.string(), JsonObject::class.java)
            
            accessToken = json.get("access_token").asString
            tokenExpireTime = System.currentTimeMillis() + 
                (json.get("expires_in").asLong - 60) * 1000
            
            accessToken!!
        }
    }
    
    // 通用文字识别
    suspend fun recognizeText(bitmap: Bitmap): List<String> {
        val token = getAccessToken()
        val base64 = bitmapToBase64(bitmap)
        
        return withContext(Dispatchers.IO) {
            val url = "https://aip.baidubce.com/rest/2.0/ocr/v1/general_basic?access_token=$token"
            
            val body = FormBody.Builder()
                .add("image", base64)
                .build()
            
            val request = Request.Builder().url(url).post(body).build()
            val response = client.newCall(request).execute()
            val json = gson.fromJson(response.body?.string(), JsonObject::class.java)
            
            val results = mutableListOf<String>()
            json.getAsJsonArray("words_result")?.forEach { item ->
                results.add(item.asJsonObject.get("words").asString)
            }
            results
        }
    }
    
    // 文档版面分析（用于题目切分）
    suspend fun analyzeDocument(bitmap: Bitmap): List<DocumentRegion> {
        val token = getAccessToken()
        val base64 = bitmapToBase64(bitmap)
        
        return withContext(Dispatchers.IO) {
            val url = "https://aip.baidubce.com/rest/2.0/ocr/v1/doc_analysis?access_token=$token"
            
            val body = FormBody.Builder()
                .add("image", base64)
                .build()
            
            val request = Request.Builder().url(url).post(body).build()
            val response = client.newCall(request).execute()
            val json = gson.fromJson(response.body?.string(), JsonObject::class.java)
            
            val regions = mutableListOf<DocumentRegion>()
            json.getAsJsonArray("results")?.forEach { item ->
                val obj = item.asJsonObject
                val words = obj.getAsJsonObject("words")
                val rect = obj.getAsJsonObject("words_location")
                
                regions.add(DocumentRegion(
                    text = words?.get("word")?.asString ?: "",
                    left = rect?.get("left")?.asInt ?: 0,
                    top = rect?.get("top")?.asInt ?: 0,
                    width = rect?.get("width")?.asInt ?: 0,
                    height = rect?.get("height")?.asInt ?: 0
                ))
            }
            regions
        }
    }
    
    private fun bitmapToBase64(bitmap: Bitmap): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        return Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
    }
    
    data class DocumentRegion(
        val text: String,
        val left: Int,
        val top: Int,
        val width: Int,
        val height: Int
    )
}
```

---

## 七、总结

### 必需的AI能力
1. **OCR文字识别** - ✅ 已有ML Kit，可升级百度OCR
2. **题目切分** - ❌ 需要百度版面分析API
3. **题型识别** - 🔄 可用规则匹配实现
4. **答案分离** - 🔄 可用规则匹配实现

### 推荐的AI服务
- **首选**: 百度AI开放平台（免费额度大，中文支持好）
- **备选**: 阿里云OCR、腾讯云OCR

### 实现优先级
1. 先用规则匹配实现题型识别和答案分离
2. 再集成百度OCR提升识别准确率
3. 最后集成版面分析实现智能切分

### 预估成本
- 开发阶段: 免费（使用免费额度）
- 生产环境: 约0.002元/次（百度OCR）
- 月均成本: 约100-500元（按5万次/月计算）
