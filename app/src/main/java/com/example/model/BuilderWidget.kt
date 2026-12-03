package com.example.model

import java.util.UUID

enum class WidgetType(
    val id: String,
    val titleUz: String,
    val shortLabel: String
) {
    HEADER("header", "Sarlavha (TextView)", "Sarlavha"),
    TEXT("text", "Matn bloki (Text)", "Matn"),
    BUTTON("button", "Tugma (Button)", "Tugma"),
    INPUT("input", "Kiritish maydoni (EditText)", "Kiritish"),
    CARD("card", "Karta (CardView)", "Karta"),
    IMAGE_CARD("image_card", "Rasm / Banner (ImageView)", "Rasm"),
    LIST_ITEM("list_item", "Ro'yxat qatori (ListView)", "Ro'yxat"),
    DYNAMIC_LIST("dynamic_list", "Dinamik ro'yxat (To-Do / Savat)", "Dinamik ro'yxat"),
    SWITCH("switch", "Kalit (Switch)", "Kalit"),
    SLIDER("slider", "Slayder (SeekBar)", "Slayder"),
    PROGRESS("progress", "Yuklanish chizig'i (ProgressBar)", "Progress"),
    DIVIDER("divider", "Ajratgich chiziq", "Chiziq"),
    WEB_EMBED("web_embed", "Veb ko'rinish (WebView)", "WebView");

    companion object {
        fun fromId(id: String): WidgetType =
            entries.firstOrNull { it.id == id } ?: TEXT
    }
}

enum class ButtonAction(
    val id: String,
    val labelUz: String
) {
    TOAST("toast", "Xabar (Toast)"),
    ALERT("alert", "Oyna (Dialog)"),
    NAVIGATE_SCREEN("navigate_screen", "Sahifaga o'tish"),
    ADD_TO_LIST("add_to_list", "Ro'yxatga qo'shish"),
    COUNTER_INC("counter_inc", "Hisoblagich (+1)"),
    CALCULATE("calculate", "Hisoblash (Formula)"),
    OPEN_URL("open_url", "Sayt ochish (URL)"),
    SHARE_TEXT("share_text", "Ulashish (Share)"),
    VIBRATE("vibrate", "Vibratsiya"),
    RESET_INPUTS("reset_inputs", "Maydonlarni tozalash");

    companion object {
        fun fromId(id: String): ButtonAction =
            entries.firstOrNull { it.id == id } ?: TOAST
    }
}

data class BuilderWidget(
    val id: String = UUID.randomUUID().toString().take(8),
    val type: WidgetType,
    val text: String,
    val secondaryText: String = "",
    val action: ButtonAction = ButtonAction.TOAST,
    val actionValue: String = "Tugma bosildi!",
    val targetScreenId: String = "",
    val imageUrl: String = "",
    val bgColorHex: String = "#4F7CFF",
    val textColorHex: String = "#FFFFFF",
    val fontSizeSp: Int = 16,
    val cornerRadiusDp: Int = 14,
    val fullWidth: Boolean = true,
    val checkedDefault: Boolean = false
)

data class AppScreen(
    val id: String = UUID.randomUUID().toString().take(8),
    val title: String,
    val widgets: List<BuilderWidget>
)

enum class AppBlueprint(
    val id: String,
    val titleUz: String,
    val subtitleUz: String
) {
    BLANK("blank", "Erkin konstruktor", "O'zingiz xohlagan ilovani noldan yig'ing"),
    TODO_NOTES("todo", "Vazifalar / Eslatmalar", "Kiritish, dinamik ro'yxat va saqlash bilan"),
    SHOP_STORE("shop", "Do'kon / Katalog", "Mahsulotlar, savat va ko'p sahifali menyu"),
    CALCULATOR("calc", "Kalkulyator", "Matematik ifodalarni hisoblovchi ilova"),
    QUIZ_GAME("quiz", "Viktorina / O'yin", "Ball to'plash, savollar va reyting"),
    CHAT_UI("chat", "Messenjer / Chat", "Xabar yuborish va jonli suhbat oynasi")
}

object DefaultProjectTemplates {
    fun starterScreens(appName: String, blueprint: AppBlueprint = AppBlueprint.BLANK): List<AppScreen> {
        return when (blueprint) {
            AppBlueprint.BLANK -> listOf(
                AppScreen(
                    id = "scr_home",
                    title = "Bosh sahifa",
                    widgets = starterWidgets(appName)
                ),
                AppScreen(
                    id = "scr_about",
                    title = "Ma'lumot",
                    widgets = listOf(
                        BuilderWidget(
                            id = "w_ab_1",
                            type = WidgetType.HEADER,
                            text = "Ilova haqida",
                            secondaryText = "$appName — AppForge Studio orqali yaratilgan",
                            bgColorHex = "#EEF3FF",
                            textColorHex = "#101726",
                            fontSizeSp = 20
                        ),
                        BuilderWidget(
                            id = "w_ab_2",
                            type = WidgetType.BUTTON,
                            text = "Bosh sahifaga qaytish",
                            action = ButtonAction.NAVIGATE_SCREEN,
                            targetScreenId = "scr_home",
                            bgColorHex = "#4F7CFF",
                            textColorHex = "#FFFFFF"
                        )
                    )
                )
            )
            AppBlueprint.TODO_NOTES -> listOf(
                AppScreen(
                    id = "scr_home",
                    title = "Vazifalar",
                    widgets = listOf(
                        BuilderWidget(
                            id = "w_td_1",
                            type = WidgetType.HEADER,
                            text = appName,
                            secondaryText = "Kunlik vazifalar va eslatmalar",
                            bgColorHex = "#EEF3FF",
                            textColorHex = "#101726",
                            fontSizeSp = 22
                        ),
                        BuilderWidget(
                            id = "w_td_2",
                            type = WidgetType.INPUT,
                            text = "Yangi vazifa yozing...",
                            secondaryText = "Vazifa nomi",
                            bgColorHex = "#FFFFFF",
                            textColorHex = "#101726"
                        ),
                        BuilderWidget(
                            id = "w_td_3",
                            type = WidgetType.BUTTON,
                            text = "+ Ro'yxatga qo'shish",
                            action = ButtonAction.ADD_TO_LIST,
                            actionValue = "Vazifa qo'shildi!",
                            bgColorHex = "#00B894",
                            textColorHex = "#FFFFFF"
                        ),
                        BuilderWidget(
                            id = "w_td_4",
                            type = WidgetType.DYNAMIC_LIST,
                            text = "Mening vazifalarim",
                            secondaryText = "Belgilanishi va o'chirilishi mumkin (xotirada saqlanadi)",
                            bgColorHex = "#FFFFFF",
                            textColorHex = "#101726"
                        )
                    )
                )
            )
            AppBlueprint.SHOP_STORE -> listOf(
                AppScreen(
                    id = "scr_home",
                    title = "Katalog",
                    widgets = listOf(
                        BuilderWidget(
                            id = "w_sh_1",
                            type = WidgetType.IMAGE_CARD,
                            text = "$appName — Yangi Kolleksiya",
                            secondaryText = "Chegirmalar 30% gacha!",
                            bgColorHex = "#4F7CFF",
                            textColorHex = "#FFFFFF"
                        ),
                        BuilderWidget(
                            id = "w_sh_2",
                            type = WidgetType.LIST_ITEM,
                            text = "Smart Soat Pro",
                            secondaryText = "450 000 so'm • Mavjud",
                            bgColorHex = "#FFFFFF",
                            textColorHex = "#101726"
                        ),
                        BuilderWidget(
                            id = "w_sh_3",
                            type = WidgetType.LIST_ITEM,
                            text = "Simsiz Quloqchin",
                            secondaryText = "290 000 so'm • Top mahsulot",
                            bgColorHex = "#FFFFFF",
                            textColorHex = "#101726"
                        ),
                        BuilderWidget(
                            id = "w_sh_4",
                            type = WidgetType.BUTTON,
                            text = "Savatga o'tish",
                            action = ButtonAction.NAVIGATE_SCREEN,
                            targetScreenId = "scr_cart",
                            bgColorHex = "#4F7CFF",
                            textColorHex = "#FFFFFF"
                        )
                    )
                ),
                AppScreen(
                    id = "scr_cart",
                    title = "Savat",
                    widgets = listOf(
                        BuilderWidget(
                            id = "w_sc_1",
                            type = WidgetType.HEADER,
                            text = "Buyurtmalar savati",
                            secondaryText = "Mahsulot nomini yozib buyurtma bering",
                            bgColorHex = "#EEF3FF",
                            textColorHex = "#101726"
                        ),
                        BuilderWidget(
                            id = "w_sc_2",
                            type = WidgetType.INPUT,
                            text = "Mahsulot nomi...",
                            secondaryText = "Buyurtma"
                        ),
                        BuilderWidget(
                            id = "w_sc_3",
                            type = WidgetType.BUTTON,
                            text = "Savatga qo'shish",
                            action = ButtonAction.ADD_TO_LIST,
                            actionValue = "Savatga qo'shildi!",
                            bgColorHex = "#00B894",
                            textColorHex = "#FFFFFF"
                        ),
                        BuilderWidget(
                            id = "w_sc_4",
                            type = WidgetType.DYNAMIC_LIST,
                            text = "Tanlangan mahsulotlar",
                            secondaryText = "Buyurtma ro'yxati"
                        ),
                        BuilderWidget(
                            id = "w_sc_5",
                            type = WidgetType.BUTTON,
                            text = "Buyurtmani tasdiqlash",
                            action = ButtonAction.ALERT,
                            actionValue = "Buyurtmangiz qabul qilindi! Operator tez orada bog'lanadi.",
                            bgColorHex = "#4F7CFF",
                            textColorHex = "#FFFFFF"
                        )
                    )
                )
            )
            AppBlueprint.CALCULATOR -> listOf(
                AppScreen(
                    id = "scr_home",
                    title = "Kalkulyator",
                    widgets = listOf(
                        BuilderWidget(
                            id = "w_cl_1",
                            type = WidgetType.HEADER,
                            text = appName,
                            secondaryText = "Ifoda yozing: masalan (25 + 15) * 2",
                            bgColorHex = "#101726",
                            textColorHex = "#FFFFFF"
                        ),
                        BuilderWidget(
                            id = "w_cl_2",
                            type = WidgetType.INPUT,
                            text = "120 * 5 + 40",
                            secondaryText = "Matematik ifoda"
                        ),
                        BuilderWidget(
                            id = "w_cl_3",
                            type = WidgetType.BUTTON,
                            text = "Hisoblash (=)",
                            action = ButtonAction.CALCULATE,
                            actionValue = "Natija",
                            bgColorHex = "#4F7CFF",
                            textColorHex = "#FFFFFF"
                        ),
                        BuilderWidget(
                            id = "w_cl_4",
                            type = WidgetType.BUTTON,
                            text = "Tozalash (C)",
                            action = ButtonAction.RESET_INPUTS,
                            bgColorHex = "#FF7B54",
                            textColorHex = "#FFFFFF"
                        )
                    )
                )
            )
            AppBlueprint.QUIZ_GAME -> listOf(
                AppScreen(
                    id = "scr_home",
                    title = "O'yin",
                    widgets = listOf(
                        BuilderWidget(
                            id = "w_qz_1",
                            type = WidgetType.IMAGE_CARD,
                            text = "$appName — Viktorina",
                            secondaryText = "Tezlik va bilim sinovi!",
                            bgColorHex = "#8B5CF6",
                            textColorHex = "#FFFFFF"
                        ),
                        BuilderWidget(
                            id = "w_qz_2",
                            type = WidgetType.CARD,
                            text = "Savol #1",
                            secondaryText = "O'zbekiston poytaxti qaysi shahar?",
                            bgColorHex = "#FFFFFF",
                            textColorHex = "#101726"
                        ),
                        BuilderWidget(
                            id = "w_qz_3",
                            type = WidgetType.BUTTON,
                            text = "Toshkent (To'g'ri +1)",
                            action = ButtonAction.COUNTER_INC,
                            actionValue = "Barakalla! Ball",
                            bgColorHex = "#00B894",
                            textColorHex = "#FFFFFF"
                        ),
                        BuilderWidget(
                            id = "w_qz_4",
                            type = WidgetType.BUTTON,
                            text = "Samarqand",
                            action = ButtonAction.VIBRATE,
                            actionValue = "Yana urinib ko'ring!",
                            bgColorHex = "#FF7B54",
                            textColorHex = "#FFFFFF"
                        )
                    )
                )
            )
            AppBlueprint.CHAT_UI -> listOf(
                AppScreen(
                    id = "scr_home",
                    title = "Chat",
                    widgets = listOf(
                        BuilderWidget(
                            id = "w_ch_1",
                            type = WidgetType.HEADER,
                            text = appName,
                            secondaryText = "Onlayn • Suhbat xonasi",
                            bgColorHex = "#EEF3FF",
                            textColorHex = "#101726"
                        ),
                        BuilderWidget(
                            id = "w_ch_2",
                            type = WidgetType.DYNAMIC_LIST,
                            text = "Xabarlar tarixi",
                            secondaryText = "Pastdan xabar yozing"
                        ),
                        BuilderWidget(
                            id = "w_ch_3",
                            type = WidgetType.INPUT,
                            text = "Xabar yozing...",
                            secondaryText = "Matn"
                        ),
                        BuilderWidget(
                            id = "w_ch_4",
                            type = WidgetType.BUTTON,
                            text = "Yuborish",
                            action = ButtonAction.ADD_TO_LIST,
                            actionValue = "Xabar yuborildi",
                            bgColorHex = "#4F7CFF",
                            textColorHex = "#FFFFFF"
                        )
                    )
                )
            )
        }
    }

    fun starterWidgets(appName: String): List<BuilderWidget> = listOf(
        BuilderWidget(
            id = "w_hdr_1",
            type = WidgetType.HEADER,
            text = appName,
            secondaryText = "Xush kelibsiz! Hohlagan ilovangizni yarating",
            bgColorHex = "#EEF3FF",
            textColorHex = "#101726",
            fontSizeSp = 22
        ),
        BuilderWidget(
            id = "w_crd_1",
            type = WidgetType.CARD,
            text = "Tezkor boshqaruv paneli",
            secondaryText = "Sahifalar qo'shing, tugma va dinamik ro'yxatlarni sozlang.",
            bgColorHex = "#FFFFFF",
            textColorHex = "#101726",
            fontSizeSp = 15
        ),
        BuilderWidget(
            id = "w_inp_1",
            type = WidgetType.INPUT,
            text = "Matn kiriting...",
            secondaryText = "Ma'lumot",
            bgColorHex = "#FFFFFF",
            textColorHex = "#101726",
            fontSizeSp = 15
        ),
        BuilderWidget(
            id = "w_btn_1",
            type = WidgetType.BUTTON,
            text = "Hisoblagich: 0",
            action = ButtonAction.COUNTER_INC,
            actionValue = "Hisoblagich yangilandi",
            bgColorHex = "#4F7CFF",
            textColorHex = "#FFFFFF",
            fontSizeSp = 16,
            cornerRadiusDp = 14
        ),
        BuilderWidget(
            id = "w_btn_2",
            type = WidgetType.BUTTON,
            text = "Ma'lumot sahifasiga o'tish",
            action = ButtonAction.NAVIGATE_SCREEN,
            targetScreenId = "scr_about",
            bgColorHex = "#00B894",
            textColorHex = "#FFFFFF",
            fontSizeSp = 15,
            cornerRadiusDp = 14
        )
    )

    fun starterHtml(
        appName: String,
        packageName: String,
        platform: TargetPlatform,
        blueprint: AppBlueprint = AppBlueprint.BLANK
    ): String = when (blueprint) {
        AppBlueprint.CALCULATOR -> """
<!DOCTYPE html>
<html lang="uz">
<head>
  <meta charset="UTF-8" /><meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>$appName</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; font-family: -apple-system, sans-serif; }
    body { background: #0f172a; color: #fff; min-height: 100vh; display: flex; flex-direction: column; justify-content: flex-end; padding: 18px; }
    .disp { font-size: 42px; text-align: right; padding: 20px 10px; font-weight: 700; word-break: break-all; }
    .grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 10px; }
    button { border: none; border-radius: 18px; padding: 18px; font-size: 20px; font-weight: 600; background: #1e293b; color: #fff; cursor: pointer; }
    .op { background: #4f7cff; } .eq { background: #00d4aa; color: #0b0f17; grid-column: span 2; } .clr { background: #ef4444; }
  </style>
</head>
<body>
  <div id="d" class="disp">0</div>
  <div class="grid">
    <button class="clr" onclick="clr()">C</button><button onclick="add('(')">(</button><button onclick="add(')')">)</button><button class="op" onclick="add('/')">/</button>
    <button onclick="add('7')">7</button><button onclick="add('8')">8</button><button onclick="add('9')">9</button><button class="op" onclick="add('*')">*</button>
    <button onclick="add('4')">4</button><button onclick="add('5')">5</button><button onclick="add('6')">6</button><button class="op" onclick="add('-')">-</button>
    <button onclick="add('1')">1</button><button onclick="add('2')">2</button><button onclick="add('3')">3</button><button class="op" onclick="add('+')">+</button>
    <button onclick="add('0')">0</button><button onclick="add('.')">.</button><button class="eq" onclick="calc()">=</button>
  </div>
  <script>
    let exp = '';
    function add(v){ exp += v; document.getElementById('d').textContent = exp; }
    function clr(){ exp = ''; document.getElementById('d').textContent = '0'; }
    function calc(){ try { exp = String(Function('return (' + exp + ')')()); document.getElementById('d').textContent = exp; } catch(e){ document.getElementById('d').textContent = 'Xato'; exp=''; } }
  </script>
</body>
</html>
        """.trimIndent()
        else -> """
<!DOCTYPE html>
<html lang="uz">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>$appName</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; }
    body { background: #0f172a; color: #f8fafc; min-height: 100vh; padding: 20px; }
    .hero { background: linear-gradient(135deg, #4f7cff, #00d4aa); border-radius: 20px; padding: 22px; margin-bottom: 18px; color: #fff; box-shadow: 0 12px 30px rgba(79,124,255,0.28); }
    .badge { display: inline-block; background: rgba(255,255,255,0.2); padding: 4px 10px; border-radius: 999px; font-size: 12px; margin-bottom: 10px; }
    .hero h1 { font-size: 24px; margin-bottom: 6px; }
    .hero p { font-size: 14px; opacity: 0.92; }
    .card { background: #1e293b; border: 1px solid #334155; border-radius: 16px; padding: 16px; margin-bottom: 14px; }
    .card h3 { font-size: 16px; margin-bottom: 8px; color: #e2e8f0; }
    .btn { width: 100%; border: none; border-radius: 14px; padding: 14px; font-size: 15px; font-weight: 600; cursor: pointer; background: #4f7cff; color: #fff; margin-top: 8px; transition: transform .12s ease; }
    .btn:active { transform: scale(0.98); }
    .btn-mint { background: #00d4aa; color: #0b0f17; }
    .count { font-size: 28px; font-weight: 700; color: #00d4aa; margin: 6px 0; }
  </style>
</head>
<body>
  <div class="hero">
    <span class="badge">${platform.displayName} (${platform.extension})</span>
    <h1>$appName</h1>
    <p>$packageName</p>
  </div>
  <div class="card">
    <h3>Interaktiv Hisoblagich</h3>
    <div id="counter" class="count">0</div>
    <button class="btn" onclick="inc()">+1 Qo'shish</button>
    <button class="btn btn-mint" onclick="sayHello()">Sinov xabari</button>
  </div>
  <script>
    let n = 0;
    function inc() {
      n++;
      document.getElementById('counter').innerText = n;
    }
    function sayHello() {
      if (window.AppForgeNative) {
        window.AppForgeNative.showToast('$appName tayyor va ishlamoqda!');
      } else {
        alert('$appName tayyor va ishlamoqda!');
      }
    }
  </script>
</body>
</html>
        """.trimIndent()
    }
}
