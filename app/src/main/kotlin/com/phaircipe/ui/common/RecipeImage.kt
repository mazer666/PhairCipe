package com.phaircipe.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.phaircipe.R
import com.phaircipe.core.model.Recipe

/**
 * The photo of a recipe.
 *
 * The photo is a file in the assets of the app; the address
 * `file:///android_asset/recipes/<name>` is read by Coil directly from the
 * APK. Nothing is loaded from the network, and the photo name is checked by
 * the dataset parser, so it can never point outside the assets.
 *
 * Usage: `RecipeImage(recipe, Modifier.fillMaxWidth().height(180.dp))`.
 */
@Composable
fun RecipeImage(recipe: Recipe, modifier: Modifier = Modifier) {
    val request = ImageRequest.Builder(LocalContext.current)
        .data(ASSET_PREFIX + recipe.image)
        .crossfade(true)
        .build()
    AsyncImage(
        model = request,
        contentDescription = stringResource(R.string.photo_of, recipe.title),
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

/** The address prefix of a photo in the assets. */
private const val ASSET_PREFIX = "file:///android_asset/recipes/"
