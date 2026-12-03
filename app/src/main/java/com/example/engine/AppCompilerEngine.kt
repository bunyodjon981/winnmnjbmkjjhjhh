package com.example.engine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.example.data.AppProjectEntity
import com.example.data.ProjectJsonCodec
import com.example.model.AppPermissionsCatalog
import com.example.model.AppScreen
import com.example.model.BuilderWidget
import com.example.model.TargetPlatform
import com.example.model.WidgetType
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.ByteArrayOutputStream
import java.io.File

object AppCompilerEngine {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val mapAdapter = moshi.adapter<Map<String, Any>>(Map::class.java)
    private val listAdapter = moshi.adapter<List<String>>(List::class.java)

    fun loadIconAsBase64(iconPath: String?): String? {
        if (iconPath.isNullOrBlank()) return null
        val file = File(iconPath)
        if (!file.exists()) return null
        return runCatching {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return null
            val scaled = Bitmap.createScaledBitmap(bitmap, 160, 160, true)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.PNG, 90, baos)
            Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    fun compileToExecutableHtml(project: AppProjectEntity, iconBase64: String?): String {
        val platform = TargetPlatform.fromId(project.targetPlatform)
        val enabledPermissions = ProjectJsonCodec.decodePermissions(project.permissionsJson)
        val metaScript = buildMetaScript(project, platform, enabledPermissions)

        if (project.activeMode.equals("HTML", ignoreCase = true) && project.htmlCode.isNotBlank()) {
            val raw = project.htmlCode.trim()
            return if (raw.contains("<html", ignoreCase = true)) {
                when {
                    raw.contains("</head>", ignoreCase = true) ->
                        raw.replace("</head>", "$metaScript\n</head>", ignoreCase = true)
                    raw.contains("</body>", ignoreCase = true) ->
                        raw.replace("</body>", "$metaScript\n</body>", ignoreCase = true)
                    else -> "$raw\n$metaScript"
                }
            } else {
                """
                <!DOCTYPE html>
                <html lang="uz">
                <head>
                  <meta charset="UTF-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                  <title>${escapeHtml(project.name)}</title>
                  $metaScript
                  <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; margin: 0; padding: 16px; background: #ffffff; color: #111827; }
                  </style>
                </head>
                <body>
                  $raw
                </body>
                </html>
                """.trimIndent()
            }
        }

        val screens = ProjectJsonCodec.decodeScreens(project.widgetsJson)
        return compileScreensToHtml(project, platform, screens, iconBase64, metaScript)
    }

    private fun buildMetaScript(
        project: AppProjectEntity,
        platform: TargetPlatform,
        enabledPermissions: List<String>
    ): String {
        val permsJson = listAdapter.toJson(enabledPermissions)
        val metaObj = mapAdapter.toJson(
            mapOf(
                "name" to project.name,
                "packageName" to project.packageName,
                "platform" to platform.id,
                "extension" to platform.extension,
                "version" to project.versionName
            )
        )
        return """
            <script>
              window.__APPFORGE_META__ = $metaObj;
              window.__APPFORGE_PERMISSIONS__ = $permsJson;
              window.AppForge = {
                toast: function(msg) {
                  if (window.AppForgeNative && window.AppForgeNative.showToast) {
                    window.AppForgeNative.showToast(String(msg));
                  }
                  var el = document.getElementById('__af_toast__');
                  if (!el) {
                    el = document.createElement('div');
                    el.id = '__af_toast__';
                    el.style.cssText = 'position:fixed;bottom:76px;left:50%;transform:translateX(-50%);background:#111827;color:#fff;padding:10px 18px;border-radius:999px;font-size:13px;font-weight:600;z-index:9999;box-shadow:0 8px 24px rgba(0,0,0,0.3);transition:opacity .2s;max-width:90%;text-align:center;';
                    document.body.appendChild(el);
                  }
                  el.textContent = msg;
                  el.style.opacity = '1';
                  clearTimeout(window.__af_toast_timer__);
                  window.__af_toast_timer__ = setTimeout(function(){ el.style.opacity = '0'; }, 2400);
                },
                vibrate: function(ms) {
                  if (window.AppForgeNative && window.AppForgeNative.vibrate) {
                    window.AppForgeNative.vibrate(ms || 60);
                  } else if (navigator.vibrate) {
                    navigator.vibrate(ms || 60);
                  }
                },
                share: function(text) {
                  if (window.AppForgeNative && window.AppForgeNative.shareText) {
                    window.AppForgeNative.shareText(String(text));
                  } else {
                    window.AppForge.toast('Ulashildi: ' + text);
                  }
                },
                hasPermission: function(permId) {
                  return (window.__APPFORGE_PERMISSIONS__ || []).indexOf(permId) !== -1;
                }
              };
            </script>
        """.trimIndent()
    }

    private fun compileScreensToHtml(
        project: AppProjectEntity,
        platform: TargetPlatform,
        screens: List<AppScreen>,
        iconBase64: String?,
        metaScript: String
    ): String {
        val fontFamily = when (platform) {
            TargetPlatform.ANDROID -> "'Roboto', 'Noto Sans', sans-serif"
            TargetPlatform.IPHONE -> "-apple-system, 'SF Pro Display', 'Helvetica Neue', sans-serif"
            TargetPlatform.WINDOWS -> "'Segoe UI Variable', 'Segoe UI', Tahoma, sans-serif"
        }
        val bgColor = when (platform) {
            TargetPlatform.ANDROID -> "#F7F9FC"
            TargetPlatform.IPHONE -> "#F2F2F7"
            TargetPlatform.WINDOWS -> "#F3F3F3"
        }
        val iconHtml = if (iconBase64 != null) {
            """<img src="data:image/png;base64,$iconBase64" alt="icon" style="width:34px;height:34px;border-radius:9px;object-fit:cover;flex-shrink:0;" />"""
        } else {
            """<div style="width:34px;height:34px;border-radius:9px;background:linear-gradient(135deg,#4F7CFF,#00D4AA);display:flex;align-items:center;justify-content:center;color:#fff;font-weight:700;font-size:16px;flex-shrink:0;">${escapeHtml(project.name.take(1).uppercase())}</div>"""
        }

        val topBarHtml = when (platform) {
            TargetPlatform.ANDROID -> """
                <header class="appbar android-bar">
                  $iconHtml
                  <div>
                    <div class="appbar-title">${escapeHtml(project.name)}</div>
                    <div class="appbar-sub" id="afActiveScreenLabel">${escapeHtml(screens.firstOrNull()?.title ?: project.packageName)}</div>
                  </div>
                </header>
            """.trimIndent()
            TargetPlatform.IPHONE -> """
                <header class="appbar ios-bar">
                  $iconHtml
                  <div class="ios-center">
                    <div class="appbar-title">${escapeHtml(project.name)}</div>
                    <div class="appbar-sub" id="afActiveScreenLabel">${escapeHtml(screens.firstOrNull()?.title ?: "iOS")}</div>
                  </div>
                  <div style="width:34px;"></div>
                </header>
            """.trimIndent()
            TargetPlatform.WINDOWS -> """
                <header class="appbar win-bar">
                  $iconHtml
                  <div>
                    <div class="appbar-title">${escapeHtml(project.name)}</div>
                    <div class="appbar-sub" id="afActiveScreenLabel">${escapeHtml(screens.firstOrNull()?.title ?: "Windows")}</div>
                  </div>
                </header>
            """.trimIndent()
        }

        val screenContainers = screens.mapIndexed { index, screen ->
            val activeClass = if (index == 0) "af-screen active" else "af-screen"
            val widgetsHtml = screen.widgets.joinToString("\n") { w -> renderWidgetHtml(w, screen.id) }
            """
            <section id="screen_${screen.id}" data-title="${escapeHtml(screen.title)}" class="$activeClass">
              $widgetsHtml
            </section>
            """.trimIndent()
        }.joinToString("\n")

        val bottomTabsHtml = if (screens.size > 1) {
            val tabs = screens.mapIndexed { index, screen ->
                val cls = if (index == 0) "af-tab active" else "af-tab"
                """<button id="tab_${screen.id}" class="$cls" onclick="openScreen('${screen.id}')">${escapeHtml(screen.title)}</button>"""
            }.joinToString("\n")
            """<nav class="af-bottom-nav">$tabs</nav>"""
        } else {
            ""
        }

        val storageKey = "af_list_${project.packageName.replace(Regex("[^a-zA-Z0-9_]"), "_")}"

        return """
<!DOCTYPE html>
<html lang="uz">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>${escapeHtml(project.name)}</title>
  $metaScript
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      font-family: $fontFamily;
      background: $bgColor;
      color: #101726;
      min-height: 100vh;
      display: flex;
      flex-direction: column;
    }
    .appbar { display: flex; align-items: center; gap: 12px; padding: 14px 16px; position: sticky; top: 0; z-index: 20; }
    .android-bar { background: #ffffff; border-bottom: 1px solid #e5e9f2; }
    .ios-bar { background: rgba(255,255,255,0.9); backdrop-filter: blur(14px); border-bottom: 1px solid #d1d1d6; justify-content: space-between; }
    .ios-center { text-align: center; }
    .win-bar { background: #ffffff; border-bottom: 2px solid #0078D4; }
    .appbar-title { font-size: 16px; font-weight: 700; color: #101726; }
    .appbar-sub { font-size: 11px; color: #64748b; }
    .screens-wrap { flex: 1; padding-bottom: ${if (screens.size > 1) "72px" else "18px"}; }
    .af-screen { display: none; padding: 16px; flex-direction: column; gap: 12px; }
    .af-screen.active { display: flex; }
    .af-header { padding: 16px; border-radius: 16px; }
    .af-header h1 { font-weight: 700; margin-bottom: 4px; }
    .af-header p { font-size: 13px; opacity: 0.8; }
    .af-card { background: #ffffff; padding: 16px; border-radius: 16px; border: 1px solid #e2e8f0; box-shadow: 0 2px 10px rgba(15,23,42,0.04); }
    .af-card h3 { font-size: 15px; font-weight: 700; margin-bottom: 4px; }
    .af-card p { font-size: 13px; color: #475569; line-height: 1.45; }
    .af-img-banner { border-radius: 18px; overflow: hidden; color: #fff; position: relative; min-height: 120px; display: flex; flex-direction: column; justify-content: flex-end; padding: 16px; }
    .af-btn { border: none; padding: 14px 18px; font-weight: 600; cursor: pointer; transition: transform .12s ease, opacity .12s ease; }
    .af-btn:active { transform: scale(0.97); opacity: 0.9; }
    .af-input-wrap label { display: block; font-size: 12px; font-weight: 600; color: #475569; margin-bottom: 6px; }
    .af-input { width: 100%; padding: 12px 14px; border: 1.5px solid #cbd5e1; border-radius: 12px; font-size: 14px; background: #fff; color: #101726; outline: none; }
    .af-input:focus { border-color: #4F7CFF; }
    .af-list { display: flex; align-items: center; justify-content: space-between; background: #fff; padding: 14px 16px; border-radius: 14px; border: 1px solid #e2e8f0; cursor: pointer; }
    .af-dyn-item { display: flex; align-items: center; justify-content: space-between; padding: 10px 12px; background: #f8fafc; border-radius: 10px; margin-top: 8px; border: 1px solid #e2e8f0; gap: 10px; }
    .af-dyn-item.done span { text-decoration: line-through; opacity: 0.55; }
    .af-dyn-del { border: none; background: #fee2e2; color: #dc2626; padding: 4px 10px; border-radius: 8px; font-size: 12px; font-weight: 600; cursor: pointer; }
    .af-switch-row { display: flex; align-items: center; justify-content: space-between; background: #fff; padding: 14px 16px; border-radius: 14px; border: 1px solid #e2e8f0; }
    .af-progress-track { width: 100%; height: 10px; border-radius: 999px; background: #e2e8f0; overflow: hidden; margin-top: 8px; }
    .af-progress-fill { height: 100%; border-radius: 999px; background: linear-gradient(90deg, #4F7CFF, #00D4AA); width: 68%; }
    .af-divider { height: 1px; background: #cbd5e1; margin: 4px 0; }
    .af-bottom-nav { position: fixed; bottom: 0; left: 0; right: 0; background: #ffffff; border-top: 1px solid #e2e8f0; display: flex; padding: 8px; gap: 6px; z-index: 30; }
    .af-tab { flex: 1; border: none; background: transparent; padding: 10px 6px; border-radius: 10px; font-size: 13px; font-weight: 600; color: #64748b; cursor: pointer; }
    .af-tab.active { background: #eef3ff; color: #4F7CFF; }
    .af-modal-bg { position: fixed; inset: 0; background: rgba(15,23,42,0.5); display: none; align-items: center; justify-content: center; padding: 20px; z-index: 100; }
    .af-modal { background: #fff; border-radius: 20px; padding: 20px; max-width: 340px; width: 100%; box-shadow: 0 20px 50px rgba(0,0,0,0.25); }
    .af-modal h4 { font-size: 17px; margin-bottom: 8px; color: #101726; }
    .af-modal p { font-size: 14px; color: #475569; margin-bottom: 16px; line-height: 1.45; }
    .af-modal button { width: 100%; border: none; background: #4F7CFF; color: #fff; padding: 12px; border-radius: 12px; font-weight: 600; cursor: pointer; }
  </style>
</head>
<body>
  $topBarHtml
  <div class="screens-wrap">
    $screenContainers
  </div>
  $bottomTabsHtml

  <div id="afModalBg" class="af-modal-bg" onclick="closeAfModal()">
    <div class="af-modal" onclick="event.stopPropagation()">
      <h4 id="afModalTitle">${escapeHtml(project.name)}</h4>
      <p id="afModalBody"></p>
      <button onclick="closeAfModal()">Yopish</button>
    </div>
  </div>

  <script>
    var __counters__ = {};
    var __storageKey__ = '$storageKey';

    function openScreen(screenId) {
      var screens = document.querySelectorAll('.af-screen');
      screens.forEach(function(s) { s.classList.remove('active'); });
      var target = document.getElementById('screen_' + screenId);
      if (target) {
        target.classList.add('active');
        var lbl = document.getElementById('afActiveScreenLabel');
        if (lbl) lbl.textContent = target.getAttribute('data-title') || '';
      }
      var tabs = document.querySelectorAll('.af-tab');
      tabs.forEach(function(t) { t.classList.remove('active'); });
      var tab = document.getElementById('tab_' + screenId);
      if (tab) tab.classList.add('active');
    }

    function getSavedItems() {
      try { return JSON.parse(localStorage.getItem(__storageKey__) || '[]'); }
      catch(e) { return []; }
    }
    function saveItems(items) {
      try { localStorage.setItem(__storageKey__, JSON.stringify(items)); } catch(e) {}
      renderDynamicLists();
    }
    function renderDynamicLists() {
      var items = getSavedItems();
      document.querySelectorAll('.af-dyn-items').forEach(function(container) {
        container.innerHTML = '';
        if (items.length === 0) {
          container.innerHTML = '<div style="font-size:12px;color:#94a3b8;padding:8px 0;">Hozircha bo\\'sh. Yuqoridan qo\\'shing.</div>';
          return;
        }
        items.forEach(function(item, idx) {
          var row = document.createElement('div');
          row.className = 'af-dyn-item' + (item.done ? ' done' : '');
          var left = document.createElement('div');
          left.style.cssText = 'display:flex;align-items:center;gap:8px;flex:1;cursor:pointer;';
          left.onclick = function() { items[idx].done = !items[idx].done; saveItems(items); };
          var cb = document.createElement('input');
          cb.type = 'checkbox';
          cb.checked = !!item.done;
          var span = document.createElement('span');
          span.textContent = item.text;
          span.style.fontSize = '14px';
          left.appendChild(cb);
          left.appendChild(span);

          var del = document.createElement('button');
          del.className = 'af-dyn-del';
          del.textContent = 'O\\'chirish';
          del.onclick = function() { items.splice(idx, 1); saveItems(items); };
          row.appendChild(left);
          row.appendChild(del);
          container.appendChild(row);
        });
      });
    }

    function safeEvalMath(expr) {
      var clean = String(expr || '').replace(/[^0-9+\-*/().%\s]/g, '');
      if (!clean.trim()) return '0';
      return String(Function('"use strict"; return (' + clean + ')')());
    }

    function handleWidgetClick(btnId, screenId, action, val, baseText, targetScreen) {
      if (action === 'navigate_screen') {
        if (targetScreen) openScreen(targetScreen);
        else window.AppForge.toast('Sahifa tanlanmagan');
      } else if (action === 'add_to_list') {
        var screenEl = document.getElementById('screen_' + screenId);
        var inp = screenEl ? screenEl.querySelector('.af-input') : document.querySelector('.af-input');
        var text = inp ? inp.value.trim() : '';
        if (!text) {
          window.AppForge.toast('Avval maydonga matn kiriting');
          return;
        }
        var items = getSavedItems();
        items.unshift({ text: text, done: false });
        saveItems(items);
        if (inp) inp.value = '';
        window.AppForge.toast(val || 'Qo\\'shildi!');
      } else if (action === 'calculate') {
        var sEl = document.getElementById('screen_' + screenId);
        var cInp = sEl ? sEl.querySelector('.af-input') : document.querySelector('.af-input');
        try {
          var res = safeEvalMath(cInp ? cInp.value : '0');
          if (cInp) cInp.value = res;
          document.getElementById('afModalBody').textContent = (val || 'Natija') + ': ' + res;
          document.getElementById('afModalBg').style.display = 'flex';
        } catch(e) {
          window.AppForge.toast('Ifoda xato kiritildi');
        }
      } else if (action === 'counter_inc') {
        __counters__[btnId] = (__counters__[btnId] || 0) + 1;
        var el = document.getElementById('btn_' + btnId);
        if (el) {
          var prefix = baseText.indexOf(':') !== -1 ? baseText.split(':')[0] : baseText;
          el.textContent = prefix + ': ' + __counters__[btnId];
        }
        window.AppForge.toast((val || 'Hisoblagich') + ': ' + __counters__[btnId]);
      } else if (action === 'alert') {
        document.getElementById('afModalBody').textContent = val || 'Ilova xabari';
        document.getElementById('afModalBg').style.display = 'flex';
      } else if (action === 'open_url') {
        var url = (val || '').trim();
        if (url && !url.startsWith('http')) url = 'https://' + url;
        if (url) window.open(url, '_blank');
        else window.AppForge.toast('URL kiritilmagan');
      } else if (action === 'share_text') {
        window.AppForge.share(val || baseText);
      } else if (action === 'vibrate') {
        window.AppForge.vibrate(90);
        if (val) window.AppForge.toast(val);
      } else if (action === 'reset_inputs') {
        var inputs = document.querySelectorAll('.af-input');
        inputs.forEach(function(inp) { inp.value = ''; });
        window.AppForge.toast('Barcha maydonlar tozalandi');
      } else {
        window.AppForge.toast(val || baseText);
      }
    }
    function closeAfModal() {
      document.getElementById('afModalBg').style.display = 'none';
    }
    document.addEventListener('DOMContentLoaded', renderDynamicLists);
  </script>
</body>
</html>
        """.trimIndent()
    }

    private fun renderWidgetHtml(w: BuilderWidget, screenId: String): String {
        val safeText = escapeHtml(w.text)
        val safeSub = escapeHtml(w.secondaryText)
        val safeVal = escapeJsString(w.actionValue)
        val safeBase = escapeJsString(w.text)
        val safeTarget = escapeJsString(w.targetScreenId)
        return when (w.type) {
            WidgetType.HEADER -> """
                <div class="af-header" style="background:${w.bgColorHex};color:${w.textColorHex};">
                  <h1 style="font-size:${w.fontSizeSp}px;">$safeText</h1>
                  ${if (safeSub.isNotBlank()) "<p>$safeSub</p>" else ""}
                </div>
            """.trimIndent()
            WidgetType.TEXT -> """
                <p style="font-size:${w.fontSizeSp}px;color:${w.textColorHex};line-height:1.5;padding:4px 2px;">$safeText</p>
            """.trimIndent()
            WidgetType.BUTTON -> {
                val widthStyle = if (w.fullWidth) "width:100%;" else "align-self:flex-start;"
                """
                <button id="btn_${w.id}" class="af-btn"
                  style="${widthStyle}background:${w.bgColorHex};color:${w.textColorHex};font-size:${w.fontSizeSp}px;border-radius:${w.cornerRadiusDp}px;"
                  onclick="handleWidgetClick('${w.id}','$screenId','${w.action.id}','$safeVal','$safeBase','$safeTarget')">$safeText</button>
                """.trimIndent()
            }
            WidgetType.INPUT -> """
                <div class="af-input-wrap">
                  ${if (safeSub.isNotBlank()) "<label>$safeSub</label>" else ""}
                  <input class="af-input" type="text" placeholder="$safeText" />
                </div>
            """.trimIndent()
            WidgetType.CARD -> """
                <div class="af-card" style="background:${w.bgColorHex};color:${w.textColorHex};">
                  <h3>$safeText</h3>
                  ${if (safeSub.isNotBlank()) "<p>$safeSub</p>" else ""}
                </div>
            """.trimIndent()
            WidgetType.IMAGE_CARD -> {
                val bgCss = if (w.imageUrl.isNotBlank()) {
                    "background:linear-gradient(180deg,rgba(0,0,0,0.1),rgba(0,0,0,0.72)),url('${escapeHtml(w.imageUrl)}') center/cover;"
                } else {
                    "background:linear-gradient(135deg,${w.bgColorHex},#00D4AA);"
                }
                """
                <div class="af-img-banner" style="$bgCss">
                  <h2 style="font-size:${w.fontSizeSp}px;font-weight:700;">$safeText</h2>
                  ${if (safeSub.isNotBlank()) "<p style=\"font-size:13px;opacity:0.9;margin-top:4px;\">$safeSub</p>" else ""}
                </div>
                """.trimIndent()
            }
            WidgetType.LIST_ITEM -> """
                <div class="af-list" onclick="window.AppForge.toast('$safeBase tanlandi')">
                  <div>
                    <div style="font-weight:600;font-size:${w.fontSizeSp}px;">$safeText</div>
                    ${if (safeSub.isNotBlank()) "<div style=\"font-size:12px;color:#64748b;margin-top:2px;\">$safeSub</div>" else ""}
                  </div>
                  <span style="color:#94a3b8;font-size:18px;">&#8250;</span>
                </div>
            """.trimIndent()
            WidgetType.DYNAMIC_LIST -> """
                <div class="af-card">
                  <h3>$safeText</h3>
                  ${if (safeSub.isNotBlank()) "<p style=\"margin-bottom:8px;\">$safeSub</p>" else ""}
                  <div class="af-dyn-items"></div>
                </div>
            """.trimIndent()
            WidgetType.SWITCH -> """
                <label class="af-switch-row">
                  <span style="font-weight:600;font-size:${w.fontSizeSp}px;">$safeText</span>
                  <input type="checkbox" ${if (w.checkedDefault) "checked" else ""}
                    onchange="window.AppForge.toast('$safeBase: ' + (this.checked ? 'Yoqildi' : 'O\\'chirildi'))"
                    style="width:20px;height:20px;accent-color:${w.bgColorHex};" />
                </label>
            """.trimIndent()
            WidgetType.SLIDER -> """
                <div class="af-card">
                  <div style="display:flex;justify-content:space-between;font-size:13px;font-weight:600;margin-bottom:8px;">
                    <span>$safeText</span><span id="slv_${w.id}">50%</span>
                  </div>
                  <input type="range" min="0" max="100" value="50" style="width:100%;accent-color:${w.bgColorHex};"
                    oninput="document.getElementById('slv_${w.id}').textContent=this.value+'%'" />
                </div>
            """.trimIndent()
            WidgetType.PROGRESS -> """
                <div class="af-card">
                  <div style="display:flex;justify-content:space-between;font-size:13px;font-weight:600;">
                    <span>$safeText</span><span>68%</span>
                  </div>
                  <div class="af-progress-track"><div class="af-progress-fill"></div></div>
                </div>
            """.trimIndent()
            WidgetType.DIVIDER -> """<div class="af-divider"></div>"""
            WidgetType.WEB_EMBED -> {
                val url = w.actionValue.ifBlank { "https://example.com" }
                """
                <div class="af-card" style="padding:0;overflow:hidden;">
                  <div style="padding:10px 14px;background:#f8fafc;border-bottom:1px solid #e2e8f0;font-size:12px;font-weight:600;color:#475569;">
                    WebView: ${escapeHtml(url)}
                  </div>
                  <iframe src="${escapeHtml(url)}" style="width:100%;height:220px;border:none;background:#fff;"></iframe>
                </div>
                """.trimIndent()
            }
        }
    }

    fun generateManifestSource(project: AppProjectEntity): String {
        val platform = TargetPlatform.fromId(project.targetPlatform)
        val enabledIds = ProjectJsonCodec.decodePermissions(project.permissionsJson)
        val perms = enabledIds.mapNotNull { AppPermissionsCatalog.findById(it) }

        return when (platform) {
            TargetPlatform.ANDROID -> buildString {
                appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
                appendLine("""<manifest xmlns:android="http://schemas.android.com/apk/res/android"""")
                appendLine("""    package="${project.packageName}" """)
                appendLine("""    android:versionCode="${project.versionCode}" """)
                appendLine("""    android:versionName="${project.versionName}">""")
                appendLine()
                perms.forEach { p ->
                    appendLine("""    <uses-permission android:name="${p.androidManifestName}" />""")
                }
                appendLine()
                appendLine("""    <application""")
                appendLine("""        android:label="${escapeHtml(project.name)}" """)
                appendLine("""        android:icon="@mipmap/ic_launcher">""")
                appendLine("""        <activity android:name=".MainActivity" android:exported="true">""")
                appendLine("""            <intent-filter>""")
                appendLine("""                <action android:name="android.intent.action.MAIN" />""")
                appendLine("""                <category android:name="android.intent.category.LAUNCHER" />""")
                appendLine("""            </intent-filter>""")
                appendLine("""        </activity>""")
                appendLine("""    </application>""")
                appendLine("""</manifest>""")
            }
            TargetPlatform.IPHONE -> buildString {
                appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
                appendLine("""<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">""")
                appendLine("""<plist version="1.0">""")
                appendLine("""<dict>""")
                appendLine("""    <key>CFBundleDisplayName</key><string>${escapeHtml(project.name)}</string>""")
                appendLine("""    <key>CFBundleIdentifier</key><string>${escapeHtml(project.packageName)}</string>""")
                appendLine("""    <key>CFBundleVersion</key><string>${project.versionName}</string>""")
                appendLine("""    <key>LSRequiresIPhoneOS</key><true/>""")
                perms.distinctBy { it.iosPlistKey }.forEach { p ->
                    appendLine("""    <key>${p.iosPlistKey}</key>""")
                    appendLine("""    <string>${escapeHtml(p.descriptionUz)}</string>""")
                }
                appendLine("""</dict>""")
                appendLine("""</plist>""")
            }
            TargetPlatform.WINDOWS -> buildString {
                appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
                appendLine("""<Package xmlns="http://schemas.microsoft.com/appx/manifest/foundation/windows10">""")
                appendLine("""  <Identity Name="${escapeHtml(project.packageName)}" Version="${project.versionName}.0" />""")
                appendLine("""  <Properties>""")
                appendLine("""    <DisplayName>${escapeHtml(project.name)}</DisplayName>""")
                appendLine("""  </Properties>""")
                appendLine("""  <Capabilities>""")
                perms.distinctBy { it.windowsCapability }.forEach { p ->
                    appendLine("""    <Capability Name="${p.windowsCapability}" />""")
                }
                appendLine("""  </Capabilities>""")
                appendLine("""</Package>""")
            }
        }
    }

    private fun escapeHtml(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    private fun escapeJsString(text: String): String = text
        .replace("\\", "\\\\")
        .replace("'", "\\'")
        .replace("\n", " ")
        .replace("\r", "")
}
