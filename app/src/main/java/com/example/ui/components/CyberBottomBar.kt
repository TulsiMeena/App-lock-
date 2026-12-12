package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.navigation.Screen
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.rememberAppSoundPlayer

data class BottomNavItem(
  val route: String,
  val titleRes: Int,
  val icon: ImageVector,
  val testTag: String
)

val BottomNavItems = listOf(
  BottomNavItem(
    route = Screen.Dashboard.route,
    titleRes = R.string.nav_bottom_home,
    icon = Icons.Default.Home,
    testTag = "bottom_nav_home"
  ),
  BottomNavItem(
    route = Screen.AppSelection.route,
    titleRes = R.string.nav_bottom_apps,
    icon = Icons.Default.GridView,
    testTag = "bottom_nav_apps"
  ),
  BottomNavItem(
    route = Screen.AuthSettings.route,
    titleRes = R.string.nav_bottom_auth,
    icon = Icons.Default.Palette,
    testTag = "bottom_nav_auth"
  ),
  BottomNavItem(
    route = Screen.GeneralSettings.route,
    titleRes = R.string.nav_bottom_settings,
    icon = Icons.Default.Settings,
    testTag = "bottom_nav_settings"
  )
)

@Composable
fun CyberBottomNavigationBar(
  currentRoute: String?,
  onNavigateToTab: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val dockShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

  NavigationBar(
    modifier = modifier
      .fillMaxWidth()
      .clip(dockShape)
      .background(
        Brush.verticalGradient(
          colors = listOf(
            tokens.surfaceVariant.copy(alpha = 0.95f),
            tokens.surface.copy(alpha = 0.98f)
          )
        )
      )
      .border(
        width = 1.dp,
        brush = Brush.horizontalGradient(
          colors = listOf(
            tokens.primary.copy(alpha = 0.65f),
            tokens.secondary.copy(alpha = 0.55f),
            tokens.primary.copy(alpha = 0.65f)
          )
        ),
        shape = dockShape
      ),
    containerColor = Color.Transparent,
    tonalElevation = 0.dp
  ) {
    BottomNavItems.forEach { item ->
      val isSelected = currentRoute == item.route

      NavigationBarItem(
        selected = isSelected,
        onClick = {
          soundEngine.playNavTab(view)
          onNavigateToTab(item.route)
        },
        icon = {
          Icon(
            imageVector = item.icon,
            contentDescription = stringResource(item.titleRes)
          )
        },
        label = {
          Text(
            text = stringResource(item.titleRes),
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
          )
        },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = tokens.primary,
          selectedTextColor = tokens.primary,
          indicatorColor = tokens.primary.copy(alpha = 0.18f),
          unselectedIconColor = tokens.textSecondary,
          unselectedTextColor = tokens.textSecondary
        ),
        modifier = Modifier.testTag(item.testTag)
      )
    }
  }
}
