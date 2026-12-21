package com.phaircipe.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.phaircipe.R
import com.phaircipe.core.domain.ShareLabels
import com.phaircipe.data.RecipeExport
import com.phaircipe.pdf.PdfLabels
import com.phaircipe.share.RecipeShare
import com.phaircipe.ui.detail.RecipeDetailScreen
import com.phaircipe.ui.home.HomeScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * The root of the interface: the home screen or the open recipe.
 *
 * The navigation is the state itself — `state.openRecipe` decides which
 * screen is shown, and the system back button goes back through the recipes
 * the user came from. No navigation library is involved (docs/adr/ADR-0003).
 *
 * Everything that leaves the app is started here: the share sheet, the mail
 * app, the clipboard and the document picker for a PDF. Files are written on
 * a background thread, the intents are sent on the main thread. The texts of
 * the messages are read in the composition, so that they follow a change of
 * the language or of the configuration.
 *
 * The PDF the user asked for is remembered by id, servings and the sides
 * switch, so that it survives a change of the configuration while the document
 * picker is open; the recipe itself is looked up again when the picker
 * returns.
 *
 * Usage: `PhairCipeApp(viewModel, export)`.
 */
@Composable
fun PhairCipeApp(viewModel: RecipesViewModel, export: RecipeExport) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // LocalResources follows a change of the configuration; the resources of
    // the context do not.
    val resources = LocalResources.current
    val share = remember(context) { RecipeShare(context) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    // The three values are saved, so that a rotation while the document
    // picker is open does not lose the PDF the user asked for.
    var pendingPdfId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingPdfServings by rememberSaveable { mutableIntStateOf(0) }
    var pendingPdfSides by rememberSaveable { mutableStateOf(false) }
    val storageFailed by viewModel.storageFailed.collectAsStateWithLifecycle()

    val pdfSaved = stringResource(R.string.toast_pdf_saved)
    val pdfFailed = stringResource(R.string.toast_pdf_failed)
    val pdfShared = stringResource(R.string.toast_pdf_shared)
    val photoFailed = stringResource(R.string.toast_photo_failed)
    val photoShared = stringResource(R.string.toast_photo_shared)
    val shareFailed = stringResource(R.string.toast_share_failed)
    val copied = stringResource(R.string.toast_copied)
    val copyFailed = stringResource(R.string.toast_copy_failed)
    val stateFailed = stringResource(R.string.toast_state_failed)

    // The words of the shared text and of the PDF are read here, in the
    // composition, so that they follow the language of the interface; the
    // recipe itself stays German in every language.
    val shareLabels = ShareLabels(
        ingredients = stringResource(R.string.share_text_ingredients),
        steps = stringResource(R.string.share_text_steps),
        sides = stringResource(R.string.share_text_sides),
        tip = stringResource(R.string.share_text_tip),
        photoNote = stringResource(R.string.share_text_photo),
        link = stringResource(R.string.share_text_link),
        portions = { count -> resources.getQuantityString(R.plurals.portions, count, count) },
    )
    val pdfLabels = PdfLabels(
        tip = stringResource(R.string.pdf_tip),
        photoNote = stringResource(R.string.pdf_photo),
        ingredients = stringResource(R.string.pdf_ingredients),
        steps = stringResource(R.string.pdf_steps),
        sides = stringResource(R.string.pdf_sides),
        portions = { count -> resources.getQuantityString(R.plurals.portions, count, count) },
        page = stringResource(R.string.pdf_page),
    )

    fun notify(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    val savePdf = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(PDF_MIME_TYPE),
    ) { uri ->
        val recipeId = pendingPdfId
        val servings = pendingPdfServings
        val includeSides = pendingPdfSides
        pendingPdfId = null
        if (uri == null || recipeId == null) return@rememberLauncherForActivityResult
        val recipe = viewModel.uiState.value.recipesById[recipeId]
        if (recipe == null) {
            notify(pdfFailed)
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    val output = context.contentResolver.openOutputStream(uri)
                        ?: throw IOException("The chosen document could not be opened")
                    output.use { stream -> export.writePdf(recipe, servings, includeSides, pdfLabels, stream) }
                }
            }
            notify(
                saved.fold(
                    onSuccess = { pdfSaved.format(recipe.title) },
                    onFailure = { pdfFailed },
                ),
            )
        }
    }

    LaunchedEffect(storageFailed) {
        if (!storageFailed) return@LaunchedEffect
        viewModel.acknowledgeStorageFailure()
        notify(stateFailed)
    }

    BackHandler(enabled = state.openRecipe != null) { viewModel.goBack() }

    val recipe = state.openRecipe
    if (recipe == null) {
        HomeScreen(
            state = state,
            snackbarHostState = snackbarHostState,
            actions = HomeActions(
                openRecipe = viewModel::openRecipe,
                reroll = viewModel::rerollDaily,
                query = viewModel::setQuery,
                collection = viewModel::selectCollection,
                region = viewModel::selectRegion,
                category = viewModel::selectCategory,
                sort = viewModel::setSort,
                tag = viewModel::toggleTag,
                tagMode = viewModel::setTagMode,
                resetFilter = viewModel::resetFilter,
                retry = viewModel::retry,
            ),
        )
        return
    }

    val servings = state.cooking.servingsFor(recipe)
    val includeSides = state.cooking.sidesEnabled
    val mailSubject = stringResource(R.string.share_mail_subject, recipe.title)
    RecipeDetailScreen(
        recipe = recipe,
        state = state,
        snackbarHostState = snackbarHostState,
        actions = DetailActions(
            back = { viewModel.goBack() },
            openRecipe = viewModel::openRecipe,
            servings = { viewModel.changeServings(recipe, it) },
            toggleIngredient = { viewModel.toggleIngredient(recipe, it) },
            setAllIngredients = { viewModel.setAllIngredients(recipe, it) },
            toggleStep = { viewModel.toggleStep(recipe, it) },
            setAllSteps = { viewModel.setAllSteps(recipe, it) },
            sidesEnabled = viewModel::setSidesEnabled,
            savePdf = {
                pendingPdfId = recipe.id
                pendingPdfServings = servings
                pendingPdfSides = includeSides
                savePdf.launch("${recipe.id}.pdf")
            },
            shareText = {
                if (!share.shareText(recipe, servings, includeSides, shareLabels)) notify(shareFailed)
            },
            shareMail = {
                if (!share.sendMail(recipe, servings, includeSides, shareLabels, mailSubject)) notify(shareFailed)
            },
            copyText = {
                val wasCopied = share.copyText(recipe, servings, includeSides, shareLabels)
                notify(if (wasCopied) copied else copyFailed)
            },
            sharePhoto = {
                scope.launch {
                    val file = withContext(Dispatchers.IO) { runCatching { export.photoFile(recipe) }.getOrNull() }
                    when {
                        file == null -> notify(photoFailed)
                        share.sharePhoto(file, recipe, servings, includeSides, shareLabels) -> notify(photoShared)
                        else -> notify(shareFailed)
                    }
                }
            },
            sharePdf = {
                scope.launch {
                    val file = withContext(Dispatchers.IO) {
                        runCatching { export.pdfFile(recipe, servings, includeSides, pdfLabels) }.getOrNull()
                    }
                    when {
                        file == null -> notify(pdfFailed)
                        share.sharePdf(file, recipe, servings, includeSides, shareLabels) -> notify(pdfShared)
                        else -> notify(shareFailed)
                    }
                }
            },
        ),
    )
}

/** The media type of the PDF the user saves. */
private const val PDF_MIME_TYPE = "application/pdf"
