# 媒体分类词表（App 选项列表）

> 代码真源：`JdcrMediaCatalog.kt`  
> App **直接引用** `all` / `multiSelectNamespaces` 做选项列表，禁止自由输入。  
> 目标场景：个人视频库 + **自推荐**（按细分标签 + 播放/收藏信号挑片）。

---

## 1. 自推荐怎么用

内容标签决定“像什么”；行为字段决定“该不该现在推”。

| 能力 | 数据 |
|------|------|
| 内容匹配 | `media_form` + `media_tag`（场景/情绪/主题/难度/节奏等） |
| 收藏优先 | `favorite_at > 0` |
| 续播 | `watch_progress_ms` + `duration_ms` |
| 降权已刷 | `last_played_at` / `play_count` |
| 排除 | `recommend_enabled = 0` |
| 系列追更 | `series_id` |
| 评分加权 | `user_rating` / `play_weight` |

推荐示例：睡前 + 解压 + 短视频 → `watch_scene=before_sleep` + `mood_topic=satisfying` + `media_form=short_video`，再从 `queryRecommendPool` 里筛。

入库时建议至少选：`media_form` + 1~3 个细标签 +（可选）`watch_scene`/`pace`。不必全填。

### 形态 → 建议标签维度

| media_form | 建议 namespace |
|------------|----------------|
| 任意 | `watch_scene` `pace` `audience` `mood_topic` |
| `tutorial` | `subject` `difficulty`；写代码再加 `coding_topic` |
| `science` | `science_topic` |
| `music`/`mv` | `music_type` `language` |
| `movie`/`tv`/`micro_drama`/`anime` | `movie_genre` `country` `language` |
| `food` | `topic` `food_topic` |
| `sports` | `sport_topic` |
| `game` | `game_topic` |
| 短视频/生活/混剪 | `topic` `content_style` |

---

## 1.1 使用示例（接口已接通）

相关入口：

- 媒体：`JdcrDBFeatMedia`
- 标签：`JdcrDBFeatMediaTag`
- 选项：`JdcrMediaCatalog`

### A. App 列表只从词表取，不要手填

```kotlin
// 单选
val privacyOptions = JdcrMediaCatalog.Privacy.all
val platformOptions = JdcrMediaCatalog.Platform.all
val formOptions = JdcrMediaCatalog.MediaForm.all

// 多选：某一维度
val cookingTopics = JdcrMediaCatalog.FoodTopic.all
val codingTopics = JdcrMediaCatalog.CodingTopic.all

// 或按 namespace 取
val scenes = JdcrMediaCatalog.optionsOf("watch_scene")
```

### B. 下载入库：抖音做饭视频

```kotlin
val uuid = "media-uuid-1"
JdcrDBFeatMedia.upsert(
    JdcrDBDataMedia(
        uuid = uuid,
        fileName = "cook.mp4",
        filePath = "/storage/cook.mp4",
        fileSize = 12_000_000,
        fileSuffix = "mp4",
        mimeType = "video/mp4",
        mediaType = "video",
        sourceFrom = "download",
        platform = JdcrMediaCatalog.Platform.DOUYIN,
        privacy = JdcrMediaCatalog.Privacy.PUBLIC,
        mediaForm = JdcrMediaCatalog.MediaForm.FOOD,
        title = "番茄炒蛋",
        description = "家常做法",
        durationMs = 90_000,
    )
).getOrThrow()

JdcrDBFeatMediaTag.addTags(
    mediaUuid = uuid,
    tags = listOf(
        JdcrDBMediaTag(uuid, "topic", JdcrMediaCatalog.Topic.COOKING),
        JdcrDBMediaTag(uuid, "food_topic", JdcrMediaCatalog.FoodTopic.CHINESE),
        JdcrDBMediaTag(uuid, "watch_scene", JdcrMediaCatalog.WatchScene.MEAL),
        JdcrDBMediaTag(uuid, "pace", JdcrMediaCatalog.Pace.LIGHT),
    )
).getOrThrow()
```

### C. 普通网站：platform=web + 自填 page_host

```kotlin
JdcrDBFeatMedia.upsert(
    JdcrDBDataMedia(
        uuid = "media-uuid-web",
        fileName = "clip.mp4",
        filePath = "/storage/clip.mp4",
        fileSize = 8_000_000,
        fileSuffix = "mp4",
        mimeType = "video/mp4",
        mediaType = "video",
        sourceFrom = "download",
        platform = JdcrMediaCatalog.Platform.WEB,
        pageUrl = "https://www.example.com/watch/123",
        pageHost = "www.example.com", // 小写 host，自己填或从 URL 解析
        contentId = "123",
        mediaForm = JdcrMediaCatalog.MediaForm.SHORT_VIDEO,
    )
).getOrThrow()
```

### D. 教学 + 写代码 + Kotlin/Android（可重叠）

```kotlin
val id = "media-uuid-code"
JdcrDBFeatMedia.upsert(
    JdcrDBDataMedia(
        uuid = id,
        fileName = "compose.mp4",
        filePath = "/storage/compose.mp4",
        fileSize = 50_000_000,
        fileSuffix = "mp4",
        mimeType = "video/mp4",
        mediaType = "video",
        platform = JdcrMediaCatalog.Platform.BILIBILI,
        privacy = JdcrMediaCatalog.Privacy.PRIVATE,
        mediaForm = JdcrMediaCatalog.MediaForm.TUTORIAL,
        title = "Compose 入门",
    )
).getOrThrow()

JdcrDBFeatMediaTag.replaceNamespaceTags(
    mediaUuid = id,
    namespace = "subject",
    tags = listOf(JdcrMediaCatalog.Subject.CODING),
).getOrThrow()

JdcrDBFeatMediaTag.replaceNamespaceTags(
    mediaUuid = id,
    namespace = "coding_topic",
    tags = listOf(
        JdcrMediaCatalog.CodingTopic.KOTLIN,
        JdcrMediaCatalog.CodingTopic.ANDROID,
        JdcrMediaCatalog.CodingTopic.COMPOSE,
    ),
).getOrThrow()

JdcrDBFeatMediaTag.addTag(
    id,
    "difficulty",
    JdcrMediaCatalog.Difficulty.BEGINNER,
).getOrThrow()
```

### E. 播放 / 收藏 / 评分 / 排除推荐

```kotlin
JdcrDBFeatMedia.updateWatchProgress(uuid, watchProgressMs = 30_000).getOrThrow()
JdcrDBFeatMedia.increasePlayCount(uuid).getOrThrow()
JdcrDBFeatMedia.markFavorite(uuid).getOrThrow()
JdcrDBFeatMedia.updateRating(uuid, userRating = 9.0).getOrThrow()
JdcrDBFeatMedia.setRecommendEnabled(uuid, enabled = false).getOrThrow() // 不想再推
```

### F. 查找与自推荐

```kotlin
// 按形态
JdcrDBFeatMedia.queryByMediaForm(JdcrMediaCatalog.MediaForm.FOOD, limit = 20, offset = 0)

// 按标签：所有“做饭”
JdcrDBFeatMediaTag.queryMediaByTag("topic", JdcrMediaCatalog.Topic.COOKING, 20, 0)

// 按站点
JdcrDBFeatMedia.queryByPageHost("www.example.com", 20, 0)

// 收藏 / 未看完 / 推荐池
JdcrDBFeatMedia.queryFavorites(20, 0)
JdcrDBFeatMedia.queryUnfinished(20, 0)
JdcrDBFeatMedia.queryRecommendPool(20, 0)

// 某条已打标签
JdcrDBFeatMediaTag.queryByMedia(uuid)
```

### G. 睡前自推荐（业务层组合）

```kotlin
val pool = JdcrDBFeatMedia.queryRecommendPool(100, 0).getOrThrow()
val beforeSleepIds = JdcrDBFeatMediaTag
    .queryMediaUuidByTag("watch_scene", JdcrMediaCatalog.WatchScene.BEFORE_SLEEP, 500, 0)
    .getOrThrow()
    .toSet()

val candidates = pool.filter { it.uuid in beforeSleepIds }
// 再按 mood/duration/rating 本地过滤即可
```

---

## 2. 单选字段

### 2.1 Privacy → `privacy`

| key | 显示名 |
|-----|--------|
| `public` | 公开 |
| `private` | 隐私 |

### 2.2 Platform → `platform`

普通网站：`platform=web`，站点写 `page_host`。

| key | 显示名 |
|-----|--------|
| `douyin` | 抖音 |
| `kuaishou` | 快手 |
| `bilibili` | B站 |
| `youtube` | YouTube |
| `xiaohongshu` | 小红书 |
| `weibo` | 微博 |
| `wechat_channels` | 视频号 |
| `xigua` | 西瓜视频 |
| `tiktok` | TikTok |
| `instagram` | Instagram |
| `twitter` | X/Twitter |
| `facebook` | Facebook |
| `reddit` | Reddit |
| `iqiyi` | 爱奇艺 |
| `youku` | 优酷 |
| `tencent_video` | 腾讯视频 |
| `netflix` | Netflix |
| `web` | 普通网站 |
| `local` | 本地导入 |
| `other` | 其他 |

### 2.3 MediaForm → `media_form`

| key | 显示名 |
|-----|--------|
| `movie` | 电影 |
| `tv` | 剧集 |
| `micro_drama` | 短剧 |
| `short_video` | 短视频 |
| `music` | 音乐 |
| `mv` | MV |
| `tutorial` | 教学 |
| `science` | 科普 |
| `comedy` | 搞笑 |
| `documentary` | 纪录片 |
| `anime` | 动漫 |
| `comic` | 漫画/条漫 |
| `live_clip` | 直播切片 |
| `vlog` | Vlog |
| `news` | 资讯 |
| `sports` | 体育 |
| `game` | 游戏 |
| `food` | 美食 |
| `life` | 生活 |
| `review` | 测评 |
| `unboxing` | 开箱 |
| `interview` | 访谈 |
| `podcast` | 播客 |
| `audiobook` | 有声书/听书 |
| `compilation` | 混剪/合集 |
| `ad` | 广告/种草 |
| `other` | 其他 |

---

## 3. 多选标签（`media_tag`）

### 3.1 `content_style` — ContentStyle

| key | 显示名 |
|-----|--------|
| `talking_head` | 口播 |
| `story_act` | 剧情演绎 |
| `screen_record` | 录屏 |
| `hands_on` | 实操演示 |
| `timelapse` | 延时/快剪 |
| `slideshow` | 图文翻页 |
| `dubbing` | 配音/解说 |
| `subtitle_only` | 纯字幕 |
| `reaction` | Reaction |
| `duet` | 合拍/二创 |
| `live_replay` | 直播回放 |
| `cgi` | 特效/CG |
| `stop_motion` | 定格动画 |

### 3.2 `topic` — Topic

| key | 显示名 |
|-----|--------|
| `cooking` | 做饭/家常菜 |
| `baking` | 烘焙 |
| `drink` | 饮品/咖啡/茶 |
| `restaurant` | 探店 |
| `food_review` | 美食测评 |
| `beauty` | 美妆 |
| `fashion` | 穿搭 |
| `skincare` | 护肤 |
| `hair` | 发型 |
| `nail` | 美甲 |
| `fitness` | 健身 |
| `yoga` | 瑜伽 |
| `dance` | 舞蹈 |
| `travel` | 旅行 |
| `outdoor` | 户外 |
| `camping` | 露营 |
| `pet` | 宠物 |
| `cat` | 猫 |
| `dog` | 狗 |
| `bird` | 鸟 |
| `fish_pet` | 观赏鱼 |
| `reptile` | 爬宠 |
| `baby` | 萌娃 |
| `parenting` | 育儿 |
| `home` | 家居收纳 |
| `renovation` | 装修 |
| `gardening` | 园艺 |
| `diy` | 手工DIY |
| `handcraft` | 手作 |
| `photography` | 摄影 |
| `video_edit` | 剪辑 |
| `car` | 汽车 |
| `motorcycle` | 摩托 |
| `ev` | 新能源车 |
| `digital` | 数码 |
| `phone` | 手机 |
| `pc` | 电脑 |
| `camera_gear` | 摄影器材 |
| `drone` | 无人机 |
| `asmr` | ASMR |
| `magic` | 魔术 |
| `skill` | 技巧/生活妙招 |
| `career` | 职场 |
| `side_hustle` | 副业 |
| `investment` | 理财投资 |
| `crypto` | 加密货币 |
| `law` | 法律 |
| `medical` | 医疗健康 |
| `psychology` | 心理 |
| `relationship` | 情感 |
| `wedding` | 婚礼 |
| `divorce` | 婚姻/离婚 |
| `agriculture` | 三农/种植 |
| `fishing` | 钓鱼 |
| `hunting` | 狩猎 |
| `military` | 军事 |
| `history` | 历史 |
| `culture` | 文化 |
| `religion` | 宗教 |
| `philosophy` | 哲学 |
| `astrology` | 星座/玄学 |
| `art` | 艺术 |
| `calligraphy` | 书法 |
| `painting` | 绘画 |
| `music_performance` | 演出 |
| `instrument` | 乐器 |
| `singing` | 唱歌 |
| `street` | 街头 |
| `city` | 城市 |
| `nature` | 自然风光 |
| `weather` | 天气 |
| `disaster` | 灾害 |
| `social` | 社会 |
| `hot_event` | 热点事件 |
| `celebrity` | 明星 |
| `variety` | 综艺 |
| `cross_talk` | 相声 |
| `sketch` | 小品 |
| `opera` | 戏曲 |
| `guofeng` | 国风 |
| `hanfu` | 汉服 |
| `cosplay` | Cosplay |
| `anime_culture` | 二次元 |
| `film_review` | 影评 |
| `book_review` | 书评 |
| `reading` | 阅读 |
| `writing` | 写作 |
| `poetry` | 诗词 |
| `board_game` | 桌游 |
| `chess` | 国际象棋 |
| `go_game` | 围棋 |
| `mahjong` | 麻将 |
| `poker` | 扑克 |
| `collectible` | 收藏 |
| `lego` | 乐高 |
| `model` | 模型 |
| `shopping` | 购物 |
| `second_hand` | 二手 |
| `real_estate` | 房产 |
| `immigration` | 移民 |
| `study_abroad` | 留学 |
| `aviation` | 航空 |
| `train` | 铁路 |
| `ship` | 船舶 |
| `architecture` | 建筑 |
| `interior` | 室内设计 |
| `ghost_story` | 鬼故事 |
| `mystery_case` | 案件/谜案 |
| `survival_skill` | 生存技能 |
| `emergency` | 急救/应急 |
| `other` | 其他主题 |

### 3.3 `food_topic` — FoodTopic

| key | 显示名 |
|-----|--------|
| `chinese` | 中餐 |
| `sichuan` | 川菜 |
| `cantonese` | 粤菜 |
| `western` | 西餐 |
| `japanese` | 日料 |
| `korean` | 韩餐 |
| `southeast_asian` | 东南亚菜 |
| `hotpot` | 火锅 |
| `bbq` | 烧烤 |
| `street_food` | 小吃/街头美食 |
| `noodle` | 面食 |
| `rice` | 米饭料理 |
| `dumpling` | 饺/包子/点心 |
| `seafood` | 海鲜 |
| `vegetarian` | 素食 |
| `vegan` | 纯素 |
| `dessert` | 甜品 |
| `breakfast` | 早餐 |
| `meal_prep` | 备餐/便当 |
| `air_fryer` | 空气炸锅 |
| `camp_cooking` | 户外做饭 |
| `wine` | 葡萄酒 |
| `cocktail` | 鸡尾酒 |
| `coffee` | 咖啡 |
| `tea` | 茶 |
| `other` | 其他美食 |

### 3.4 `music_type` — MusicType

| key | 显示名 |
|-----|--------|
| `instrumental` | 纯音乐 |
| `song` | 歌曲 |
| `cover` | 翻唱 |
| `live` | 现场 |
| `ost` | 影视原声 |
| `game_ost` | 游戏原声 |
| `dj` | DJ/电音 |
| `rap` | 说唱 |
| `folk` | 民谣 |
| `classical` | 古典 |
| `pop` | 流行 |
| `rock` | 摇滚 |
| `jazz` | 爵士 |
| `blues` | 布鲁斯 |
| `metal` | 金属 |
| `rnb` | R&B |
| `country` | 乡村 |
| `chinese_style` | 中国风 |
| `opera_music` | 戏曲音乐 |
| `children` | 儿歌 |
| `lullaby` | 催眠/助眠 |
| `podcast_audio` | 播客音频 |

### 3.5 `subject` — Subject

| key | 显示名 |
|-----|--------|
| `math` | 数学 |
| `english` | 英语 |
| `chinese` | 语文 |
| `physics` | 物理 |
| `chemistry` | 化学 |
| `biology` | 生物 |
| `history` | 历史 |
| `geography` | 地理 |
| `politics` | 政治 |
| `coding` | 写代码 |
| `design` | 设计 |
| `finance` | 财经 |
| `exam` | 考试备考 |
| `language` | 外语学习 |
| `philosophy` | 哲学 |
| `medicine` | 医学 |
| `nursing` | 护理 |
| `law_class` | 法学 |
| `psychology_class` | 心理学 |
| `architecture` | 建筑学 |
| `electronics` | 电子/单片机 |
| `machining` | 机械加工 |
| `print_3d` | 3D打印 |
| `photo_class` | 摄影课 |
| `video_class` | 剪辑课 |
| `ai_tools` | AI工具课 |
| `product` | 产品/项目管理 |
| `marketing` | 运营/营销 |
| `cooking_class` | 烹饪课 |
| `music_class` | 音乐课 |
| `sport_class` | 体育课 |
| `driving` | 驾考 |
| `other_study` | 其他学习 |

### 3.6 `coding_topic` — CodingTopic

| key | 显示名 |
|-----|--------|
| `kotlin` | Kotlin |
| `java` | Java |
| `android` | Android |
| `compose` | Compose |
| `kmp` | KMP |
| `jetpack` | Jetpack |
| `gradle` | Gradle |
| `flutter` | Flutter |
| `swift` | Swift |
| `ios` | iOS |
| `python` | Python |
| `js_ts` | JS/TS |
| `react` | React |
| `vue` | Vue |
| `web_frontend` | 前端 |
| `backend` | 后端 |
| `spring` | Spring |
| `go` | Go |
| `rust` | Rust |
| `cpp` | C/C++ |
| `csharp` | C# |
| `php` | PHP |
| `ruby` | Ruby |
| `database` | 数据库 |
| `redis` | Redis |
| `graphql` | GraphQL |
| `ai_ml` | AI/机器学习 |
| `llm_app` | 大模型应用 |
| `prompt` | Prompt工程 |
| `devops` | 运维/DevOps |
| `docker` | Docker |
| `k8s` | K8s |
| `algorithm` | 算法 |
| `architecture` | 架构 |
| `security` | 安全 |
| `testing` | 测试 |
| `tooling` | 工具链 |
| `linux` | Linux |
| `network` | 网络 |

### 3.7 `science_topic` — ScienceTopic

| key | 显示名 |
|-----|--------|
| `daily_life` | 日常生活 |
| `astronomy` | 天文学 |
| `physics` | 物理学 |
| `chemistry` | 化学 |
| `biology` | 生物 |
| `genetics` | 遗传/基因 |
| `neuro` | 神经科学 |
| `earth` | 地球/地理 |
| `geology` | 地质 |
| `meteorology` | 气象 |
| `tech` | 科技 |
| `ai_explain` | AI科普 |
| `history_science` | 科学史 |
| `health` | 健康医疗 |
| `psychology` | 心理 |
| `math` | 数学科普 |
| `environment` | 环境 |
| `ocean` | 海洋 |
| `space` | 航天 |
| `archaeology` | 考古 |
| `paleontology` | 古生物 |
| `materials` | 材料 |
| `nuclear` | 核科学 |
| `quantum` | 量子 |

### 3.8 `mood_topic` — MoodTopic

| key | 显示名 |
|-----|--------|
| `funny` | 幽默搞笑 |
| `healing` | 治愈 |
| `scary` | 惊悚吓人 |
| `emotional` | 感人 |
| `relax` | 放松 |
| `motivational` | 励志 |
| `cringe` | 沙雕/整活 |
| `sweet` | 甜宠 |
| `dark` | 黑暗向 |
| `wholesome` | 正能量 |
| `satisfying` | 解压/爽感 |
| `nostalgic` | 怀旧 |
| `romantic` | 浪漫 |
| `absurd` | 荒诞 |
| `informative` | 干货 |
| `suspense` | 悬疑感 |
| `angry` | 愤怒/吐槽 |
| `tearjerker` | 催泪 |

### 3.9 `movie_genre` — MovieGenre

| key | 显示名 |
|-----|--------|
| `action` | 动作 |
| `comedy` | 喜剧 |
| `romance` | 爱情 |
| `drama` | 剧情 |
| `scifi` | 科幻 |
| `fantasy` | 奇幻 |
| `horror` | 恐怖 |
| `thriller` | 惊悚 |
| `crime` | 犯罪 |
| `war` | 战争 |
| `adventure` | 冒险 |
| `animation` | 动画 |
| `documentary` | 纪录 |
| `mystery` | 悬疑 |
| `family` | 家庭 |
| `music_film` | 音乐片 |
| `wuxia` | 武侠 |
| `martial_arts` | 功夫 |
| `historical` | 历史 |
| `biography` | 传记 |
| `western` | 西部 |
| `musical` | 歌舞 |
| `spoof` | 恶搞/伪纪录片 |
| `short_film` | 短片 |
| `idol` | 偶像剧 |
| `period` | 年代/古装 |
| `legal` | 律政 |
| `medical_drama` | 医疗剧 |
| `campus` | 校园 |

### 3.10 `country` — Country

| key | 显示名 |
|-----|--------|
| `cn` | 中国大陆 |
| `hk` | 中国香港 |
| `tw` | 中国台湾 |
| `mo` | 中国澳门 |
| `us` | 美国 |
| `jp` | 日本 |
| `kr` | 韩国 |
| `uk` | 英国 |
| `fr` | 法国 |
| `de` | 德国 |
| `it` | 意大利 |
| `es` | 西班牙 |
| `ru` | 俄罗斯 |
| `in` | 印度 |
| `th` | 泰国 |
| `vn` | 越南 |
| `sg` | 新加坡 |
| `my` | 马来西亚 |
| `id` | 印尼 |
| `ph` | 菲律宾 |
| `au` | 澳大利亚 |
| `ca` | 加拿大 |
| `br` | 巴西 |
| `mx` | 墨西哥 |
| `other_region` | 其他地区 |

### 3.11 `language` — Language

| key | 显示名 |
|-----|--------|
| `zh` | 中文 |
| `en` | 英语 |
| `ja` | 日语 |
| `ko` | 韩语 |
| `fr` | 法语 |
| `de` | 德语 |
| `es` | 西班牙语 |
| `ru` | 俄语 |
| `th` | 泰语 |
| `vi` | 越南语 |
| `other` | 其他语言 |

### 3.12 `sport_topic` — SportTopic

| key | 显示名 |
|-----|--------|
| `football` | 足球 |
| `basketball` | 篮球 |
| `volleyball` | 排球 |
| `table_tennis` | 乒乓球 |
| `badminton` | 羽毛球 |
| `tennis` | 网球 |
| `swimming` | 游泳 |
| `running` | 跑步 |
| `cycling` | 骑行 |
| `hiking` | 徒步 |
| `climbing` | 攀岩 |
| `skiing` | 滑雪 |
| `skating` | 滑冰 |
| `diving` | 潜水 |
| `surfing` | 冲浪 |
| `golf` | 高尔夫 |
| `billiards` | 台球 |
| `gym` | 力量训练 |
| `combat` | 格斗 |
| `boxing` | 拳击 |
| `wrestling` | 摔跤 |
| `weightlifting` | 举重 |
| `archery` | 射箭 |
| `f1` | F1/赛车 |
| `e_sports` | 电竞 |
| `other` | 其他运动 |

### 3.13 `game_topic` — GameTopic

| key | 显示名 |
|-----|--------|
| `mobile` | 手游 |
| `pc` | 端游 |
| `console` | 主机 |
| `moba` | MOBA |
| `fps` | 射击 |
| `rpg` | RPG |
| `survival` | 生存 |
| `sandbox` | 沙盒 |
| `gacha` | 抽卡 |
| `card` | 卡牌 |
| `strategy` | 策略 |
| `racing` | 竞速 |
| `sports_game` | 体育游戏 |
| `horror_game` | 恐怖游戏 |
| `simulation` | 模拟经营 |
| `mmo` | MMO |
| `indie` | 独立游戏 |
| `gameplay` | 实况 |
| `guide` | 攻略 |
| `speedrun` | 速通 |
| `other` | 其他游戏 |

### 3.14 `watch_scene` — WatchScene

| key | 显示名 |
|-----|--------|
| `commute` | 通勤 |
| `before_sleep` | 睡前 |
| `workout` | 健身时 |
| `meal` | 吃饭时 |
| `slack` | 摸鱼 |
| `focus_study` | 专注学习 |
| `background` | 挂着听/看 |
| `weekend` | 周末沉浸 |
| `quick_break` | 碎片休息 |
| `deep_watch` | 认真看完 |
| `share_with_family` | 跟家人一起 |
| `alone` | 独自看 |

### 3.15 `difficulty` — Difficulty

| key | 显示名 |
|-----|--------|
| `beginner` | 入门 |
| `intermediate` | 进阶 |
| `advanced` | 高级 |
| `expert` | 专家 |

### 3.16 `pace` — Pace

| key | 显示名 |
|-----|--------|
| `fast` | 快节奏 |
| `slow` | 慢节奏 |
| `dense` | 干货密集 |
| `light` | 轻松水 |
| `story` | 故事向 |
| `listening` | 适合听 |

### 3.17 `audience` — Audience

| key | 显示名 |
|-----|--------|
| `kids` | 儿童 |
| `teen` | 青少年 |
| `general` | 全年龄 |
| `adult` | 成人向 |
| `professional` | 专业从业者 |

---

## 4. 规模

- 单选：49
- 多选标签：425
- 多选维度：17

增删选项只改 `JdcrMediaCatalog.kt`，再同步本文档。

旧字段 `category` / `tag_root` / `tag_main` / `tag_sub` 已从表中移除，请只用 `media_form` + `media_tag`。
