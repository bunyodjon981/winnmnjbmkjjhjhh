package com.example.ui.screens.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MintAccent
import com.example.ui.theme.ObsidianBg

@Composable
fun HtmlCodeSection(
    appName: String,
    htmlCode: String,
    isHtmlModeActive: Boolean,
    onHtmlChange: (String) -> Unit,
    onLoadTemplate: (String) -> Unit,
    onInsertSnippet: (String) -> Unit,
    onSaveAndClose: () -> Unit
) {
    val fullTemplates = listOf(
        "To-Do" to """
<!DOCTYPE html><html lang="uz"><head><meta charset="UTF-8"/><meta name="viewport" content="width=device-width,initial-scale=1.0"/><title>$appName</title>
<style>*{box-sizing:border-box;font-family:sans-serif}body{margin:0;padding:18px;background:#0f172a;color:#fff}h2{margin-bottom:12px}.row{display:flex;gap:8px;margin-bottom:14px}input{flex:1;padding:12px;border-radius:12px;border:1px solid #334155;background:#1e293b;color:#fff}button{border:none;border-radius:12px;padding:12px 16px;background:#00d4aa;color:#0b0f17;font-weight:700}li{background:#1e293b;padding:12px;border-radius:12px;margin-bottom:8px;display:flex;justify-content:space-between}</style></head>
<body><h2>$appName</h2><div class="row"><input id="t" placeholder="Vazifa yozing..."/><button onclick="add()">+</button></div><ul id="l" style="list-style:none;padding:0"></ul>
<script>let arr=JSON.parse(localStorage.getItem('td')||'[]');function render(){l.innerHTML=arr.map((x,i)=>'<li><span>'+x+'</span><button style="background:#ef4444;color:#fff;padding:4px 10px" onclick="arr.splice('+i+',1);save()">X</button></li>').join('')}function save(){localStorage.setItem('td',JSON.stringify(arr));render()}function add(){if(t.value.trim()){arr.unshift(t.value.trim());t.value='';save()}}render();</script></body></html>
        """.trimIndent(),
        "O'yin (Tap)" to """
<!DOCTYPE html><html lang="uz"><head><meta charset="UTF-8"/><meta name="viewport" content="width=device-width,initial-scale=1.0"/><title>$appName</title>
<style>body{margin:0;height:100vh;display:flex;flex-direction:column;align-items:center;justify-content:center;background:#111827;color:#fff;font-family:sans-serif}#score{font-size:42px;font-weight:800;color:#00d4aa;margin:10px}#box{width:90px;height:90px;border-radius:24px;background:linear-gradient(135deg,#4f7cff,#00d4aa);display:flex;align-items:center;justify-content:center;font-weight:700;cursor:pointer;transition:transform .12s}</style></head>
<body><h3>$appName — Tez Bos!</h3><div id="score">0</div><div id="box" onclick="hit()">BOS!</div>
<script>let s=0;function hit(){s++;score.textContent=s;box.style.transform='translate('+(Math.random()*120-60)+'px,'+(Math.random()*120-60)+'px)';if(window.AppForgeNative)AppForgeNative.vibrate(30);}</script></body></html>
        """.trimIndent(),
        "Kalkulyator" to """
<!DOCTYPE html><html lang="uz"><head><meta charset="UTF-8"/><meta name="viewport" content="width=device-width,initial-scale=1.0"/><title>$appName</title>
<style>*{box-sizing:border-box;font-family:sans-serif}body{margin:0;padding:18px;background:#0f172a;color:#fff;min-height:100vh;display:flex;flex-direction:column;justify-content:flex-end}#d{font-size:40px;text-align:right;padding:16px 8px;font-weight:700}.g{display:grid;grid-template-columns:repeat(4,1fr);gap:10px}button{border:none;border-radius:16px;padding:16px;font-size:20px;background:#1e293b;color:#fff}.o{background:#4f7cff}.e{background:#00d4aa;color:#0b0f17;grid-column:span 2}</style></head>
<body><div id="d">0</div><div class="g"><button onclick="x='';d.textContent='0'">C</button><button onclick="p('(')">(</button><button onclick="p(')')">)</button><button class="o" onclick="p('/')">/</button><button onclick="p('7')">7</button><button onclick="p('8')">8</button><button onclick="p('9')">9</button><button class="o" onclick="p('*')">*</button><button onclick="p('4')">4</button><button onclick="p('5')">5</button><button onclick="p('6')">6</button><button class="o" onclick="p('-')">-</button><button onclick="p('1')">1</button><button onclick="p('2')">2</button><button onclick="p('3')">3</button><button class="o" onclick="p('+')">+</button><button onclick="p('0')">0</button><button onclick="p('.')">.</button><button class="e" onclick="d.textContent=x=String(Function('return('+x+')')())">=</button></div>
<script>let x='';function p(v){x+=v;d.textContent=x;}</script></body></html>
        """.trimIndent()
    )

    val snippets = listOf(
        "Tugma" to """<button class="btn" onclick="AppForge.toast('Bosildi!')">Yangi Tugma</button>""",
        "Karta" to """<div class="card"><h3>Yangi Karta</h3><p>Tavsif matni bu yerda</p></div>""",
        "Kiritish" to """<input type="text" placeholder="Matn kiriting..." style="width:100%;padding:12px;border-radius:10px;border:1px solid #334155;background:#0f172a;color:#fff;margin:8px 0;" />""",
        "Vibratsiya" to """<button class="btn" onclick="AppForge.vibrate(80)">Tebranish</button>"""
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Code, contentDescription = null, tint = ElectricCobalt)
                    Column {
                        Text(
                            text = "HTML / CSS / JS Ilova Kodi",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHtmlModeActive) {
                                "Saqlanganda Run va Yuklab olishda avtomatik yig'iladi"
                            } else {
                                "To'liq HTML ilova yozing va Saqlashni bosing"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onSaveAndClose,
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("save_html_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MintAccent,
                        contentColor = ObsidianBg
                    )
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Saqlash", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Full HTML app templates + quick snippets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            fullTemplates.forEach { (label, tmpl) ->
                Surface(
                    onClick = { onLoadTemplate(tmpl) },
                    shape = RoundedCornerShape(10.dp),
                    color = ElectricCobalt.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ElectricCobalt.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Layers, contentDescription = null, tint = ElectricCobalt, modifier = Modifier.size(14.dp))
                        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
            snippets.forEach { (label, code) ->
                Surface(
                    onClick = { onInsertSnippet(code) },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = MintAccent, modifier = Modifier.size(14.dp))
                        Text("+ $label", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF090D14),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp)
            ) {
                BasicTextField(
                    value = htmlCode,
                    onValueChange = onHtmlChange,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("html_code_editor"),
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = Color(0xFFE2E8F0)
                    ),
                    cursorBrush = SolidColor(MintAccent)
                )
            }
        }
    }
}
