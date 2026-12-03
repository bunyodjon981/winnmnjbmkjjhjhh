package com.example

import com.example.data.AppProjectEntity
import com.example.data.ProjectJsonCodec
import com.example.engine.AppCompilerEngine
import com.example.model.AppBlueprint
import com.example.model.BuilderWidget
import com.example.model.ButtonAction
import com.example.model.DefaultProjectTemplates
import com.example.model.TargetPlatform
import com.example.model.WidgetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun compilerCompilesMultiScreenBlueprintsAndHtmlAndManifests() {
        val shopScreens = DefaultProjectTemplates.starterScreens("MyShop", AppBlueprint.SHOP_STORE)
        assertEquals(2, shopScreens.size)
        val encodedScreens = ProjectJsonCodec.encodeScreens(shopScreens)
        val decodedScreens = ProjectJsonCodec.decodeScreens(encodedScreens)
        assertEquals(2, decodedScreens.size)
        assertEquals("Katalog", decodedScreens[0].title)
        assertEquals("Savat", decodedScreens[1].title)

        val widgets = listOf(
            BuilderWidget(
                id = "b1",
                type = WidgetType.BUTTON,
                text = "Bosing",
                action = ButtonAction.TOAST,
                actionValue = "Salom"
            )
        )
        val legacyEncoded = ProjectJsonCodec.encodeWidgets(widgets)
        val legacyAsScreens = ProjectJsonCodec.decodeScreens(legacyEncoded)
        assertEquals(1, legacyAsScreens.size)
        assertEquals("Bosing", legacyAsScreens.first().widgets.first().text)

        val project = AppProjectEntity(
            id = 1L,
            name = "MyShop",
            packageName = "com.my.myshop",
            targetPlatform = TargetPlatform.IPHONE.id,
            widgetsJson = encodedScreens,
            htmlCode = "<html><body><h1>Custom HTML App</h1></body></html>",
            activeMode = "VISUAL",
            permissionsJson = ProjectJsonCodec.encodePermissions(listOf("CAMERA", "INTERNET"))
        )

        val visualHtml = AppCompilerEngine.compileToExecutableHtml(project, null)
        assertTrue(visualHtml.contains("MyShop"))
        assertTrue(visualHtml.contains("screen_scr_cart"))
        assertTrue(visualHtml.contains("af-bottom-nav"))

        val htmlProject = project.copy(activeMode = "HTML")
        val compiledCustomHtml = AppCompilerEngine.compileToExecutableHtml(htmlProject, null)
        assertTrue(compiledCustomHtml.contains("Custom HTML App"))

        val plist = AppCompilerEngine.generateManifestSource(project)
        assertTrue(plist.contains("NSCameraUsageDescription"))

        val androidManifest = AppCompilerEngine.generateManifestSource(
            project.copy(targetPlatform = TargetPlatform.ANDROID.id)
        )
        assertTrue(androidManifest.contains("android.permission.CAMERA"))

        val winManifest = AppCompilerEngine.generateManifestSource(
            project.copy(targetPlatform = TargetPlatform.WINDOWS.id)
        )
        assertTrue(winManifest.contains("webcam"))
    }
}
