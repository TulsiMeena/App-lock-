package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberCard
import com.example.ui.theme.AppTheme
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.rememberAppSoundPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelectionScreen(
  currentTheme: AppTheme,
  onThemeSelected: (AppTheme) -> Unit,
  onNavigateBack: () -> Unit,
  forceDark: Boolean = true,
  onToggleForceDark: (Boolean) -> Unit = {}
) {
  BackHandler { onNavigateBack() }
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  var pendingTheme by remember(currentTheme) { mutableStateOf(currentTheme) }

  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = "Theme Customization",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = tokens.textPrimary
            )
          },
          navigationIcon = {
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                onNavigateBack()
              },
              modifier = Modifier.testTag("btn_back_theme_selection")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = Color.White
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = tokens.textPrimary
          )
        )
      },
      bottomBar = {
        // Reference Image 3 Bottom Gradient Pill Button: "Apply Theme"
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .clip(RoundedCornerShape(50))
              .background(
                Brush.horizontalGradient(
                  listOf(
                    Color(0xFF00E5FF),
                    Color(0xFF38BDF8),
                    Color(0xFFA855F7),
                    Color(0xFFEC4899)
                  )
                )
              )
              .border(
                1.4.dp,
                Color.White.copy(alpha = 0.7f),
                RoundedCornerShape(50)
              )
              .clickable {
                onThemeSelected(pendingTheme)
              }
              .testTag("btn_apply_theme_customization"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "Apply Theme",
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp
              ),
              color = Color.White
            )
          }
        }
      },
      containerColor = Color.Transparent
    ) { innerPadding ->
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // 1. REFERENCE IMAGE 3 TOP SEGMENTED SWITCHER: Dark Mode | Light Mode
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(50))
              .background(Color(0xFF0E1636))
              .border(1.2.dp, Color(0xFF283A70), RoundedCornerShape(50))
              .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            // Dark Mode Pill
            Box(
              modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .clip(RoundedCornerShape(50))
                .background(
                  if (forceDark) {
                    Brush.horizontalGradient(
                      listOf(Color(0xFF2563EB), Color(0xFF00E5FF))
                    )
                  } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                  }
                )
                .clickable { onToggleForceDark(true) }
                .testTag("btn_theme_custom_dark"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Dark Mode",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = if (forceDark) Color.White else Color(0xFF93C5FD)
              )
            }

            // Light Mode Pill
            Box(
              modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .clip(RoundedCornerShape(50))
                .background(
                  if (!forceDark) {
                    Brush.horizontalGradient(
                      listOf(Color(0xFF00E5FF), Color(0xFFA855F7))
                    )
                  } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                  }
                )
                .clickable { onToggleForceDark(false) }
                .testTag("btn_theme_custom_light"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Light Mode",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = if (!forceDark) Color.White else Color(0xFF93C5FD)
              )
            }
          }
        }

        // 2. REFERENCE IMAGE 3 THREE MINIATURE PHONE PREVIEW CARDS
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            val previewThemes = listOf(
              AppTheme.CYBER_REACTOR,
              AppTheme.NEON_PHANTOM,
              AppTheme.HOLOGRAPHIC_BLUE
            )
            previewThemes.forEach { miniTheme ->
              val isMiniSelected = pendingTheme == miniTheme
              val miniTokens = miniTheme.toCyberTokens(darkTheme = forceDark)
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(150.dp)
                  .clip(RoundedCornerShape(20.dp))
                  .background(
                    Brush.verticalGradient(
                      listOf(miniTokens.background, miniTokens.surface)
                    )
                  )
                  .border(
                    width = if (isMiniSelected) 2.dp else 1.dp,
                    brush = if (isMiniSelected) {
                      Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFFEC4899)))
                    } else {
                      Brush.linearGradient(listOf(miniTokens.primary.copy(alpha = 0.45f), miniTokens.secondary.copy(alpha = 0.35f)))
                    },
                    shape = RoundedCornerShape(20.dp)
                  )
                  .clickable {
                    pendingTheme = miniTheme
                    onThemeSelected(miniTheme)
                  }
                  .padding(10.dp)
              ) {
                Column(
                  modifier = Modifier.fillMaxSize(),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.SpaceBetween
                ) {
                  // Mini top status bar
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Box(
                      modifier = Modifier
                        .size(width = 18.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(miniTokens.primary.copy(alpha = 0.7f))
                    )
                    Box(
                      modifier = Modifier
                        .size(width = 12.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(miniTokens.secondary.copy(alpha = 0.7f))
                    )
                  }

                  // Mini shield emblem
                  Box(
                    modifier = Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(miniTokens.primary.copy(alpha = 0.22f))
                      .border(1.2.dp, miniTokens.primary, CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.Shield,
                      contentDescription = null,
                      tint = miniTokens.primary,
                      modifier = Modifier.size(20.dp)
                    )
                  }

                  // Mini cards inside phone preview
                  Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                  ) {
                    Box(
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(miniTokens.primary.copy(alpha = 0.3f))
                    )
                    Box(
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(miniTokens.secondary.copy(alpha = 0.3f))
                    )
                  }
                }
              }
            }
          }
        }

        // 3. REFERENCE IMAGE 3 "Primary Color" CIRCULAR NEON SWATCHES
        item {
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = "Primary Color",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              val swatchItems = listOf(
                Pair(AppTheme.NEON_PHANTOM, listOf(Color(0xFFEC4899), Color(0xFFA855F7))),
                Pair(AppTheme.DARK_TITANIUM, listOf(Color(0xFFFBBF24), Color(0xFFF59E0B))),
                Pair(AppTheme.HOLOGRAPHIC_BLUE, listOf(Color(0xFF10B981), Color(0xFF00E5FF))),
                Pair(AppTheme.CYBER_REACTOR, listOf(Color(0xFF00E5FF), Color(0xFF3B82F6))),
                Pair(AppTheme.CRIMSON_SECURITY, listOf(Color(0xFFF43F5E), Color(0xFFA855F7)))
              )
              swatchItems.forEach { (swatchTheme, gradientColors) ->
                val isSelected = pendingTheme == swatchTheme
                Box(
                  modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(gradientColors))
                    .border(
                      width = if (isSelected) 2.5.dp else 1.2.dp,
                      color = if (isSelected) Color.White else Color.White.copy(alpha = 0.35f),
                      shape = CircleShape
                    )
                    .clickable {
                      pendingTheme = swatchTheme
                      onThemeSelected(swatchTheme)
                    },
                  contentAlignment = Alignment.Center
                ) {
                  if (isSelected) {
                    Icon(
                      imageVector = Icons.Default.Check,
                      contentDescription = "Selected Primary Color",
                      tint = Color.White,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                }
              }
            }
          }
        }

        // 4. ALL 5 THEME CARDS (Preserves theme_card_${theme.name} testTags)
        items(AppTheme.entries.toTypedArray()) { theme ->
          val isSelected = theme == currentTheme
          ThemePreviewCard(
            theme = theme,
            isSelected = isSelected,
            onClick = {
              pendingTheme = theme
              onThemeSelected(theme)
            }
          )
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
      }
    }
  }
}

@Composable
private fun ThemePreviewCard(
  theme: AppTheme,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  val tokens = LocalCyberThemeTokens.current
  val themeTokens = theme.toCyberTokens(darkTheme = true)

  val borderModifier = if (isSelected) {
    Modifier.border(1.8.dp, tokens.primary, RoundedCornerShape(22.dp))
  } else {
    Modifier
  }

  CyberCard(
    modifier = Modifier
      .fillMaxWidth()
      .then(borderModifier),
    onClick = onClick,
    testTag = "theme_card_${theme.name}"
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(theme.titleRes),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = tokens.textPrimary
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = stringResource(theme.descRes),
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textSecondary
          )
        }

        if (isSelected) {
          CyberBadge(
            text = stringResource(R.string.theme_active_badge),
            color = tokens.primary,
            showDot = true
          )
        } else {
          Box(
            modifier = Modifier
              .size(22.dp)
              .clip(CircleShape)
              .border(1.dp, tokens.surfaceBorder, CircleShape)
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(themeTokens.surfaceVariant.copy(alpha = 0.5f))
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "PALETTE",
          style = MaterialTheme.typography.labelSmall,
          color = tokens.textMuted
        )
        Spacer(modifier = Modifier.width(12.dp))
        ColorSwatch(color = themeTokens.background)
        Spacer(modifier = Modifier.width(8.dp))
        ColorSwatch(color = themeTokens.primary)
        Spacer(modifier = Modifier.width(8.dp))
        ColorSwatch(color = themeTokens.secondary)
        Spacer(modifier = Modifier.width(8.dp))
        ColorSwatch(color = themeTokens.tertiary)
      }
    }
  }
}

@Composable
private fun ColorSwatch(color: Color) {
  Box(
    modifier = Modifier
      .size(16.dp)
      .clip(CircleShape)
      .background(color)
      .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
  )
}
