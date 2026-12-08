package com.chronie.homemoney.ui.glass

/**
 * Shared liquid-glass component layer for Miuix 0.9.5-rc05.
 *
 * Screens keep their original component names, so switching the visual system only means
 * swapping an import. Every glass surface samples [LocalHftGlassBackdrop]; when RuntimeShader
 * is unavailable the library falls back to opaque theme containers.
 *
 * The navigation bar is intentionally NOT part of this layer: FloatingBottomBar keeps its
 * app-owned liquid-glass implementation.
 */
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import com.chronie.homemoney.ui.theme.LocalHftGlassBackdrop
import com.chronie.homemoney.ui.theme.hftGlassIsDark
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonColors
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.DropdownColors
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownImpl as MiuixDropdownImpl
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.IconButtonDefaults
import top.yukonga.miuix.kmp.basic.ListPopupDefaults
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.basic.TextButtonColors
import top.yukonga.miuix.kmp.basic.TextFieldColors
import top.yukonga.miuix.kmp.basic.BasicComponentColors
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassBottomSheetDefaults
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDropdownPreference
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupSizing
import top.yukonga.miuix.kmp.glass.GlassTextField
import top.yukonga.miuix.kmp.glass.GlassTextFieldDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.glass.glassSurface
import top.yukonga.miuix.kmp.layout.BottomSheetDefaults
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.material.GlassMaterials
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.menu.WindowIconCascadingDropdownMenu as MiuixWindowIconCascadingDropdownMenu
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.window.WindowListPopup as MiuixWindowListPopup

// ---------------------------------------------------------------------------
// Card
// ---------------------------------------------------------------------------

/**
 * A [Card] with a refracting glass panel behind it.
 *
 * The original container is kept (instead of replacing it with a bare Box) so click handling,
 * press feedback and long-press behaviour stay intact. The card fill is made translucent so the
 * glass material underneath remains visible while semantic colors from [colors] are preserved.
 */
@Composable
fun Card(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CardDefaults.CornerRadius,
    insideMargin: PaddingValues = CardDefaults.InsideMargin,
    colors: CardColors = GlassCardDefaults.colors(),
    pressFeedbackType: PressFeedbackType = PressFeedbackType.None,
    showIndication: Boolean = false,
    holdDownState: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongPress: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val backdrop = LocalHftGlassBackdrop.current
    val isDark = hftGlassIsDark()
    val shape = remember(cornerRadius) { GlassShape(cornerRadius) }
    val glassColors = colors.copy(color = colors.color.copy(alpha = colors.color.alpha * 0.38f))

    MiuixCard(
        modifier = modifier
            .glassPanel(
                backdrop = backdrop,
                shape = shape,
                style = GlassDefaults.style(isDark),
                material = GlassMaterials.puredThinGlass(isDark),
                stroke = GlassEdgeStrokes.forTheme(isDark = isDark),
                shading = true,
                fallback = Modifier.clip(shape),
            ),
        cornerRadius = cornerRadius,
        insideMargin = insideMargin,
        colors = glassColors,
        pressFeedbackType = pressFeedbackType,
        showIndication = showIndication,
        holdDownState = holdDownState,
        onClick = onClick,
        onLongPress = onLongPress,
        content = content,
    )
}

// ---------------------------------------------------------------------------
// Text field
// ---------------------------------------------------------------------------

/** Glass-styled text field. Keeps the hoisted-string API used throughout the app. */
@Suppress("DEPRECATION")
@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = GlassTextFieldDefaults.InsideMargin,
    colors: TextFieldColors = GlassTextFieldDefaults.textFieldColors(),
    cornerRadius: Dp = GlassTextFieldDefaults.CornerRadius,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = MiuixTheme.textStyles.main,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    GlassTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        insideMargin = insideMargin,
        colors = colors,
        cornerRadius = cornerRadius,
        label = label,
        useLabelAsPlaceholder = useLabelAsPlaceholder,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
    )
}

// ---------------------------------------------------------------------------
// Top app bars
// ---------------------------------------------------------------------------

/** Large-title glass top bar. The legacy `color` parameter maps onto the glass band brush. */
@Composable
fun TopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surface,
    largeTitle: String = title,
    subtitle: String = "",
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
) {
    GlassTopAppBar(
        title = title,
        modifier = modifier,
        backdrop = LocalHftGlassBackdrop.current,
        largeTitle = largeTitle,
        subtitle = subtitle,
        scrollBehavior = scrollBehavior,
        bandBrush = GlassTopAppBarDefaults.bandBrush(color),
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        navigationIcon = navigationIcon,
        actions = actions,
    )
}

/** Compact glass top bar; `expandable = false` preserves the small-title layout. */
@Composable
fun SmallTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surface,
    subtitle: String = "",
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: ScrollBehavior? = null,
    defaultWindowInsetsPadding: Boolean = true,
) {
    GlassTopAppBar(
        title = title,
        modifier = modifier,
        expandable = false,
        backdrop = LocalHftGlassBackdrop.current,
        subtitle = subtitle,
        scrollBehavior = scrollBehavior,
        bandBrush = GlassTopAppBarDefaults.bandBrush(color),
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        navigationIcon = navigationIcon,
        actions = actions,
    )
}

// ---------------------------------------------------------------------------
// Dialogs and bottom sheets
// ---------------------------------------------------------------------------

/**
 * Glass dialog hosted by the root Scaffold's popup layer.
 *
 * Unlike the legacy WindowDialog this is an overlay, so the app root provides a Scaffold host.
 */
@Composable
fun WindowDialog(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    summary: String? = null,
    backgroundColor: Color = DialogDefaults.backgroundColor(),
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    insideMargin: DpSize = DialogDefaults.insideMargin,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    largeScreen: Boolean? = null,
    cornerRadius: Dp? = null,
    defaultWindowInsetsPadding: Boolean = true,
    content: @Composable () -> Unit,
) {
    GlassDialog(
        show = show,
        onDismissRequest = { onDismissRequest?.invoke() },
        backdrop = LocalHftGlassBackdrop.current,
        modifier = modifier,
        title = title,
        summary = summary,
        enableWindowDim = enableWindowDim,
        containerColor = backgroundColor,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        insideMargin = insideMargin,
        maxWidth = maxWidth,
        largeScreen = largeScreen,
        cornerRadius = cornerRadius,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        content = content,
    )
}

/** Glass bottom sheet; adapts the legacy no-argument content lambda to PaddingValues. */
@Composable
fun WindowBottomSheet(
    show: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    startAction: @Composable (() -> Unit)? = null,
    endAction: @Composable (() -> Unit)? = null,
    backgroundColor: Color = BottomSheetDefaults.backgroundColor(),
    enableWindowDim: Boolean = true,
    cornerRadius: Dp = BottomSheetDefaults.cornerRadius,
    sheetMaxWidth: Dp = BottomSheetDefaults.maxWidth,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    outsideMargin: DpSize = BottomSheetDefaults.outsideMargin,
    insideMargin: DpSize = GlassBottomSheetDefaults.InsideMargin,
    defaultWindowInsetsPadding: Boolean = true,
    allowDismiss: Boolean = true,
    enableNestedScroll: Boolean = true,
    content: @Composable () -> Unit,
) {
    GlassBottomSheet(
        show = show,
        onDismissRequest = { onDismissRequest?.invoke() },
        backdrop = LocalHftGlassBackdrop.current,
        modifier = modifier,
        title = title,
        startAction = startAction,
        endAction = endAction,
        enableWindowDim = enableWindowDim,
        cornerRadius = cornerRadius,
        sheetMaxWidth = sheetMaxWidth,
        onDismissFinished = onDismissFinished,
        outsideMargin = outsideMargin,
        insideMargin = insideMargin,
        defaultWindowInsetsPadding = defaultWindowInsetsPadding,
        allowDismiss = allowDismiss,
        enableNestedScroll = enableNestedScroll,
        containerColor = backgroundColor,
        content = { _ -> content() },
    )
}

// ---------------------------------------------------------------------------
// Buttons
// ---------------------------------------------------------------------------

private const val BUTTON_FILL_ALPHA = 0.42f
private const val DROPDOWN_ITEM_FILL_ALPHA = 0.18f

/** Glass backdrop shared by buttons, popup panels and app-owned button components. */
@Composable
fun Modifier.hftGlassControl(
    backdrop: Backdrop?,
    shape: GlassShape,
    fallbackColor: Color,
): Modifier {
    val visuals = GlassPopupDefaults.visuals()
    return this.glassPanel(
        backdrop = backdrop,
        shape = shape,
        style = visuals.style,
        alpha = visuals.alpha,
        material = visuals.material,
        stroke = visuals.stroke,
        shadow = visuals.shadow,
        shading = false,
        fallback = Modifier.clip(shape).background(fallbackColor),
    )
}

private fun translucentFill(color: Color, factor: Float = BUTTON_FILL_ALPHA): Color =
    if (color.isSpecified) color.copy(alpha = color.alpha * factor) else Color.Transparent

/** Legacy dropdown rows repainted translucent so the glass panel behind them stays visible. */
private fun translucentDropdownColors(colors: DropdownColors): DropdownColors = colors.copy(
    containerColor = Color.Transparent,
    selectedContainerColor = translucentFill(colors.selectedContainerColor, DROPDOWN_ITEM_FILL_ALPHA),
)

/** Glass-styled button; keeps the exact legacy signature used across the app. */
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = ButtonDefaults.CornerRadius,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    insideMargin: PaddingValues = ButtonDefaults.InsideMargin,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable RowScope.() -> Unit,
) {
    val shape = remember(cornerRadius) { GlassShape(cornerRadius) }
    val glassColors = colors.copy(
        color = translucentFill(colors.color),
        disabledColor = translucentFill(colors.disabledColor),
    )
    MiuixButton(
        onClick = onClick,
        modifier = modifier.hftGlassControl(LocalHftGlassBackdrop.current, shape, glassColors.color),
        enabled = enabled,
        cornerRadius = cornerRadius,
        minWidth = minWidth,
        minHeight = minHeight,
        colors = glassColors,
        insideMargin = insideMargin,
        interactionSource = interactionSource,
        indication = indication,
        content = content,
    )
}

/** Glass-styled text button; keeps the hoisted-string API. */
@Composable
fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = ButtonDefaults.CornerRadius,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    colors: TextButtonColors = ButtonDefaults.textButtonColors(),
    insideMargin: PaddingValues = ButtonDefaults.InsideMargin,
    textStyle: TextStyle? = null,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
) {
    val shape = remember(cornerRadius) { GlassShape(cornerRadius) }
    val glassColors = colors.copy(
        color = translucentFill(colors.color),
        disabledColor = translucentFill(colors.disabledColor),
    )
    MiuixTextButton(
        text = text,
        onClick = onClick,
        modifier = modifier.hftGlassControl(LocalHftGlassBackdrop.current, shape, glassColors.color),
        enabled = enabled,
        cornerRadius = cornerRadius,
        minWidth = minWidth,
        minHeight = minHeight,
        colors = glassColors,
        insideMargin = insideMargin,
        textStyle = textStyle,
        interactionSource = interactionSource,
        indication = indication,
    )
}

/** Glass-styled icon button; an unspecified background leaves the glass fully visible. */
@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    holdDownState: Boolean = false,
    backgroundColor: Color = Color.Unspecified,
    cornerRadius: Dp = IconButtonDefaults.CornerRadius,
    minHeight: Dp = IconButtonDefaults.MinHeight,
    minWidth: Dp = IconButtonDefaults.MinWidth,
    content: @Composable () -> Unit,
) {
    val shape = remember(cornerRadius) { GlassShape(cornerRadius) }
    val fallback = MiuixTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    MiuixIconButton(
        onClick = onClick,
        modifier = modifier.hftGlassControl(LocalHftGlassBackdrop.current, shape, fallback),
        enabled = enabled,
        holdDownState = holdDownState,
        backgroundColor = translucentFill(backgroundColor),
        cornerRadius = cornerRadius,
        minHeight = minHeight,
        minWidth = minWidth,
        content = content,
    )
}

// ---------------------------------------------------------------------------
// Dropdown menus
// ---------------------------------------------------------------------------

/** Glass-backed list popup for the app-owned `ListPopupColumn` + `DropdownImpl` menus. */
@Composable
fun WindowListPopup(
    show: Boolean,
    popupModifier: Modifier = Modifier,
    popupPositionProvider: PopupPositionProvider = ListPopupDefaults.DropdownPositionProvider,
    alignment: PopupPositionProvider.Align = PopupPositionProvider.Align.Start,
    enableWindowDim: Boolean = true,
    onDismissRequest: (() -> Unit)? = null,
    onDismissFinished: (() -> Unit)? = null,
    maxHeight: Dp? = null,
    minWidth: Dp = ListPopupDefaults.MinWidth,
    content: @Composable () -> Unit,
) {
    val backdrop = LocalHftGlassBackdrop.current
    val visuals = GlassPopupDefaults.visuals()
    val shape = remember { GlassShape(GlassPopupDefaults.CornerRadius) }
    MiuixWindowListPopup(
        show = show,
        popupModifier = popupModifier,
        popupPositionProvider = popupPositionProvider,
        alignment = alignment,
        enableWindowDim = enableWindowDim,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        maxHeight = maxHeight,
        minWidth = minWidth,
        content = {
            Box(
                modifier = Modifier.glassPanel(
                    backdrop = backdrop,
                    shape = shape,
                    style = visuals.style,
                    alpha = visuals.alpha,
                    material = visuals.material,
                    stroke = visuals.stroke,
                    shadow = visuals.shadow,
                    shading = false,
                    fallback = Modifier.clip(shape).background(visuals.containerColor),
                ),
            ) { content() }
        },
    )
}

/** Translucent dropdown row for glass list popups. */
@Composable
fun DropdownImpl(
    text: String,
    optionSize: Int,
    isSelected: Boolean,
    index: Int,
    dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    enabled: Boolean = true,
    dialogMode: Boolean = false,
    onSelectedIndexChange: (Int) -> Unit,
) {
    MiuixDropdownImpl(
        text = text,
        optionSize = optionSize,
        isSelected = isSelected,
        index = index,
        dropdownColors = translucentDropdownColors(dropdownColors),
        enabled = enabled,
        dialogMode = dialogMode,
        onSelectedIndexChange = onSelectedIndexChange,
    )
}

/**
 * Glass settings dropdown. The legacy `dropdownColors` parameter is intentionally ignored:
 * the glass popup supplies its own material, while `maxHeight` maps to popup sizing.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun WindowDropdownPreference(
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: (@Composable () -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    maxHeight: Dp? = null,
    enabled: Boolean = true,
    showValue: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onSelectedIndexChange: ((Int) -> Unit)? = null,
) {
    GlassDropdownPreference(
        onSelectedIndexChange = { index -> onSelectedIndexChange?.invoke(index) },
        items = items,
        selectedIndex = selectedIndex,
        title = title,
        backdrop = LocalHftGlassBackdrop.current,
        modifier = modifier,
        enabled = enabled,
        showValue = showValue,
        titleColor = titleColor,
        summary = summary,
        summaryColor = summaryColor,
        startAction = startAction,
        bottomAction = bottomAction,
        insideMargin = insideMargin,
        sizing = GlassPopupSizing(maxHeight = maxHeight ?: GlassPopupDefaults.MaxHeight),
        visuals = GlassPopupDefaults.visuals(),
        onExpandedChange = onExpandedChange,
    )
}

/** Shared glass icon-menu renderer built on the library's `surface` injection point. */
@Composable
private fun HftGlassIconMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier,
    enabled: Boolean,
    maxHeight: Dp?,
    dropdownColors: DropdownColors,
    collapseOnSelection: Boolean,
    onExpandedChange: ((Boolean) -> Unit)?,
    backgroundColor: Color,
    cornerRadius: Dp,
    minHeight: Dp,
    minWidth: Dp,
    content: @Composable () -> Unit,
) {
    val backdrop = LocalHftGlassBackdrop.current
    val visuals = GlassPopupDefaults.visuals()
    val surface = glassSurface(backdrop, visuals, GlassPopupDefaults.CornerRadius)
    MiuixWindowIconCascadingDropdownMenu(
        entries = entries,
        surface = surface,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        dropdownColors = translucentDropdownColors(dropdownColors),
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        backgroundColor = translucentFill(backgroundColor),
        cornerRadius = cornerRadius,
        minHeight = minHeight,
        minWidth = minWidth,
        content = content,
    )
}

/** Glass icon dropdown menu (single entry overload). */
@Composable
fun WindowIconDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color = Color.Unspecified,
    cornerRadius: Dp = IconButtonDefaults.CornerRadius,
    minHeight: Dp = IconButtonDefaults.MinHeight,
    minWidth: Dp = IconButtonDefaults.MinWidth,
    content: @Composable () -> Unit,
) {
    HftGlassIconMenu(
        entries = listOf(entry),
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        dropdownColors = dropdownColors,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        backgroundColor = backgroundColor,
        cornerRadius = cornerRadius,
        minHeight = minHeight,
        minWidth = minWidth,
        content = content,
    )
}

/** Glass icon dropdown menu (multi-entry overload). */
@Composable
fun WindowIconDropdownMenu(
    entries: List<DropdownEntry>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    collapseOnSelection: Boolean = entries.size <= 1,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color = Color.Unspecified,
    cornerRadius: Dp = IconButtonDefaults.CornerRadius,
    minHeight: Dp = IconButtonDefaults.MinHeight,
    minWidth: Dp = IconButtonDefaults.MinWidth,
    content: @Composable () -> Unit,
) {
    HftGlassIconMenu(
        entries = entries,
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        dropdownColors = dropdownColors,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        backgroundColor = backgroundColor,
        cornerRadius = cornerRadius,
        minHeight = minHeight,
        minWidth = minWidth,
        content = content,
    )
}

/** Glass cascading icon dropdown menu (single entry overload used by the filter toolbar). */
@Composable
fun WindowIconCascadingDropdownMenu(
    entry: DropdownEntry,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    maxHeight: Dp? = null,
    dropdownColors: DropdownColors = DropdownDefaults.dropdownColors(),
    collapseOnSelection: Boolean = true,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    backgroundColor: Color = Color.Unspecified,
    cornerRadius: Dp = IconButtonDefaults.CornerRadius,
    minHeight: Dp = IconButtonDefaults.MinHeight,
    minWidth: Dp = IconButtonDefaults.MinWidth,
    content: @Composable () -> Unit,
) {
    HftGlassIconMenu(
        entries = listOf(entry),
        modifier = modifier,
        enabled = enabled,
        maxHeight = maxHeight,
        dropdownColors = dropdownColors,
        collapseOnSelection = collapseOnSelection,
        onExpandedChange = onExpandedChange,
        backgroundColor = backgroundColor,
        cornerRadius = cornerRadius,
        minHeight = minHeight,
        minWidth = minWidth,
        content = content,
    )
}
