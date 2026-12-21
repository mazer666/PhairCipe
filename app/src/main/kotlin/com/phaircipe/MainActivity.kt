package com.phaircipe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.phaircipe.ui.PhairCipeApp
import com.phaircipe.ui.RecipesViewModel
import com.phaircipe.ui.theme.PhairCipeTheme

/**
 * The only activity of the app.
 *
 * The screens are composables below [PhairCipeApp]; the activity only builds
 * the view model and hands it over. The state survives a change of the
 * configuration in the view model, and the process death is covered by the
 * DataStore, which the controller reads on the next start.
 *
 * Usage: the launcher starts this activity; there is no other entry point.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as PhairCipeApplication
        setContent {
            PhairCipeTheme {
                val viewModel: RecipesViewModel = viewModel(
                    factory = RecipesViewModel.factory(app.controller),
                )
                PhairCipeApp(viewModel = viewModel, export = app.recipeExport)
            }
        }
    }
}
