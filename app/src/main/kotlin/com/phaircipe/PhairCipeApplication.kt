package com.phaircipe

import android.app.Application
import com.phaircipe.data.AssetRecipeRepository
import com.phaircipe.data.DataStoreAppStateStore
import com.phaircipe.data.RecipeExport
import com.phaircipe.data.RecipePhotos
import com.phaircipe.ui.RecipesController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * The application of PhairCipe: it owns the objects that live as long as the
 * process.
 *
 * The app has no dependency injection framework. There are three long-lived
 * objects, all of them stateless or cheap to build, so a lazy property each is
 * the whole container — see docs/adr/ADR-0002.
 *
 * Usage: `(application as PhairCipeApplication).controller`.
 */
class PhairCipeApplication : Application() {

    /** The logic behind the screens. */
    val controller: RecipesController by lazy {
        RecipesController(
            repository = AssetRecipeRepository(assets),
            store = DataStoreAppStateStore(this),
        )
    }

    /** The writer of the PDF and of the shared photo. */
    val recipeExport: RecipeExport by lazy { RecipeExport(this, RecipePhotos(assets)) }

    /** The scope for the work that happens once when the process starts. */
    private val startupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // A share that was never picked up would leave its file in the cache.
        // Removing it touches the file system, so it does not belong on the
        // main thread, where it would delay the first frame.
        startupScope.launch { recipeExport.clearSharedFiles() }
    }
}
