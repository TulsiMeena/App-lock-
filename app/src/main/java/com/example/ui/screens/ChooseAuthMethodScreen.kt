package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Pattern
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CosmicGlassBackground
import com.example.ui.components.CyberCard
import com.example.ui.theme.LocalCyberThemeTokens
import com.example.ui.theme.rememberAppSoundPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseAuthMethodScreen(
  onSelectPin: () -> Unit,
  onSelectPassword: () -> Unit,
  onSelectPattern: () -> Unit,
  onNavigateBack: () -> Unit
) {
  BackHandler { onNavigateBack() }
  val context = androidx.compose.ui.platform.LocalContext.current
  val tokens = LocalCyberThemeTokens.current
  val (soundEngine, view) = rememberAppSoundPlayer()
  val advancedLockRepo = androidx.compose.runtime.remember {
    com.example.ui.components.AdvancedLockTypeRepository.getInstance(context)
  }
  var activeAdvLock by androidx.compose.runtime.remember {
    androidx.compose.runtime.mutableStateOf(advancedLockRepo.activeAdvancedLockType.value)
  }
  var modalAdvLock by androidx.compose.runtime.remember {
    androidx.compose.runtime.mutableStateOf<com.example.ui.components.AdvancedLockType?>(null)
  }

  if (modalAdvLock != null) {
    com.example.ui.components.AdvancedLockSetupAndPreviewDialog(
      lockType = modalAdvLock!!,
      onDismiss = { modalAdvLock = null },
      onActivated = { activated ->
        activeAdvLock = activated
      }
    )
  }

  CosmicGlassBackground {
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = stringResource(R.string.choose_auth_title),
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
              modifier = Modifier.testTag("btn_back_choose_auth")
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
      containerColor = Color.Transparent
    ) { innerPadding ->
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        item {
          CyberCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "LOCK TYPES & SECURITY",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = tokens.primary
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = stringResource(R.string.choose_auth_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textSecondary
              )
            }
          }
        }

        item {
          AuthOptionCard(
            title = stringResource(R.string.pin_title),
            description = stringResource(R.string.pin_desc),
            icon = Icons.Default.Dialpad,
            onClick = {
              advancedLockRepo.clearActiveAdvancedLockType()
              onSelectPin()
            },
            testTag = "opt_choose_pin"
          )
        }

        item {
          AuthOptionCard(
            title = stringResource(R.string.password_title),
            description = stringResource(R.string.password_desc),
            icon = Icons.Default.Password,
            onClick = {
              advancedLockRepo.clearActiveAdvancedLockType()
              onSelectPassword()
            },
            testTag = "opt_choose_password"
          )
        }

        item {
          AuthOptionCard(
            title = stringResource(R.string.pattern_title),
            description = stringResource(R.string.pattern_desc),
            icon = Icons.Default.Pattern,
            onClick = {
              advancedLockRepo.clearActiveAdvancedLockType()
              onSelectPattern()
            },
            testTag = "opt_choose_pattern"
          )
        }

        item {
          Text(
            text = "12 ADVANCED LOCK TYPES",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = Color(0xFFFFDF73)
          )
        }

        val all12 = com.example.ui.components.AdvancedLockType.entries
        items(all12.size) { idx ->
          val advType = all12[idx]
          com.example.ui.components.AdvancedLockTypeCard(
            lockType = advType,
            isActive = activeAdvLock == advType,
            secretHint = advancedLockRepo.getSecretHintDisplay(advType),
            onConfigureAndActivate = { modalAdvLock = advType },
            onQuickActivateDefault = {
              advancedLockRepo.setActiveAdvancedLockType(advType, ensureMasterArmed = true)
              activeAdvLock = advType
              onNavigateBack()
            }
          )
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
      }
    }
  }
}

@Composable
private fun AuthOptionCard(
  title: String,
  description: String,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String
) {
  val tokens = LocalCyberThemeTokens.current
  CyberCard(
    modifier = Modifier.fillMaxWidth(),
    onClick = onClick,
    testTag = testTag
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(CircleShape)
          .background(tokens.primary.copy(alpha = 0.15f))
          .border(1.dp, tokens.secondary.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = tokens.secondary,
          modifier = Modifier.size(24.dp)
        )
      }

      Spacer(modifier = Modifier.width(16.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = tokens.textPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = description,
          style = MaterialTheme.typography.bodySmall,
          color = tokens.textSecondary
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = tokens.secondary,
        modifier = Modifier.size(18.dp)
      )
    }
  }
}
