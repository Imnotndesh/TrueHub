@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.imnotndesh.truehub.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.activity.compose.PredictiveBackHandler

@Composable
fun CollapsingScreen(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    showBack: Boolean = true,
    homeAction: (() -> Unit)? = null,
    headerTrailing: (@Composable () -> Unit)? = null,
    error: String? = null,
    onDismissError: (() -> Unit)? = null,
    onRefresh: (() -> Unit)? = null,
    refreshing: Boolean = false,
    contentKey: Any? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    fab: (@Composable () -> Unit)? = null,
    floatingNavBar: Boolean = false,
    statusFade: Boolean = true,
    titleLeading: (@Composable () -> Unit)? = null,
    heroContent: (@Composable () -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
    lazyContent: (LazyListScope.() -> Unit)? = null,
) {
    require((content != null) != (lazyContent != null)) {
        "CollapsingScreen needs exactly one of content or lazyContent"
    }

    val listState = rememberLazyListState()
    val travel = with(LocalDensity.current) { 160.dp.toPx() }
    val navBottom = if (floatingNavBar) {
        floatingNavBottomClearance()
    } else {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    }

    val progress by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) {
                1f
            } else {
                (listState.firstVisibleItemScrollOffset / travel).coerceIn(0f, 1f)
            }
        }
    }

    LaunchedEffect(contentKey) {
        if (contentKey != null) listState.scrollToItem(0)
    }

    val leading: ImageVector? = when {
        showBack -> Icons.AutoMirrored.Filled.ArrowBack
        homeAction != null -> Icons.Default.Home
        else -> null
    }

    val pillShown by remember(showBack, homeAction) {
        derivedStateOf {
            when {
                showBack -> true
                homeAction != null -> progress > 0.15f
                else -> progress > 0.5f
            }
        }
    }

    var backProgress by remember { mutableFloatStateOf(0f) }
    val motion = MaterialTheme.motionScheme
    val backScale by animateFloatAsState(
        targetValue = 1f - backProgress * 0.1f,
        animationSpec = motion.fastSpatialSpec(),
        label = "predictiveBackScale",
    )
    val backCorner by animateDpAsState(
        targetValue = (backProgress * 24).dp,
        animationSpec = motion.fastSpatialSpec(),
        label = "predictiveBackCorner",
    )

    PredictiveBackHandler(enabled = showBack) { progressFlow ->
        try {
            progressFlow.collect { event -> backProgress = event.progress }
            onBack()
        } finally {
            backProgress = 0f
        }
    }

    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = backScale
                scaleY = backScale
            }
            .clip(RoundedCornerShape(backCorner.coerceIn(0.dp, 32.dp)))
            .background(MaterialTheme.colorScheme.background)
    ) {
        val list: @Composable () -> Unit = {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    bottom = (if (bottomBar != null || fab != null) 96.dp else 24.dp) + navBottom
                ),
            ) {
                item(key = "hero") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        heroContent?.let { hero -> hero() }
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 840.dp)
                                .fillMaxWidth()
                                .then(if (heroContent == null) Modifier.statusBarsPadding() else Modifier)
                                .padding(horizontal = 20.dp)
                                .padding(
                                    top = if (heroContent != null) 20.dp else 96.dp,
                                    bottom = 24.dp
                                ),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                titleLeading?.let { leading ->
                                    leading()
                                    Spacer(Modifier.width(16.dp))
                                }
                                AnimatedContent(
                                    targetState = title,
                                    transitionSpec = {
                                        (fadeIn(tween(240, delayMillis = 60)) +
                                            slideInVertically(
                                                animationSpec = tween(260),
                                                initialOffsetY = { it / 6 },
                                            )).togetherWith(fadeOut(tween(120)))
                                    },
                                    label = "hero-title",
                                    modifier = Modifier
                                        .weight(1f)
                                        .graphicsLayer {
                                            alpha = 1f - progress
                                            translationY = -progress * 16.dp.toPx()
                                        },
                                ) { heroTitle ->
                                    Text(
                                        heroTitle,
                                        style = MaterialTheme.typography.displaySmall,
                                        modifier = Modifier.semantics { heading() },
                                    )
                                }
                                headerTrailing?.invoke()
                            }
                            subtitle?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    }
                }

                if (error != null) {
                    item(key = "error") {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                            Card(
                                modifier = Modifier
                                    .widthIn(max = 840.dp)
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
                                    .semantics { liveRegion = LiveRegionMode.Polite },
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                ),
                                shape = RoundedCornerShape(16.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Error,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(24.dp),
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = error,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = { onDismissError?.invoke() }) {
                                        Text(
                                            "Dismiss",
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (content != null) {
                    item(key = "body") {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 840.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                content()
                            }
                        }
                    }
                } else {
                    lazyContent?.invoke(this)
                }
            }
        }

        if (onRefresh != null) {
            PullToRefreshContent(
                isRefreshing = refreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                list()
            }
        } else {
            list()
        }

        if (statusFade) {
            StatusFadeOverlay(progress = { progress })
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedVisibility(
                visible = pillShown,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.7f, animationSpec = tween(260)),
                exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.7f, animationSpec = tween(160)),
            ) {
                BackPill(
                    title = title,
                    progress = { progress },
                    leading = leading,
                    leadingDescription = if (showBack) "Back" else "Home",
                    onLeading = if (showBack) onBack else (homeAction ?: {}),
                )
            }
        }

        if (bottomBar != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                bottomBar()
            }
        }

        if (fab != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                fab()
            }
        }
    }
    }
    }
}

@Composable
private fun BackPill(
    title: String,
    progress: () -> Float,
    leading: ImageVector?,
    leadingDescription: String,
    onLeading: () -> Unit,
) {
    val expanded by remember(leading) {
        derivedStateOf { leading == null || progress() > 0.5f }
    }

    Surface(
        onClick = onLeading,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.dp,
        modifier = Modifier.height(48.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leading != null) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Icon(leading, contentDescription = leadingDescription)
                }
            }
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(tween(160)) + expandHorizontally(tween(260)),
                exit = fadeOut(tween(120)) + shrinkHorizontally(tween(200)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (leading != null) {
                        Box(
                            Modifier
                                .width(1.dp)
                                .height(20.dp)
                                .graphicsLayer {
                                    alpha = ((progress() - 0.5f) / 0.5f).coerceIn(0f, 1f)
                                }
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                    } else {
                        Spacer(Modifier.width(18.dp))
                    }
                    AnimatedContent(
                        targetState = title,
                        transitionSpec = {
                            (fadeIn(tween(220, delayMillis = 60)) +
                                slideInVertically(
                                    animationSpec = tween(220),
                                    initialOffsetY = { it / 3 },
                                )).togetherWith(
                                fadeOut(tween(120)) +
                                    slideOutVertically(
                                        animationSpec = tween(120),
                                        targetOffsetY = { -it / 3 },
                                    )
                            )
                        },
                        label = "pill-title",
                        modifier = Modifier
                            .padding(start = 12.dp, end = 20.dp)
                            .widthIn(max = 220.dp)
                            .graphicsLayer {
                                val titleAlpha =
                                    ((progress() - 0.5f) / 0.5f).coerceIn(0f, 1f)
                                alpha = if (leading == null) 1f else titleAlpha
                                translationY = (1f - titleAlpha) * 12.dp.toPx()
                            },
                    ) { current ->
                        Text(
                            current,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxScope.StatusFadeOverlay(progress: () -> Float) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val fade by animateFloatAsState(
        targetValue = progress().coerceIn(0f, 1f),
        animationSpec = tween(220),
        label = "status-fade",
    )
    val page = MaterialTheme.colorScheme.background
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .height(statusTop + 40.dp)
            .graphicsLayer { alpha = fade }
            .background(
                Brush.verticalGradient(
                    0f to page,
                    0.6f to page.copy(alpha = 0.85f),
                    1f to page.copy(alpha = 0f),
                )
            ),
    )
}
