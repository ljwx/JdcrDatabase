package com.jdcr.jdcrdatabase.media

/**
 * 媒体分类可控词表。
 *
 * 使用约定：
 * - 已知 App：platform 用 [Platform] 常量
 * - 普通网站：platform = [Platform.WEB]，具体站点写 page_host（小写 host）
 * - 内容形态：media_form 单选 [MediaForm]
 * - 可重叠细分：写入 media_tag，namespace + tag 必须来自本词表
 *
 * App 选项列表请直接用各对象的 all / multiSelectNamespaces，勿自由输入。
 */
object JdcrMediaCatalog {

    data class Option(
        val key: String,
        val label: String,
    )

    object Privacy {
        const val NAMESPACE = "privacy"
        const val PUBLIC = "public"
        const val PRIVATE = "private"

        val all = listOf(
            Option(PUBLIC, "公开"),
            Option(PRIVATE, "隐私"),
        )
    }

    object Platform {
        const val DOUYIN = "douyin"
        const val KUAISHOU = "kuaishou"
        const val BILIBILI = "bilibili"
        const val YOUTUBE = "youtube"
        const val XIAOHONGSHU = "xiaohongshu"
        const val WEIBO = "weibo"
        const val WECHAT_CHANNELS = "wechat_channels"
        const val XIGUA = "xigua"
        const val TIKTOK = "tiktok"
        const val INSTAGRAM = "instagram"
        const val TWITTER = "twitter"
        const val FACEBOOK = "facebook"
        const val REDDIT = "reddit"
        const val IQIYI = "iqiyi"
        const val YOUKU = "youku"
        const val TENCENT_VIDEO = "tencent_video"
        const val NETFLIX = "netflix"
        const val WEB = "web"
        const val LOCAL = "local"
        const val OTHER = "other"

        val all = listOf(
            Option(DOUYIN, "抖音"),
            Option(KUAISHOU, "快手"),
            Option(BILIBILI, "B站"),
            Option(YOUTUBE, "YouTube"),
            Option(XIAOHONGSHU, "小红书"),
            Option(WEIBO, "微博"),
            Option(WECHAT_CHANNELS, "视频号"),
            Option(XIGUA, "西瓜视频"),
            Option(TIKTOK, "TikTok"),
            Option(INSTAGRAM, "Instagram"),
            Option(TWITTER, "X/Twitter"),
            Option(FACEBOOK, "Facebook"),
            Option(REDDIT, "Reddit"),
            Option(IQIYI, "爱奇艺"),
            Option(YOUKU, "优酷"),
            Option(TENCENT_VIDEO, "腾讯视频"),
            Option(NETFLIX, "Netflix"),
            Option(WEB, "普通网站"),
            Option(LOCAL, "本地导入"),
            Option(OTHER, "其他"),
        )
    }

    /** 内容形态，media_list.media_form 单选 */
    object MediaForm {
        const val MOVIE = "movie"
        const val TV = "tv"
        const val MICRO_DRAMA = "micro_drama"
        const val SHORT_VIDEO = "short_video"
        const val MUSIC = "music"
        const val MV = "mv"
        const val TUTORIAL = "tutorial"
        const val SCIENCE = "science"
        const val COMEDY = "comedy"
        const val DOCUMENTARY = "documentary"
        const val ANIME = "anime"
        const val COMIC = "comic"
        const val LIVE_CLIP = "live_clip"
        const val VLOG = "vlog"
        const val NEWS = "news"
        const val SPORTS = "sports"
        const val GAME = "game"
        const val FOOD = "food"
        const val LIFE = "life"
        const val REVIEW = "review"
        const val UNBOXING = "unboxing"
        const val INTERVIEW = "interview"
        const val PODCAST = "podcast"
        const val AUDIOBOOK = "audiobook"
        const val COMPILATION = "compilation"
        const val AD = "ad"
        const val OTHER = "other"

        val all = listOf(
            Option(MOVIE, "电影"),
            Option(TV, "剧集"),
            Option(MICRO_DRAMA, "短剧"),
            Option(SHORT_VIDEO, "短视频"),
            Option(MUSIC, "音乐"),
            Option(MV, "MV"),
            Option(TUTORIAL, "教学"),
            Option(SCIENCE, "科普"),
            Option(COMEDY, "搞笑"),
            Option(DOCUMENTARY, "纪录片"),
            Option(ANIME, "动漫"),
            Option(COMIC, "漫画/条漫"),
            Option(LIVE_CLIP, "直播切片"),
            Option(VLOG, "Vlog"),
            Option(NEWS, "资讯"),
            Option(SPORTS, "体育"),
            Option(GAME, "游戏"),
            Option(FOOD, "美食"),
            Option(LIFE, "生活"),
            Option(REVIEW, "测评"),
            Option(UNBOXING, "开箱"),
            Option(INTERVIEW, "访谈"),
            Option(PODCAST, "播客"),
            Option(AUDIOBOOK, "有声书/听书"),
            Option(COMPILATION, "混剪/合集"),
            Option(AD, "广告/种草"),
            Option(OTHER, "其他"),
        )
    }

    /** 内容呈现方式，可与形态重叠 */
    object ContentStyle {
        const val NAMESPACE = "content_style"

        const val TALKING_HEAD = "talking_head"
        const val STORY_ACT = "story_act"
        const val SCREEN_RECORD = "screen_record"
        const val HANDS_ON = "hands_on"
        const val TIMELAPSE = "timelapse"
        const val SLIDESHOW = "slideshow"
        const val DUBBING = "dubbing"
        const val SUBTITLE_ONLY = "subtitle_only"
        const val REACTION = "reaction"
        const val DUET = "duet"
        const val LIVE_REPLAY = "live_replay"
        const val CGI = "cgi"
        const val STOP_MOTION = "stop_motion"

        val all = listOf(
            Option(TALKING_HEAD, "口播"),
            Option(STORY_ACT, "剧情演绎"),
            Option(SCREEN_RECORD, "录屏"),
            Option(HANDS_ON, "实操演示"),
            Option(TIMELAPSE, "延时/快剪"),
            Option(SLIDESHOW, "图文翻页"),
            Option(DUBBING, "配音/解说"),
            Option(SUBTITLE_ONLY, "纯字幕"),
            Option(REACTION, "Reaction"),
            Option(DUET, "合拍/二创"),
            Option(LIVE_REPLAY, "直播回放"),
            Option(CGI, "特效/CG"),
            Option(STOP_MOTION, "定格动画"),
        )
    }

    /** 生活/兴趣主题，可多选 */
    object Topic {
        const val NAMESPACE = "topic"

        const val COOKING = "cooking"
        const val BAKING = "baking"
        const val DRINK = "drink"
        const val RESTAURANT = "restaurant"
        const val FOOD_REVIEW = "food_review"
        const val BEAUTY = "beauty"
        const val FASHION = "fashion"
        const val SKINCARE = "skincare"
        const val HAIR = "hair"
        const val NAIL = "nail"
        const val FITNESS = "fitness"
        const val YOGA = "yoga"
        const val DANCE = "dance"
        const val TRAVEL = "travel"
        const val OUTDOOR = "outdoor"
        const val CAMPING = "camping"
        const val PET = "pet"
        const val CAT = "cat"
        const val DOG = "dog"
        const val BIRD = "bird"
        const val FISH_PET = "fish_pet"
        const val REPTILE = "reptile"
        const val BABY = "baby"
        const val PARENTING = "parenting"
        const val HOME = "home"
        const val RENOVATION = "renovation"
        const val GARDENING = "gardening"
        const val DIY = "diy"
        const val HANDCRAFT = "handcraft"
        const val PHOTOGRAPHY = "photography"
        const val VIDEO_EDIT = "video_edit"
        const val CAR = "car"
        const val MOTORCYCLE = "motorcycle"
        const val EV = "ev"
        const val DIGITAL = "digital"
        const val PHONE = "phone"
        const val PC = "pc"
        const val CAMERA_GEAR = "camera_gear"
        const val DRONE = "drone"
        const val ASMR = "asmr"
        const val MAGIC = "magic"
        const val SKILL = "skill"
        const val CAREER = "career"
        const val SIDE_HUSTLE = "side_hustle"
        const val INVESTMENT = "investment"
        const val CRYPTO = "crypto"
        const val LAW = "law"
        const val MEDICAL = "medical"
        const val PSYCHOLOGY = "psychology"
        const val RELATIONSHIP = "relationship"
        const val WEDDING = "wedding"
        const val DIVORCE = "divorce"
        const val AGRICULTURE = "agriculture"
        const val FISHING = "fishing"
        const val HUNTING = "hunting"
        const val MILITARY = "military"
        const val HISTORY = "history"
        const val CULTURE = "culture"
        const val RELIGION = "religion"
        const val PHILOSOPHY = "philosophy"
        const val ASTROLOGY = "astrology"
        const val ART = "art"
        const val CALLIGRAPHY = "calligraphy"
        const val PAINTING = "painting"
        const val MUSIC_PERF = "music_performance"
        const val INSTRUMENT = "instrument"
        const val SINGING = "singing"
        const val STREET = "street"
        const val CITY = "city"
        const val NATURE = "nature"
        const val WEATHER = "weather"
        const val DISASTER = "disaster"
        const val SOCIAL = "social"
        const val HOT_EVENT = "hot_event"
        const val CELEBRITY = "celebrity"
        const val VARIETY = "variety"
        const val CROSS_TALK = "cross_talk"
        const val SKETCH = "sketch"
        const val OPERA = "opera"
        const val GUOFENG = "guofeng"
        const val HANFU = "hanfu"
        const val COSPLAY = "cosplay"
        const val ANIME_CULTURE = "anime_culture"
        const val FILM_REVIEW = "film_review"
        const val BOOK_REVIEW = "book_review"
        const val READING = "reading"
        const val WRITING = "writing"
        const val POETRY = "poetry"
        const val BOARD_GAME = "board_game"
        const val CHESS = "chess"
        const val GO_GAME = "go_game"
        const val MAHJONG = "mahjong"
        const val POKER = "poker"
        const val COLLECTIBLE = "collectible"
        const val LEGO = "lego"
        const val MODEL = "model"
        const val SHOPPING = "shopping"
        const val SECOND_HAND = "second_hand"
        const val REAL_ESTATE = "real_estate"
        const val IMMIGRATION = "immigration"
        const val STUDY_ABROAD = "study_abroad"
        const val AVIATION = "aviation"
        const val TRAIN = "train"
        const val SHIP = "ship"
        const val ARCHITECTURE = "architecture"
        const val INTERIOR = "interior"
        const val GHOST_STORY = "ghost_story"
        const val MYSTERY_CASE = "mystery_case"
        const val SURVIVAL_SKILL = "survival_skill"
        const val EMERGENCY = "emergency"
        const val OTHER = "other"

        val all = listOf(
            Option(COOKING, "做饭/家常菜"),
            Option(BAKING, "烘焙"),
            Option(DRINK, "饮品/咖啡/茶"),
            Option(RESTAURANT, "探店"),
            Option(FOOD_REVIEW, "美食测评"),
            Option(BEAUTY, "美妆"),
            Option(FASHION, "穿搭"),
            Option(SKINCARE, "护肤"),
            Option(HAIR, "发型"),
            Option(NAIL, "美甲"),
            Option(FITNESS, "健身"),
            Option(YOGA, "瑜伽"),
            Option(DANCE, "舞蹈"),
            Option(TRAVEL, "旅行"),
            Option(OUTDOOR, "户外"),
            Option(CAMPING, "露营"),
            Option(PET, "宠物"),
            Option(CAT, "猫"),
            Option(DOG, "狗"),
            Option(BIRD, "鸟"),
            Option(FISH_PET, "观赏鱼"),
            Option(REPTILE, "爬宠"),
            Option(BABY, "萌娃"),
            Option(PARENTING, "育儿"),
            Option(HOME, "家居收纳"),
            Option(RENOVATION, "装修"),
            Option(GARDENING, "园艺"),
            Option(DIY, "手工DIY"),
            Option(HANDCRAFT, "手作"),
            Option(PHOTOGRAPHY, "摄影"),
            Option(VIDEO_EDIT, "剪辑"),
            Option(CAR, "汽车"),
            Option(MOTORCYCLE, "摩托"),
            Option(EV, "新能源车"),
            Option(DIGITAL, "数码"),
            Option(PHONE, "手机"),
            Option(PC, "电脑"),
            Option(CAMERA_GEAR, "摄影器材"),
            Option(DRONE, "无人机"),
            Option(ASMR, "ASMR"),
            Option(MAGIC, "魔术"),
            Option(SKILL, "技巧/生活妙招"),
            Option(CAREER, "职场"),
            Option(SIDE_HUSTLE, "副业"),
            Option(INVESTMENT, "理财投资"),
            Option(CRYPTO, "加密货币"),
            Option(LAW, "法律"),
            Option(MEDICAL, "医疗健康"),
            Option(PSYCHOLOGY, "心理"),
            Option(RELATIONSHIP, "情感"),
            Option(WEDDING, "婚礼"),
            Option(DIVORCE, "婚姻/离婚"),
            Option(AGRICULTURE, "三农/种植"),
            Option(FISHING, "钓鱼"),
            Option(HUNTING, "狩猎"),
            Option(MILITARY, "军事"),
            Option(HISTORY, "历史"),
            Option(CULTURE, "文化"),
            Option(RELIGION, "宗教"),
            Option(PHILOSOPHY, "哲学"),
            Option(ASTROLOGY, "星座/玄学"),
            Option(ART, "艺术"),
            Option(CALLIGRAPHY, "书法"),
            Option(PAINTING, "绘画"),
            Option(MUSIC_PERF, "演出"),
            Option(INSTRUMENT, "乐器"),
            Option(SINGING, "唱歌"),
            Option(STREET, "街头"),
            Option(CITY, "城市"),
            Option(NATURE, "自然风光"),
            Option(WEATHER, "天气"),
            Option(DISASTER, "灾害"),
            Option(SOCIAL, "社会"),
            Option(HOT_EVENT, "热点事件"),
            Option(CELEBRITY, "明星"),
            Option(VARIETY, "综艺"),
            Option(CROSS_TALK, "相声"),
            Option(SKETCH, "小品"),
            Option(OPERA, "戏曲"),
            Option(GUOFENG, "国风"),
            Option(HANFU, "汉服"),
            Option(COSPLAY, "Cosplay"),
            Option(ANIME_CULTURE, "二次元"),
            Option(FILM_REVIEW, "影评"),
            Option(BOOK_REVIEW, "书评"),
            Option(READING, "阅读"),
            Option(WRITING, "写作"),
            Option(POETRY, "诗词"),
            Option(BOARD_GAME, "桌游"),
            Option(CHESS, "国际象棋"),
            Option(GO_GAME, "围棋"),
            Option(MAHJONG, "麻将"),
            Option(POKER, "扑克"),
            Option(COLLECTIBLE, "收藏"),
            Option(LEGO, "乐高"),
            Option(MODEL, "模型"),
            Option(SHOPPING, "购物"),
            Option(SECOND_HAND, "二手"),
            Option(REAL_ESTATE, "房产"),
            Option(IMMIGRATION, "移民"),
            Option(STUDY_ABROAD, "留学"),
            Option(AVIATION, "航空"),
            Option(TRAIN, "铁路"),
            Option(SHIP, "船舶"),
            Option(ARCHITECTURE, "建筑"),
            Option(INTERIOR, "室内设计"),
            Option(GHOST_STORY, "鬼故事"),
            Option(MYSTERY_CASE, "案件/谜案"),
            Option(SURVIVAL_SKILL, "生存技能"),
            Option(EMERGENCY, "急救/应急"),
            Option(OTHER, "其他主题"),
        )
    }

    /** 美食细分，可与 topic.cooking 叠加 */
    object FoodTopic {
        const val NAMESPACE = "food_topic"

        const val CHINESE = "chinese"
        const val SICHUAN = "sichuan"
        const val CANTONESE = "cantonese"
        const val WESTERN = "western"
        const val JAPANESE = "japanese"
        const val KOREAN = "korean"
        const val SOUTHEAST_ASIAN = "southeast_asian"
        const val HOTPOT = "hotpot"
        const val BBQ = "bbq"
        const val STREET_FOOD = "street_food"
        const val NOODLE = "noodle"
        const val RICE = "rice"
        const val DUMPLING = "dumpling"
        const val SEAFOOD = "seafood"
        const val VEGETARIAN = "vegetarian"
        const val VEGAN = "vegan"
        const val DESSERT = "dessert"
        const val BREAKFAST = "breakfast"
        const val MEAL_PREP = "meal_prep"
        const val AIR_FRYER = "air_fryer"
        const val CAMP_COOKING = "camp_cooking"
        const val WINE = "wine"
        const val COCKTAIL = "cocktail"
        const val COFFEE = "coffee"
        const val TEA = "tea"
        const val OTHER = "other"

        val all = listOf(
            Option(CHINESE, "中餐"),
            Option(SICHUAN, "川菜"),
            Option(CANTONESE, "粤菜"),
            Option(WESTERN, "西餐"),
            Option(JAPANESE, "日料"),
            Option(KOREAN, "韩餐"),
            Option(SOUTHEAST_ASIAN, "东南亚菜"),
            Option(HOTPOT, "火锅"),
            Option(BBQ, "烧烤"),
            Option(STREET_FOOD, "小吃/街头美食"),
            Option(NOODLE, "面食"),
            Option(RICE, "米饭料理"),
            Option(DUMPLING, "饺/包子/点心"),
            Option(SEAFOOD, "海鲜"),
            Option(VEGETARIAN, "素食"),
            Option(VEGAN, "纯素"),
            Option(DESSERT, "甜品"),
            Option(BREAKFAST, "早餐"),
            Option(MEAL_PREP, "备餐/便当"),
            Option(AIR_FRYER, "空气炸锅"),
            Option(CAMP_COOKING, "户外做饭"),
            Option(WINE, "葡萄酒"),
            Option(COCKTAIL, "鸡尾酒"),
            Option(COFFEE, "咖啡"),
            Option(TEA, "茶"),
            Option(OTHER, "其他美食"),
        )
    }

    object MusicType {
        const val NAMESPACE = "music_type"

        const val INSTRUMENTAL = "instrumental"
        const val SONG = "song"
        const val COVER = "cover"
        const val LIVE = "live"
        const val OST = "ost"
        const val GAME_OST = "game_ost"
        const val DJ = "dj"
        const val RAP = "rap"
        const val FOLK = "folk"
        const val CLASSICAL = "classical"
        const val POP = "pop"
        const val ROCK = "rock"
        const val JAZZ = "jazz"
        const val BLUES = "blues"
        const val METAL = "metal"
        const val RNB = "rnb"
        const val COUNTRY = "country"
        const val CHINESE_STYLE = "chinese_style"
        const val OPERA_MUSIC = "opera_music"
        const val CHILDREN = "children"
        const val LULLABY = "lullaby"
        const val PODCAST_AUDIO = "podcast_audio"

        val all = listOf(
            Option(INSTRUMENTAL, "纯音乐"),
            Option(SONG, "歌曲"),
            Option(COVER, "翻唱"),
            Option(LIVE, "现场"),
            Option(OST, "影视原声"),
            Option(GAME_OST, "游戏原声"),
            Option(DJ, "DJ/电音"),
            Option(RAP, "说唱"),
            Option(FOLK, "民谣"),
            Option(CLASSICAL, "古典"),
            Option(POP, "流行"),
            Option(ROCK, "摇滚"),
            Option(JAZZ, "爵士"),
            Option(BLUES, "布鲁斯"),
            Option(METAL, "金属"),
            Option(RNB, "R&B"),
            Option(COUNTRY, "乡村"),
            Option(CHINESE_STYLE, "中国风"),
            Option(OPERA_MUSIC, "戏曲音乐"),
            Option(CHILDREN, "儿歌"),
            Option(LULLABY, "催眠/助眠"),
            Option(PODCAST_AUDIO, "播客音频"),
        )
    }

    object Subject {
        const val NAMESPACE = "subject"

        const val MATH = "math"
        const val ENGLISH = "english"
        const val CHINESE = "chinese"
        const val PHYSICS = "physics"
        const val CHEMISTRY = "chemistry"
        const val BIOLOGY = "biology"
        const val HISTORY = "history"
        const val GEOGRAPHY = "geography"
        const val POLITICS = "politics"
        const val CODING = "coding"
        const val DESIGN = "design"
        const val FINANCE = "finance"
        const val EXAM = "exam"
        const val LANGUAGE = "language"
        const val PHILOSOPHY = "philosophy"
        const val MEDICINE = "medicine"
        const val NURSING = "nursing"
        const val LAW_CLASS = "law_class"
        const val PSYCHOLOGY_CLASS = "psychology_class"
        const val ARCHITECTURE = "architecture"
        const val ELECTRONICS = "electronics"
        const val MACHINING = "machining"
        const val PRINT_3D = "print_3d"
        const val PHOTO_CLASS = "photo_class"
        const val VIDEO_CLASS = "video_class"
        const val AI_TOOLS = "ai_tools"
        const val PRODUCT = "product"
        const val MARKETING = "marketing"
        const val COOKING_CLASS = "cooking_class"
        const val MUSIC_CLASS = "music_class"
        const val SPORT_CLASS = "sport_class"
        const val DRIVING = "driving"
        const val OTHER_STUDY = "other_study"

        val all = listOf(
            Option(MATH, "数学"),
            Option(ENGLISH, "英语"),
            Option(CHINESE, "语文"),
            Option(PHYSICS, "物理"),
            Option(CHEMISTRY, "化学"),
            Option(BIOLOGY, "生物"),
            Option(HISTORY, "历史"),
            Option(GEOGRAPHY, "地理"),
            Option(POLITICS, "政治"),
            Option(CODING, "写代码"),
            Option(DESIGN, "设计"),
            Option(FINANCE, "财经"),
            Option(EXAM, "考试备考"),
            Option(LANGUAGE, "外语学习"),
            Option(PHILOSOPHY, "哲学"),
            Option(MEDICINE, "医学"),
            Option(NURSING, "护理"),
            Option(LAW_CLASS, "法学"),
            Option(PSYCHOLOGY_CLASS, "心理学"),
            Option(ARCHITECTURE, "建筑学"),
            Option(ELECTRONICS, "电子/单片机"),
            Option(MACHINING, "机械加工"),
            Option(PRINT_3D, "3D打印"),
            Option(PHOTO_CLASS, "摄影课"),
            Option(VIDEO_CLASS, "剪辑课"),
            Option(AI_TOOLS, "AI工具课"),
            Option(PRODUCT, "产品/项目管理"),
            Option(MARKETING, "运营/营销"),
            Option(COOKING_CLASS, "烹饪课"),
            Option(MUSIC_CLASS, "音乐课"),
            Option(SPORT_CLASS, "体育课"),
            Option(DRIVING, "驾考"),
            Option(OTHER_STUDY, "其他学习"),
        )
    }

    object CodingTopic {
        const val NAMESPACE = "coding_topic"

        const val KOTLIN = "kotlin"
        const val JAVA = "java"
        const val ANDROID = "android"
        const val COMPOSE = "compose"
        const val KMP = "kmp"
        const val JETPACK = "jetpack"
        const val GRADLE = "gradle"
        const val FLUTTER = "flutter"
        const val SWIFT = "swift"
        const val IOS = "ios"
        const val PYTHON = "python"
        const val JS_TS = "js_ts"
        const val REACT = "react"
        const val VUE = "vue"
        const val WEB_FRONTEND = "web_frontend"
        const val BACKEND = "backend"
        const val SPRING = "spring"
        const val GO_LANG = "go"
        const val RUST = "rust"
        const val CPP = "cpp"
        const val CSHARP = "csharp"
        const val PHP = "php"
        const val RUBY = "ruby"
        const val DATABASE = "database"
        const val REDIS = "redis"
        const val GRAPHQL = "graphql"
        const val AI_ML = "ai_ml"
        const val LLM_APP = "llm_app"
        const val PROMPT = "prompt"
        const val DEVOPS = "devops"
        const val DOCKER = "docker"
        const val K8S = "k8s"
        const val ALGORITHM = "algorithm"
        const val ARCHITECTURE = "architecture"
        const val SECURITY = "security"
        const val TESTING = "testing"
        const val TOOLING = "tooling"
        const val LINUX = "linux"
        const val NETWORK = "network"

        val all = listOf(
            Option(KOTLIN, "Kotlin"),
            Option(JAVA, "Java"),
            Option(ANDROID, "Android"),
            Option(COMPOSE, "Compose"),
            Option(KMP, "KMP"),
            Option(JETPACK, "Jetpack"),
            Option(GRADLE, "Gradle"),
            Option(FLUTTER, "Flutter"),
            Option(SWIFT, "Swift"),
            Option(IOS, "iOS"),
            Option(PYTHON, "Python"),
            Option(JS_TS, "JS/TS"),
            Option(REACT, "React"),
            Option(VUE, "Vue"),
            Option(WEB_FRONTEND, "前端"),
            Option(BACKEND, "后端"),
            Option(SPRING, "Spring"),
            Option(GO_LANG, "Go"),
            Option(RUST, "Rust"),
            Option(CPP, "C/C++"),
            Option(CSHARP, "C#"),
            Option(PHP, "PHP"),
            Option(RUBY, "Ruby"),
            Option(DATABASE, "数据库"),
            Option(REDIS, "Redis"),
            Option(GRAPHQL, "GraphQL"),
            Option(AI_ML, "AI/机器学习"),
            Option(LLM_APP, "大模型应用"),
            Option(PROMPT, "Prompt工程"),
            Option(DEVOPS, "运维/DevOps"),
            Option(DOCKER, "Docker"),
            Option(K8S, "K8s"),
            Option(ALGORITHM, "算法"),
            Option(ARCHITECTURE, "架构"),
            Option(SECURITY, "安全"),
            Option(TESTING, "测试"),
            Option(TOOLING, "工具链"),
            Option(LINUX, "Linux"),
            Option(NETWORK, "网络"),
        )
    }

    object ScienceTopic {
        const val NAMESPACE = "science_topic"

        const val DAILY_LIFE = "daily_life"
        const val ASTRONOMY = "astronomy"
        const val PHYSICS = "physics"
        const val CHEMISTRY = "chemistry"
        const val BIOLOGY = "biology"
        const val GENETICS = "genetics"
        const val NEURO = "neuro"
        const val EARTH = "earth"
        const val GEOLOGY = "geology"
        const val METEOROLOGY = "meteorology"
        const val TECH = "tech"
        const val AI_EXPLAIN = "ai_explain"
        const val HISTORY_SCIENCE = "history_science"
        const val HEALTH = "health"
        const val PSYCHOLOGY = "psychology"
        const val MATH = "math"
        const val ENVIRONMENT = "environment"
        const val OCEAN = "ocean"
        const val SPACE = "space"
        const val ARCHAEOLOGY = "archaeology"
        const val PALEONTOLOGY = "paleontology"
        const val MATERIALS = "materials"
        const val NUCLEAR = "nuclear"
        const val QUANTUM = "quantum"

        val all = listOf(
            Option(DAILY_LIFE, "日常生活"),
            Option(ASTRONOMY, "天文学"),
            Option(PHYSICS, "物理学"),
            Option(CHEMISTRY, "化学"),
            Option(BIOLOGY, "生物"),
            Option(GENETICS, "遗传/基因"),
            Option(NEURO, "神经科学"),
            Option(EARTH, "地球/地理"),
            Option(GEOLOGY, "地质"),
            Option(METEOROLOGY, "气象"),
            Option(TECH, "科技"),
            Option(AI_EXPLAIN, "AI科普"),
            Option(HISTORY_SCIENCE, "科学史"),
            Option(HEALTH, "健康医疗"),
            Option(PSYCHOLOGY, "心理"),
            Option(MATH, "数学科普"),
            Option(ENVIRONMENT, "环境"),
            Option(OCEAN, "海洋"),
            Option(SPACE, "航天"),
            Option(ARCHAEOLOGY, "考古"),
            Option(PALEONTOLOGY, "古生物"),
            Option(MATERIALS, "材料"),
            Option(NUCLEAR, "核科学"),
            Option(QUANTUM, "量子"),
        )
    }

    object MoodTopic {
        const val NAMESPACE = "mood_topic"

        const val FUNNY = "funny"
        const val HEALING = "healing"
        const val SCARY = "scary"
        const val EMOTIONAL = "emotional"
        const val RELAX = "relax"
        const val MOTIVATIONAL = "motivational"
        const val CRINGE = "cringe"
        const val SWEET = "sweet"
        const val DARK = "dark"
        const val WHOLESOME = "wholesome"
        const val SATISFYING = "satisfying"
        const val NOSTALGIC = "nostalgic"
        const val ROMANTIC = "romantic"
        const val ABSURD = "absurd"
        const val INFORMATIVE = "informative"
        const val SUSPENSE = "suspense"
        const val ANGRY = "angry"
        const val TEARJERKER = "tearjerker"

        val all = listOf(
            Option(FUNNY, "幽默搞笑"),
            Option(HEALING, "治愈"),
            Option(SCARY, "惊悚吓人"),
            Option(EMOTIONAL, "感人"),
            Option(RELAX, "放松"),
            Option(MOTIVATIONAL, "励志"),
            Option(CRINGE, "沙雕/整活"),
            Option(SWEET, "甜宠"),
            Option(DARK, "黑暗向"),
            Option(WHOLESOME, "正能量"),
            Option(SATISFYING, "解压/爽感"),
            Option(NOSTALGIC, "怀旧"),
            Option(ROMANTIC, "浪漫"),
            Option(ABSURD, "荒诞"),
            Option(INFORMATIVE, "干货"),
            Option(SUSPENSE, "悬疑感"),
            Option(ANGRY, "愤怒/吐槽"),
            Option(TEARJERKER, "催泪"),
        )
    }

    object MovieGenre {
        const val NAMESPACE = "movie_genre"

        const val ACTION = "action"
        const val COMEDY = "comedy"
        const val ROMANCE = "romance"
        const val DRAMA = "drama"
        const val SCIFI = "scifi"
        const val FANTASY = "fantasy"
        const val HORROR = "horror"
        const val THRILLER = "thriller"
        const val CRIME = "crime"
        const val WAR = "war"
        const val ADVENTURE = "adventure"
        const val ANIMATION = "animation"
        const val DOCUMENTARY = "documentary"
        const val MYSTERY = "mystery"
        const val FAMILY = "family"
        const val MUSIC_FILM = "music_film"
        const val WUXIA = "wuxia"
        const val MARTIAL_ARTS = "martial_arts"
        const val HISTORICAL = "historical"
        const val BIOGRAPHY = "biography"
        const val WESTERN = "western"
        const val MUSICAL = "musical"
        const val SPOOF = "spoof"
        const val SHORT_FILM = "short_film"
        const val IDOL = "idol"
        const val PERIOD = "period"
        const val LEGAL = "legal"
        const val MEDICAL_DRAMA = "medical_drama"
        const val CAMPUS = "campus"

        val all = listOf(
            Option(ACTION, "动作"),
            Option(COMEDY, "喜剧"),
            Option(ROMANCE, "爱情"),
            Option(DRAMA, "剧情"),
            Option(SCIFI, "科幻"),
            Option(FANTASY, "奇幻"),
            Option(HORROR, "恐怖"),
            Option(THRILLER, "惊悚"),
            Option(CRIME, "犯罪"),
            Option(WAR, "战争"),
            Option(ADVENTURE, "冒险"),
            Option(ANIMATION, "动画"),
            Option(DOCUMENTARY, "纪录"),
            Option(MYSTERY, "悬疑"),
            Option(FAMILY, "家庭"),
            Option(MUSIC_FILM, "音乐片"),
            Option(WUXIA, "武侠"),
            Option(MARTIAL_ARTS, "功夫"),
            Option(HISTORICAL, "历史"),
            Option(BIOGRAPHY, "传记"),
            Option(WESTERN, "西部"),
            Option(MUSICAL, "歌舞"),
            Option(SPOOF, "恶搞/伪纪录片"),
            Option(SHORT_FILM, "短片"),
            Option(IDOL, "偶像剧"),
            Option(PERIOD, "年代/古装"),
            Option(LEGAL, "律政"),
            Option(MEDICAL_DRAMA, "医疗剧"),
            Option(CAMPUS, "校园"),
        )
    }

    object Country {
        const val NAMESPACE = "country"

        const val CN = "cn"
        const val HK = "hk"
        const val TW = "tw"
        const val MO = "mo"
        const val US = "us"
        const val JP = "jp"
        const val KR = "kr"
        const val UK = "uk"
        const val FR = "fr"
        const val DE = "de"
        const val IT = "it"
        const val ES = "es"
        const val RU = "ru"
        const val IN = "in"
        const val TH = "th"
        const val VN = "vn"
        const val SG = "sg"
        const val MY = "my"
        const val ID = "id"
        const val PH = "ph"
        const val AU = "au"
        const val CA = "ca"
        const val BR = "br"
        const val MX = "mx"
        const val OTHER_REGION = "other_region"

        val all = listOf(
            Option(CN, "中国大陆"),
            Option(HK, "中国香港"),
            Option(TW, "中国台湾"),
            Option(MO, "中国澳门"),
            Option(US, "美国"),
            Option(JP, "日本"),
            Option(KR, "韩国"),
            Option(UK, "英国"),
            Option(FR, "法国"),
            Option(DE, "德国"),
            Option(IT, "意大利"),
            Option(ES, "西班牙"),
            Option(RU, "俄罗斯"),
            Option(IN, "印度"),
            Option(TH, "泰国"),
            Option(VN, "越南"),
            Option(SG, "新加坡"),
            Option(MY, "马来西亚"),
            Option(ID, "印尼"),
            Option(PH, "菲律宾"),
            Option(AU, "澳大利亚"),
            Option(CA, "加拿大"),
            Option(BR, "巴西"),
            Option(MX, "墨西哥"),
            Option(OTHER_REGION, "其他地区"),
        )
    }

    object Language {
        const val NAMESPACE = "language"

        const val ZH = "zh"
        const val EN = "en"
        const val JA = "ja"
        const val KO = "ko"
        const val FR = "fr"
        const val DE = "de"
        const val ES = "es"
        const val RU = "ru"
        const val TH = "th"
        const val VI = "vi"
        const val OTHER = "other"

        val all = listOf(
            Option(ZH, "中文"),
            Option(EN, "英语"),
            Option(JA, "日语"),
            Option(KO, "韩语"),
            Option(FR, "法语"),
            Option(DE, "德语"),
            Option(ES, "西班牙语"),
            Option(RU, "俄语"),
            Option(TH, "泰语"),
            Option(VI, "越南语"),
            Option(OTHER, "其他语言"),
        )
    }

    object SportTopic {
        const val NAMESPACE = "sport_topic"

        const val FOOTBALL = "football"
        const val BASKETBALL = "basketball"
        const val VOLLEYBALL = "volleyball"
        const val TABLE_TENNIS = "table_tennis"
        const val BADMINTON = "badminton"
        const val TENNIS = "tennis"
        const val SWIMMING = "swimming"
        const val RUNNING = "running"
        const val CYCLING = "cycling"
        const val HIKING = "hiking"
        const val CLIMBING = "climbing"
        const val SKIING = "skiing"
        const val SKATING = "skating"
        const val DIVING = "diving"
        const val SURFING = "surfing"
        const val GOLF = "golf"
        const val BILLIARDS = "billiards"
        const val GYM = "gym"
        const val COMBAT = "combat"
        const val BOXING = "boxing"
        const val WRESTLING = "wrestling"
        const val WEIGHTLIFTING = "weightlifting"
        const val ARCHERY = "archery"
        const val F1 = "f1"
        const val E_SPORTS = "e_sports"
        const val OTHER = "other"

        val all = listOf(
            Option(FOOTBALL, "足球"),
            Option(BASKETBALL, "篮球"),
            Option(VOLLEYBALL, "排球"),
            Option(TABLE_TENNIS, "乒乓球"),
            Option(BADMINTON, "羽毛球"),
            Option(TENNIS, "网球"),
            Option(SWIMMING, "游泳"),
            Option(RUNNING, "跑步"),
            Option(CYCLING, "骑行"),
            Option(HIKING, "徒步"),
            Option(CLIMBING, "攀岩"),
            Option(SKIING, "滑雪"),
            Option(SKATING, "滑冰"),
            Option(DIVING, "潜水"),
            Option(SURFING, "冲浪"),
            Option(GOLF, "高尔夫"),
            Option(BILLIARDS, "台球"),
            Option(GYM, "力量训练"),
            Option(COMBAT, "格斗"),
            Option(BOXING, "拳击"),
            Option(WRESTLING, "摔跤"),
            Option(WEIGHTLIFTING, "举重"),
            Option(ARCHERY, "射箭"),
            Option(F1, "F1/赛车"),
            Option(E_SPORTS, "电竞"),
            Option(OTHER, "其他运动"),
        )
    }

    object GameTopic {
        const val NAMESPACE = "game_topic"

        const val MOBILE = "mobile"
        const val PC = "pc"
        const val CONSOLE = "console"
        const val MOBA = "moba"
        const val FPS = "fps"
        const val RPG = "rpg"
        const val SURVIVAL = "survival"
        const val SANDBOX = "sandbox"
        const val GACHA = "gacha"
        const val CARD = "card"
        const val STRATEGY = "strategy"
        const val RACING = "racing"
        const val SPORTS_GAME = "sports_game"
        const val HORROR_GAME = "horror_game"
        const val SIMULATION = "simulation"
        const val MMO = "mmo"
        const val INDIE = "indie"
        const val GAMEPLAY = "gameplay"
        const val GUIDE = "guide"
        const val SPEEDRUN = "speedrun"
        const val OTHER = "other"

        val all = listOf(
            Option(MOBILE, "手游"),
            Option(PC, "端游"),
            Option(CONSOLE, "主机"),
            Option(MOBA, "MOBA"),
            Option(FPS, "射击"),
            Option(RPG, "RPG"),
            Option(SURVIVAL, "生存"),
            Option(SANDBOX, "沙盒"),
            Option(GACHA, "抽卡"),
            Option(CARD, "卡牌"),
            Option(STRATEGY, "策略"),
            Option(RACING, "竞速"),
            Option(SPORTS_GAME, "体育游戏"),
            Option(HORROR_GAME, "恐怖游戏"),
            Option(SIMULATION, "模拟经营"),
            Option(MMO, "MMO"),
            Option(INDIE, "独立游戏"),
            Option(GAMEPLAY, "实况"),
            Option(GUIDE, "攻略"),
            Option(SPEEDRUN, "速通"),
            Option(OTHER, "其他游戏"),
        )
    }

    /** 自推荐场景：什么时候适合推这条 */
    object WatchScene {
        const val NAMESPACE = "watch_scene"

        const val COMMUTE = "commute"
        const val BEFORE_SLEEP = "before_sleep"
        const val WORKOUT = "workout"
        const val MEAL = "meal"
        const val SLACK = "slack"
        const val FOCUS_STUDY = "focus_study"
        const val BACKGROUND = "background"
        const val WEEKEND = "weekend"
        const val QUICK_BREAK = "quick_break"
        const val DEEP_WATCH = "deep_watch"
        const val SHARE_WITH_FAMILY = "share_with_family"
        const val ALONE = "alone"

        val all = listOf(
            Option(COMMUTE, "通勤"),
            Option(BEFORE_SLEEP, "睡前"),
            Option(WORKOUT, "健身时"),
            Option(MEAL, "吃饭时"),
            Option(SLACK, "摸鱼"),
            Option(FOCUS_STUDY, "专注学习"),
            Option(BACKGROUND, "挂着听/看"),
            Option(WEEKEND, "周末沉浸"),
            Option(QUICK_BREAK, "碎片休息"),
            Option(DEEP_WATCH, "认真看完"),
            Option(SHARE_WITH_FAMILY, "跟家人一起"),
            Option(ALONE, "独自看"),
        )
    }

    /** 教学/干货难度，自推荐时可按能力匹配 */
    object Difficulty {
        const val NAMESPACE = "difficulty"

        const val BEGINNER = "beginner"
        const val INTERMEDIATE = "intermediate"
        const val ADVANCED = "advanced"
        const val EXPERT = "expert"

        val all = listOf(
            Option(BEGINNER, "入门"),
            Option(INTERMEDIATE, "进阶"),
            Option(ADVANCED, "高级"),
            Option(EXPERT, "专家"),
        )
    }

    /** 节奏/信息密度，影响“现在想看什么” */
    object Pace {
        const val NAMESPACE = "pace"

        const val FAST = "fast"
        const val SLOW = "slow"
        const val DENSE = "dense"
        const val LIGHT = "light"
        const val STORY = "story"
        const val LISTENING = "listening"

        val all = listOf(
            Option(FAST, "快节奏"),
            Option(SLOW, "慢节奏"),
            Option(DENSE, "干货密集"),
            Option(LIGHT, "轻松水"),
            Option(STORY, "故事向"),
            Option(LISTENING, "适合听"),
        )
    }

    object Audience {
        const val NAMESPACE = "audience"

        const val KIDS = "kids"
        const val TEEN = "teen"
        const val GENERAL = "general"
        const val ADULT = "adult"
        const val PROFESSIONAL = "professional"

        val all = listOf(
            Option(KIDS, "儿童"),
            Option(TEEN, "青少年"),
            Option(GENERAL, "全年龄"),
            Option(ADULT, "成人向"),
            Option(PROFESSIONAL, "专业从业者"),
        )
    }

    /** UI 展示用：全部可多选维度 */
    val multiSelectNamespaces: Map<String, List<Option>> = mapOf(
        ContentStyle.NAMESPACE to ContentStyle.all,
        Topic.NAMESPACE to Topic.all,
        FoodTopic.NAMESPACE to FoodTopic.all,
        MusicType.NAMESPACE to MusicType.all,
        Subject.NAMESPACE to Subject.all,
        CodingTopic.NAMESPACE to CodingTopic.all,
        ScienceTopic.NAMESPACE to ScienceTopic.all,
        MoodTopic.NAMESPACE to MoodTopic.all,
        MovieGenre.NAMESPACE to MovieGenre.all,
        Country.NAMESPACE to Country.all,
        Language.NAMESPACE to Language.all,
        SportTopic.NAMESPACE to SportTopic.all,
        GameTopic.NAMESPACE to GameTopic.all,
        WatchScene.NAMESPACE to WatchScene.all,
        Difficulty.NAMESPACE to Difficulty.all,
        Pace.NAMESPACE to Pace.all,
        Audience.NAMESPACE to Audience.all,
    )

    fun optionsOf(namespace: String): List<Option> =
        multiSelectNamespaces[namespace].orEmpty()

    fun contains(namespace: String, tag: String): Boolean =
        optionsOf(namespace).any { it.key == tag }
}
