package com.example.ui.screens

import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.AppLockEnforcementEngine
import com.example.data.AuthRepository
import com.example.data.model.AppInfo
import com.example.data.model.AuthMethod
import com.example.ui.AppLockInterceptActivity
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberBottomNavigationBar
import com.example.ui.components.CyberButton
import com.example.ui.components.CyberCard
import com.example.ui.components.CyberReactorVisual
import com.example.ui.components.Pin3DStyle
import com.example.ui.navigation.Screen
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.StatusAlert
import com.example.ui.theme.StatusArmed
import com.example.ui.theme.StatusUnarmed
import com.example.ui.theme.rememberAppSoundPlayer
import com.example.ui.viewmodel.AppSelectionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSelectionScreen(
  onNavigateBack: () -> Unit,
  viewModel: AppSelectionViewModel = viewModel(),
  reducedMotion: Boolean = false,
  onNavigateToTab: ((String) -> Unit)? = null,
  onNavigateToAuthSettings: () -> Unit = {},
  onNavigateToPermissionsSetup: () -> Unit = {},
  onNavigateToPin3DStudio: () -> Unit = {}
) {
  BackHandler {
    viewModel.saveSelections(onSaved = onNavigateBack)
  }
  val context = LocalContext.current
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val global3DStyle by viewModel.globalPin3DStyle.collectAsStateWithLifecycle()
  val perApp3DStyles by viewModel.perAppPin3DStyles.collectAsStateWithLifecycle()
  val focusManager = LocalFocusManager.current

  val authRepository = remember { AuthRepository.getInstance(context) }
  val enforcementEngine = remember { AppLockEnforcementEngine.getInstance(context) }
  val authMethod by authRepository.authMethod.collectAsStateWithLifecycle()
  val permissionState by enforcementEngine.permissionState.collectAsStateWithLifecycle()

  var appFor3DStyleDialog by remember { mutableStateOf<AppInfo?>(null) }
  var showMissingAuthPromptForApp by remember { mutableStateOf<AppInfo?>(null) }

  if (showMissingAuthPromptForApp != null) {
    val targetApp = showMissingAuthPromptForApp!!
    AlertDialog(
      onDismissRequest = { showMissingAuthPromptForApp = null },
      title = {
        Text(
          text = "Set Master Lock for ${targetApp.name}",
          style = MaterialTheme.typography.titleMedium,
          color = tokens.textPrimary
        )
      },
      text = {
        Text(
          text = "${targetApp.name} is selected for protection! To activate the lock screen on this app, please set your Master PIN, Pattern, or Password first.",
          style = MaterialTheme.typography.bodyMedium,
          color = tokens.textSecondary
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showMissingAuthPromptForApp = null
            onNavigateToAuthSettings()
          },
          modifier = Modifier.testTag("btn_dialog_goto_setup_lock")
        ) {
          Text("Set Master Lock Now", color = tokens.primary)
        }
      },
      dismissButton = {
        TextButton(onClick = { showMissingAuthPromptForApp = null }) {
          Text("Later", color = tokens.textSecondary)
        }
      },
      containerColor = tokens.surface,
      shape = RoundedCornerShape(18.dp)
    )
  }

  if (appFor3DStyleDialog != null) {
    val targetApp = appFor3DStyleDialog!!
    val currentOverride = perApp3DStyles[targetApp.packageName]
    AlertDialog(
      onDismissRequest = { appFor3DStyleDialog = null },
      title = {
        Column {
          Text(
            text = "3D Lock UI for ${targetApp.name}",
            style = MaterialTheme.typography.titleMedium,
            color = tokens.textPrimary
          )
          Text(
            text = "Choose any of the 10 Realistic 3D Lock Screen Styles for this app",
            style = MaterialTheme.typography.labelSmall,
            color = tokens.primary
          )
        }
      },
      text = {
        LazyColumn(
          modifier = Modifier.height(340.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          item {
            val isUsingGlobal = currentOverride == null
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (isUsingGlobal) tokens.primary.copy(alpha = 0.18f) else tokens.surfaceVariant)
                .border(
                  width = 1.dp,
                  color = if (isUsingGlobal) tokens.primary else tokens.surfaceBorder,
                  shape = RoundedCornerShape(10.dp)
                )
                .clickable {
                  viewModel.setAppPin3DStyle(targetApp.packageName, null)
                  appFor3DStyleDialog = null
                }
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                tint = tokens.primary,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Use Global Default (${global3DStyle.title})",
                  style = MaterialTheme.typography.labelLarge,
                  color = tokens.textPrimary
                )
                Text(
                  text = global3DStyle.hindiSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = tokens.textSecondary
                )
              }
            }
          }

          items(Pin3DStyle.entries, key = { it.id }) { styleOption ->
            val isChosen = currentOverride == styleOption
            val accent = Color(styleOption.accentColorHex)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (isChosen) accent.copy(alpha = 0.2f) else tokens.surfaceVariant)
                .border(
                  width = if (isChosen) 1.5.dp else 1.dp,
                  color = if (isChosen) accent else tokens.surfaceBorder,
                  shape = RoundedCornerShape(10.dp)
                )
                .clickable {
                  viewModel.setAppPin3DStyle(targetApp.packageName, styleOption)
                  appFor3DStyleDialog = null
                }
                .padding(12.dp)
                .testTag("dialog_pick_3d_${styleOption.storageKey}"),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(accent.copy(alpha = 0.18f))
                  .border(1.dp, accent, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "#${styleOption.id}",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = accent
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = styleOption.title,
                  style = MaterialTheme.typography.labelLarge,
                  color = tokens.textPrimary
                )
                Text(
                  text = styleOption.hindiSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = accent
                )
              }
              if (isChosen) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = StatusArmed,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            appFor3DStyleDialog = null
            onNavigateToPin3DStudio()
          }
        ) {
          Text("Open Full 3D Studio", color = tokens.primary)
        }
      },
      dismissButton = {
        TextButton(onClick = { appFor3DStyleDialog = null }) {
          Text("Close", color = tokens.textSecondary)
        }
      },
      containerColor = tokens.surface,
      shape = RoundedCornerShape(18.dp)
    )
  }

  if (uiState.showClearConfirmation) {
    AlertDialog(
      onDismissRequest = { viewModel.dismissClearDialog() },
      title = {
        Text(
          text = stringResource(R.string.dialog_clear_title),
          style = MaterialTheme.typography.titleMedium,
          color = tokens.textPrimary
        )
      },
      text = {
        Text(
          text = stringResource(R.string.dialog_clear_desc),
          style = MaterialTheme.typography.bodyMedium,
          color = tokens.textSecondary
        )
      },
      confirmButton = {
        TextButton(
          onClick = { viewModel.confirmClearSelection() },
          modifier = Modifier.testTag("btn_confirm_clear_dialog")
        ) {
          Text(
            text = stringResource(R.string.dialog_clear_confirm),
            color = StatusAlert
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { viewModel.dismissClearDialog() }) {
          Text(
            text = stringResource(R.string.dialog_clear_cancel),
            color = tokens.textSecondary
          )
        }
      },
      containerColor = tokens.surface,
      shape = RoundedCornerShape(18.dp)
    )
  }

  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = "Select Apps",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = tokens.textPrimary
            )
          },
          navigationIcon = {
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                viewModel.saveSelections(onSaved = onNavigateBack)
              },
              modifier = Modifier.testTag("btn_back_app_selection")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = tokens.textPrimary
              )
            }
          },
          actions = {
            if (uiState.selectedCount > 0) {
              IconButton(
                onClick = {
                  soundEngine.playClick(view)
                  viewModel.requestClearSelection()
                },
                modifier = Modifier.testTag("btn_clear_selection")
              ) {
                Icon(
                  imageVector = Icons.Default.Clear,
                  contentDescription = "Clear Selection",
                  tint = StatusAlert
                )
              }
            }
            IconButton(
              onClick = {
                soundEngine.playClick(view)
                onNavigateToPin3DStudio()
              },
              modifier = Modifier.testTag("btn_open_3d_vault_from_apps")
            ) {
              Icon(
                imageVector = Icons.Default.ViewInAr,
                contentDescription = "3D Lock Styles",
                tint = tokens.primary
              )
            }
            if (!uiState.isLoading) {
              IconButton(
                onClick = {
                  soundEngine.playClick(view)
                  viewModel.loadApps()
                },
                modifier = Modifier.testTag("btn_refresh_apps")
              ) {
                Icon(
                  imageVector = Icons.Default.Refresh,
                  contentDescription = "Refresh installed apps",
                  tint = tokens.textSecondary
                )
              }
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = tokens.textPrimary
          )
        )
      },
      bottomBar = {
        Column(modifier = Modifier.fillMaxWidth()) {
          // Bottom Floating Glass Bar matching Reference Image 1:
          // Left: "Selected Apps: X" | Right: "Next ->" pill button
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp)
              .then(if (onNavigateToTab == null) Modifier.navigationBarsPadding() else Modifier)
          ) {
            CyberCard(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(22.dp)
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Selected Apps: ${uiState.selectedCount}",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = tokens.textPrimary
                )

                val pillGradient = Brush.horizontalGradient(
                  colors = listOf(
                    Color(0xFF00E5FF),
                    Color(0xFF6366F1),
                    Color(0xFFD946EF)
                  )
                )
                Box(
                  modifier = Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(50))
                    .background(pillGradient)
                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(50))
                    .clickable {
                      viewModel.saveSelections(onSaved = onNavigateBack)
                    }
                    .padding(horizontal = 22.dp)
                    .testTag("btn_save_selection"),
                  contentAlignment = Alignment.Center
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                      text = "Next",
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }
              }
            }
          }

          if (onNavigateToTab != null) {
            CyberBottomNavigationBar(
              currentRoute = Screen.AppSelection.route,
              onNavigateToTab = { route ->
                viewModel.saveSelections(onSaved = { onNavigateToTab(route) })
              }
            )
          }
        }
      },
      containerColor = Color.Transparent
    ) { innerPadding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        // =========================================================================
        // 1. SEARCH BAR & SELECT ALL ROW (Reference Image 1)
        // =========================================================================
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            placeholder = {
              Text(
                text = "Search apps...",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textMuted
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = tokens.primary
              )
            },
            trailingIcon = {
              if (uiState.searchQuery.isNotEmpty()) {
                IconButton(onClick = {
                  soundEngine.playClick(view)
                  viewModel.onSearchQueryChange("")
                }) {
                  Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear search",
                    tint = tokens.textMuted
                  )
                }
              }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            colors = OutlinedTextFieldDefaults.colors(
              focusedTextColor = tokens.textPrimary,
              unfocusedTextColor = tokens.textPrimary,
              focusedContainerColor = tokens.surface.copy(alpha = 0.85f),
              unfocusedContainerColor = tokens.surface.copy(alpha = 0.75f),
              focusedBorderColor = tokens.primary,
              unfocusedBorderColor = tokens.surfaceBorder,
              cursorColor = tokens.primary
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .weight(1f)
              .testTag("input_search_apps")
          )

          // Select All Checkbox Pill (Reference Image 1)
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(14.dp))
              .background(tokens.surface.copy(alpha = 0.8f))
              .border(1.dp, tokens.primary.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
              .clickable { viewModel.selectAllVisible() }
              .padding(horizontal = 12.dp, vertical = 14.dp)
              .testTag("btn_select_all"),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = if (uiState.areAllVisibleSelected) {
                Icons.Default.CheckBox
              } else {
                Icons.Default.CheckBoxOutlineBlank
              },
              contentDescription = null,
              tint = tokens.primary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Select All",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = tokens.textPrimary
            )
          }
        }

        // =========================================================================
        // 2. COMPACT READINESS & 3D STYLE BANNER
        // =========================================================================
        val isAuthReady = authMethod != AuthMethod.NONE
        val isServiceReady = permissionState.isPrimaryEnforcementActive
        if (!isAuthReady || !isServiceReady) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            if (!isAuthReady) {
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(StatusAlert.copy(alpha = 0.18f))
                  .border(1.dp, StatusAlert, RoundedCornerShape(10.dp))
                  .clickable { onNavigateToAuthSettings() }
                  .padding(horizontal = 10.dp, vertical = 8.dp)
                  .testTag("btn_banner_setup_master_lock"),
                contentAlignment = Alignment.Center
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = StatusAlert,
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "Set Master Lock Method",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = StatusAlert
                  )
                }
              }
            } else {
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(tokens.primary.copy(alpha = 0.16f))
                  .border(1.dp, tokens.primary, RoundedCornerShape(10.dp))
                  .clickable { onNavigateToPermissionsSetup() }
                  .padding(horizontal = 10.dp, vertical = 8.dp)
                  .testTag("btn_banner_enable_os_service"),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "Enable OS Auto-Intercept",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = tokens.primary
                )
              }
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(tokens.surfaceVariant)
                .border(1.dp, tokens.primary.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .clickable { onNavigateToPin3DStudio() }
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("btn_banner_open_3d_vault"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "3D Styles",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tokens.primary
              )
            }
          }
        }

        // =========================================================================
        // 3. INSTALLED APPS 3-COLUMN GRID (Reference Image 1, 2, 3)
        // =========================================================================
        when {
          uiState.isLoading -> {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CyberReactorVisual(
                  modifier = Modifier.size(80.dp),
                  reducedMotion = reducedMotion
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                  text = stringResource(R.string.state_loading_apps),
                  style = MaterialTheme.typography.bodyMedium,
                  color = tokens.textSecondary
                )
              }
            }
          }

          uiState.errorMessage != null -> {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
              contentAlignment = Alignment.Center
            ) {
              CyberCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = StatusAlert,
                    modifier = Modifier.size(36.dp)
                  )
                  Spacer(modifier = Modifier.height(12.dp))
                  Text(
                    text = uiState.errorMessage ?: "Unknown error",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textPrimary
                  )
                  Spacer(modifier = Modifier.height(16.dp))
                  CyberButton(
                    text = "Retry",
                    icon = Icons.Default.Refresh,
                    onClick = { viewModel.loadApps() }
                  )
                }
              }
            }
          }

          uiState.filteredApps.isEmpty() -> {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                  modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(tokens.surfaceVariant)
                    .border(1.dp, tokens.surfaceBorder, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = tokens.textMuted,
                    modifier = Modifier.size(28.dp)
                  )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                  text = if (uiState.searchQuery.isNotEmpty()) {
                    stringResource(R.string.state_empty_search, uiState.searchQuery)
                  } else {
                    stringResource(R.string.state_empty_installed)
                  },
                  style = MaterialTheme.typography.bodyMedium,
                  color = tokens.textMuted
                )
              }
            }
          }

          else -> {
            LazyVerticalGrid(
              columns = GridCells.Fixed(3),
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
              contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              items(
                items = uiState.filteredApps,
                key = { it.packageName }
              ) { app ->
                val isSelected = uiState.selectedPackages.contains(app.packageName)
                val effectiveStyle = perApp3DStyles[app.packageName] ?: global3DStyle
                val hasCustomStyle = perApp3DStyles.containsKey(app.packageName)

                AppGridTileCard(
                  app = app,
                  isSelected = isSelected,
                  effective3DStyle = effectiveStyle,
                  hasCustom3DStyle = hasCustomStyle,
                  onToggle = {
                    val wasSelected = isSelected
                    viewModel.toggleAppSelection(app.packageName)
                    if (!wasSelected && authMethod == AuthMethod.NONE) {
                      showMissingAuthPromptForApp = app
                    }
                  },
                  onPick3DStyle = {
                    if (!isSelected) {
                      viewModel.toggleAppSelection(app.packageName)
                    }
                    appFor3DStyleDialog = app
                  },
                  onTestLockNow = {
                    if (!isSelected) {
                      viewModel.toggleAppSelection(app.packageName)
                    }
                    if (authMethod == AuthMethod.NONE) {
                      showMissingAuthPromptForApp = app
                    } else {
                      val intent = Intent(context, AppLockInterceptActivity::class.java).apply {
                        putExtra(AppLockInterceptActivity.EXTRA_LOCKED_PACKAGE, app.packageName)
                      }
                      context.startActivity(intent)
                    }
                  }
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AppGridTileCard(
  app: AppInfo,
  isSelected: Boolean,
  effective3DStyle: Pin3DStyle,
  hasCustom3DStyle: Boolean,
  onToggle: () -> Unit,
  onPick3DStyle: () -> Unit,
  onTestLockNow: () -> Unit
) {
  val tokens = LocalCyberThemeTokens.current
  val tileShape = RoundedCornerShape(18.dp)

  val borderBrush = if (isSelected) {
    Brush.linearGradient(
      colors = listOf(Color(0xFF00E5FF), Color(0xFF3B82F6), Color(0xFFA855F7))
    )
  } else {
    Brush.linearGradient(
      colors = listOf(
        tokens.surfaceBorder.copy(alpha = 0.65f),
        tokens.surfaceBorder.copy(alpha = 0.35f)
      )
    )
  }

  CyberCard(
    modifier = Modifier.fillMaxWidth(),
    shape = tileShape,
    borderBrush = borderBrush,
    borderWidth = if (isSelected) 1.6.dp else 1.dp,
    onClick = onToggle,
    testTag = "app_item_${app.packageName}"
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp)
    ) {
      // Top-right selection badge (Glowing Blue Checkmark Circle from Reference Image 1)
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .size(22.dp)
          .clip(CircleShape)
          .background(
            if (isSelected) Color(0xFF2563EB) else tokens.surfaceVariant.copy(alpha = 0.6f)
          )
          .border(
            width = 1.dp,
            color = if (isSelected) Color(0xFF60A5FA) else tokens.surfaceBorder,
            shape = CircleShape
          )
          .clickable { onToggle() }
          .testTag("checkbox_${app.packageName}"),
        contentAlignment = Alignment.Center
      ) {
        if (isSelected) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Selected",
            tint = Color.White,
            modifier = Modifier.size(14.dp)
          )
        }
      }

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        AppIconImage(
          icon = app.icon,
          contentDescription = app.name,
          modifier = Modifier.size(52.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = app.name,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
          color = tokens.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center
        )

        if (isSelected) {
          Spacer(modifier = Modifier.height(6.dp))
          val styleAccent = Color(effective3DStyle.accentColorHex)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(styleAccent.copy(alpha = 0.2f))
                .border(0.8.dp, styleAccent, RoundedCornerShape(6.dp))
                .clickable(onClick = onPick3DStyle)
                .padding(vertical = 3.dp)
                .testTag("btn_app_3d_style_${app.packageName}"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = if (hasCustom3DStyle) "3D*" else "3D",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold
                ),
                color = styleAccent
              )
            }
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(StatusArmed.copy(alpha = 0.2f))
                .border(0.8.dp, StatusArmed, RoundedCornerShape(6.dp))
                .clickable(onClick = onTestLockNow)
                .padding(vertical = 3.dp)
                .testTag("btn_app_lock_now_${app.packageName}"),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Test Lock",
                tint = StatusArmed,
                modifier = Modifier.size(12.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AppIconImage(
  icon: Drawable?,
  contentDescription: String?,
  modifier: Modifier = Modifier
) {
  val tokens = LocalCyberThemeTokens.current
  if (icon != null) {
    val bitmap = remember(icon) {
      try {
        icon.toBitmap(width = 112, height = 112)
      } catch (_: Exception) {
        null
      }
    }
    if (bitmap != null) {
      Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = contentDescription,
        modifier = modifier
          .clip(RoundedCornerShape(14.dp))
      )
      return
    }
  }

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(
        Brush.linearGradient(
          colors = listOf(Color(0xFF2563EB), Color(0xFF7C3AED))
        )
      )
      .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = Icons.Default.Apps,
      contentDescription = contentDescription,
      tint = Color.White,
      modifier = Modifier.size(28.dp)
    )
  }
}
