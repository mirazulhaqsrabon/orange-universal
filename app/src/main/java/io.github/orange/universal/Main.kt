package io.github.orange.universal

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import com.rk.extension.ExtensionAPI
import com.rk.extension.ExtensionContext
import com.rk.extension.api.DynamicRoute
import com.rk.icons.Icon
import com.rk.settings.SettingsCategory
import com.rk.settings.SettingsRegistry

@Keep
@Suppress("unused")
class Main(context: ExtensionContext) : ExtensionAPI(context) {
    private var aiSettingsCategory: SettingsCategory? = null
    private var aiSettingsRoute: DynamicRoute? = null

    override fun onLoad() {
        registerAiSettingsDemo()
    }

    private fun registerAiSettingsDemo() {
        aiSettingsCategory =
            SettingsCategory(
                    label = "AI Assistant",
                    description = "AI provider, model and coding assistant preferences",
                    icon = Icon.VectorIcon(Icons.Default.Star),
                    route = AI_SETTINGS_ROUTE,
                )
                .also(SettingsRegistry::registerCategory)

        aiSettingsRoute =
            DynamicRoute(AI_SETTINGS_ROUTE) { _, _ ->
                AiSettingsDemoScreen()
            }.also(SettingsRegistry::registerRoute)
    }

    override fun onDispose() {
        aiSettingsCategory?.let(SettingsRegistry::unregisterCategory)
        aiSettingsCategory = null

        aiSettingsRoute?.let(SettingsRegistry::unregisterRoute)
        aiSettingsRoute = null
    }

    private companion object {
        const val AI_SETTINGS_ROUTE = "orange_ai_settings_demo"
    }
}
