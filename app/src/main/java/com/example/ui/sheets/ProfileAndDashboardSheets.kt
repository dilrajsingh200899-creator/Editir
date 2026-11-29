package com.example.ui.sheets

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CreatorProfileEntity
import com.example.ui.CurvePreset
import com.example.ui.components.InteractiveGraphBuilderCanvas
import com.example.ui.components.MediaImage
import com.example.ui.theme.LocalIgColors
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileSheet(
  profile: CreatorProfileEntity,
  onPickAvatar: (android.net.Uri, (String) -> Unit) -> Unit,
  onSave: (CreatorProfileEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  val igColors = LocalIgColors.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var username by remember(profile) { mutableStateOf(profile.username) }
  var fullName by remember(profile) { mutableStateOf(profile.fullName) }
  var category by remember(profile) { mutableStateOf(profile.categoryLabel) }
  var bio by remember(profile) { mutableStateOf(profile.bio) }
  var link by remember(profile) { mutableStateOf(profile.websiteLink) }
  var avatarPath by remember(profile) { mutableStateOf(profile.avatarPath) }
  var postsStr by remember(profile) { mutableStateOf(profile.postsCount.toString()) }
  var followersStr by remember(profile) { mutableStateOf(profile.followersCount.toString()) }
  var followingStr by remember(profile) { mutableStateOf(profile.followingCount.toString()) }
  var isVerified by remember(profile) { mutableStateOf(profile.isVerified) }
  var hasStoryRing by remember(profile) { mutableStateOf(profile.hasStoryRing) }

  val avatarPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        onPickAvatar(uri) { savedPath -> avatarPath = savedPath }
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = igColors.surface,
    contentColor = igColors.textPrimary,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Edit profile",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        MediaImage(
          path = avatarPath,
          contentDescription = "Profile photo",
          modifier = Modifier.size(64.dp).clip(CircleShape),
        )
        OutlinedButton(
          onClick = {
            avatarPicker.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          }
        ) {
          Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Change profile photo")
        }
      }

      OutlinedTextField(
        value = username,
        onValueChange = { username = it },
        label = { Text("Username") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("edit_username_input"),
      )
      OutlinedTextField(
        value = fullName,
        onValueChange = { fullName = it },
        label = { Text("Name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = category,
        onValueChange = { category = it },
        label = { Text("Category (e.g. Digital creator)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = bio,
        onValueChange = { bio = it },
        label = { Text("Bio") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = link,
        onValueChange = { link = it },
        label = { Text("External link") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = postsStr,
          onValueChange = { postsStr = it.filter(Char::isDigit) },
          label = { Text("Posts") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = followersStr,
          onValueChange = { followersStr = it.filter(Char::isDigit) },
          label = { Text("Followers") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f).testTag("edit_followers_input"),
        )
        OutlinedTextField(
          value = followingStr,
          onValueChange = { followingStr = it.filter(Char::isDigit) },
          label = { Text("Following") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Verified badge", style = MaterialTheme.typography.bodyLarge)
        Switch(checked = isVerified, onCheckedChange = { isVerified = it })
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Active story ring", style = MaterialTheme.typography.bodyLarge)
        Switch(checked = hasStoryRing, onCheckedChange = { hasStoryRing = it })
      }

      Button(
        onClick = {
          onSave(
            profile.copy(
              username = username.trim().ifEmpty { profile.username },
              fullName = fullName.trim().ifEmpty { profile.fullName },
              categoryLabel = category.trim(),
              bio = bio.trim(),
              websiteLink = link.trim(),
              avatarPath = avatarPath,
              postsCount = postsStr.toLongOrNull() ?: profile.postsCount,
              followersCount = followersStr.toLongOrNull() ?: profile.followersCount,
              followingCount = followingStr.toLongOrNull() ?: profile.followingCount,
              isVerified = isVerified,
              hasStoryRing = hasStoryRing,
            )
          )
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = igColors.blue),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_profile_button"),
      ) {
        Text("Save changes", color = Color.White, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDashboardSheet(
  profile: CreatorProfileEntity,
  onSave: (CreatorProfileEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  val igColors = LocalIgColors.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var reachStr by remember(profile) { mutableStateOf(profile.reach30d.toString()) }
  var engagedStr by remember(profile) { mutableStateOf(profile.engaged30d.toString()) }
  var visitsStr by remember(profile) { mutableStateOf(profile.profileVisits30d.toString()) }
  var tapsStr by remember(profile) { mutableStateOf(profile.externalLinkTaps30d.toString()) }
  var reachGrowthStr by remember(profile) { mutableStateOf(profile.reachGrowthPct.toString()) }
  var nonFollowersPct by remember(profile) { mutableFloatStateOf(profile.nonFollowersReachPct) }
  var reachPoints by
    remember(profile) { mutableStateOf(Formatters.parseFloatList(profile.reachTrendCsv, 12)) }
  var barPoints by
    remember(profile) { mutableStateOf(Formatters.parseFloatList(profile.followerGrowthCsv, 7)) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = igColors.surface,
    contentColor = igColors.textPrimary,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Customize Account Insights",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = reachStr,
          onValueChange = { reachStr = it.filter(Char::isDigit) },
          label = { Text("30d Views / Reach") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = engagedStr,
          onValueChange = { engagedStr = it.filter(Char::isDigit) },
          label = { Text("30d Interactions") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = visitsStr,
          onValueChange = { visitsStr = it.filter(Char::isDigit) },
          label = { Text("Profile visits") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = tapsStr,
          onValueChange = { tapsStr = it.filter(Char::isDigit) },
          label = { Text("Link taps") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }

      OutlinedTextField(
        value = reachGrowthStr,
        onValueChange = { reachGrowthStr = it },
        label = { Text("Views growth % (e.g. 38.4)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Non-followers share", style = MaterialTheme.typography.bodyMedium)
          Text(
            Formatters.formatPercent(nonFollowersPct),
            style = MaterialTheme.typography.labelLarge,
            color = igColors.violet,
          )
        }
        Slider(
          value = nonFollowersPct,
          onValueChange = { nonFollowersPct = it },
          valueRange = 5f..98f,
          colors = SliderDefaults.colors(thumbColor = igColors.magenta, activeTrackColor = igColors.magenta),
        )
      }

      Text("Views over time graph", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      InteractiveGraphBuilderCanvas(
        points = reachPoints,
        onPointsChanged = { reachPoints = it },
        lineColorStart = igColors.magenta,
        lineColorEnd = igColors.violet,
        presets =
          listOf(
            "Viral" to CurvePreset.VIRAL_SPIKE.points,
            "Climb" to CurvePreset.STEADY_CLIMB.points,
            "Wave" to CurvePreset.ALGORITHM_WAVE.points,
            "Peak" to CurvePreset.EARLY_PEAK.points,
          ),
      )

      Text("7-day follower growth bars", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      InteractiveGraphBuilderCanvas(
        points = barPoints,
        onPointsChanged = { barPoints = it },
        lineColorStart = igColors.blue,
        lineColorEnd = igColors.violet,
      )

      Button(
        onClick = {
          onSave(
            profile.copy(
              reach30d = reachStr.toLongOrNull() ?: profile.reach30d,
              engaged30d = engagedStr.toLongOrNull() ?: profile.engaged30d,
              profileVisits30d = visitsStr.toLongOrNull() ?: profile.profileVisits30d,
              externalLinkTaps30d = tapsStr.toLongOrNull() ?: profile.externalLinkTaps30d,
              reachGrowthPct = reachGrowthStr.toFloatOrNull() ?: profile.reachGrowthPct,
              nonFollowersReachPct = nonFollowersPct,
              reachTrendCsv = Formatters.encodeFloatList(reachPoints),
              followerGrowthCsv = Formatters.encodeFloatList(barPoints),
            )
          )
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = igColors.blue),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp),
      ) {
        Text("Apply dashboard insights", color = Color.White, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSwitcherSheet(
  profiles: List<CreatorProfileEntity>,
  onSwitchProfile: (Long) -> Unit,
  onDeleteProfile: (Long) -> Unit,
  onAddAccount: () -> Unit,
  onEditActiveProfile: () -> Unit,
  onDismiss: () -> Unit,
) {
  val igColors = LocalIgColors.current

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = igColors.surface,
    contentColor = igColors.textPrimary,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 26.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      profiles.forEach { item ->
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                onSwitchProfile(item.id)
                onDismiss()
              }
              .padding(horizontal = 8.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            MediaImage(
              path = item.avatarPath,
              contentDescription = item.username,
              modifier = Modifier.size(46.dp).clip(CircleShape),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = item.username,
                style = MaterialTheme.typography.titleSmall,
                color = igColors.textPrimary,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = "${Formatters.formatCompact(item.followersCount)} followers",
                style = MaterialTheme.typography.bodySmall,
                color = igColors.textSecondary,
              )
            }
          }

          if (item.isActive) {
            Box(
              modifier =
                Modifier.size(22.dp).clip(CircleShape).background(igColors.blue),
              contentAlignment = Alignment.Center,
            ) {
              Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.White))
            }
          } else if (profiles.size > 1) {
            Text(
              text = "Remove",
              style = MaterialTheme.typography.labelMedium,
              color = igColors.heartRed,
              modifier =
                Modifier.clickable { onDeleteProfile(item.id) }.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      HorizontalDivider(thickness = 0.5.dp, color = igColors.divider)

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .testTag("add_instagram_account_row")
            .clickable {
              onDismiss()
              onAddAccount()
            }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(46.dp).clip(CircleShape).background(igColors.surfaceElevated),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.AddBox,
            contentDescription = null,
            tint = igColors.textPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
          text = "Add Instagram account",
          style = MaterialTheme.typography.titleSmall,
          color = igColors.textPrimary,
          fontWeight = FontWeight.SemiBold,
        )
      }

      MenuSheetRow(
        icon = Icons.Outlined.Edit,
        label = "Edit current profile",
        onClick = {
          onDismiss()
          onEditActiveProfile()
        },
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProfileSheet(
  onPickAvatar: (android.net.Uri, (String) -> Unit) -> Unit,
  onCreateProfile: (
    username: String,
    fullName: String,
    category: String,
    bio: String,
    websiteLink: String,
    avatarPath: String,
    postsCount: Long,
    followersCount: Long,
    followingCount: Long,
    isVerified: Boolean,
    includeStarterReels: Boolean,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  val igColors = LocalIgColors.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var username by remember { mutableStateOf("") }
  var fullName by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("Digital creator") }
  var bio by remember { mutableStateOf("") }
  var link by remember { mutableStateOf("") }
  var avatarPath by remember { mutableStateOf("res:avatar") }
  var postsStr by remember { mutableStateOf("24") }
  var followersStr by remember { mutableStateOf("45200") }
  var followingStr by remember { mutableStateOf("210") }
  var isVerified by remember { mutableStateOf(false) }
  var includeStarterReels by remember { mutableStateOf(true) }

  val avatarPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        onPickAvatar(uri) { savedPath -> avatarPath = savedPath }
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = igColors.surface,
    contentColor = igColors.textPrimary,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = "Add Your Instagram Profile",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        MediaImage(
          path = avatarPath,
          contentDescription = "New profile photo",
          modifier = Modifier.size(64.dp).clip(CircleShape),
        )
        OutlinedButton(
          onClick = {
            avatarPicker.launch(
              PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
          }
        ) {
          Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Choose profile photo")
        }
      }

      OutlinedTextField(
        value = username,
        onValueChange = { username = it },
        label = { Text("Instagram Username") },
        placeholder = { Text("e.g. dilraj.creates") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("new_profile_username_input"),
      )
      OutlinedTextField(
        value = fullName,
        onValueChange = { fullName = it },
        label = { Text("Full Name") },
        placeholder = { Text("e.g. Dilraj Singh") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = category,
        onValueChange = { category = it },
        label = { Text("Category") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = bio,
        onValueChange = { bio = it },
        label = { Text("Bio") },
        minLines = 2,
        maxLines = 4,
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = link,
        onValueChange = { link = it },
        label = { Text("Website / YouTube link (optional)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = postsStr,
          onValueChange = { postsStr = it.filter(Char::isDigit) },
          label = { Text("Posts") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = followersStr,
          onValueChange = { followersStr = it.filter(Char::isDigit) },
          label = { Text("Followers") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
          value = followingStr,
          onValueChange = { followingStr = it.filter(Char::isDigit) },
          label = { Text("Following") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Verified badge", style = MaterialTheme.typography.bodyLarge)
        Switch(checked = isVerified, onCheckedChange = { isVerified = it })
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Include starter reels (editable)", style = MaterialTheme.typography.bodyLarge)
        Switch(checked = includeStarterReels, onCheckedChange = { includeStarterReels = it })
      }

      Button(
        onClick = {
          onCreateProfile(
            username,
            fullName,
            category,
            bio,
            link,
            avatarPath,
            postsStr.toLongOrNull() ?: 24L,
            followersStr.toLongOrNull() ?: 45200L,
            followingStr.toLongOrNull() ?: 210L,
            isVerified,
            includeStarterReels,
          )
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(containerColor = igColors.blue),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_profile_confirm_button"),
      ) {
        Text("Add & switch to profile", color = Color.White, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuAndAppearanceSheet(
  isDarkMode: Boolean,
  onToggleTheme: () -> Unit,
  onOpenDashboard: () -> Unit,
  onOpenAccountSwitcher: () -> Unit,
  onEditProfile: () -> Unit,
  onAddReel: () -> Unit,
  onResetDefaults: () -> Unit,
  onDismiss: () -> Unit,
) {
  val igColors = LocalIgColors.current
  var showGuide by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = igColors.surface,
    contentColor = igColors.textPrimary,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 26.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      MenuSheetRow(
        icon = Icons.AutoMirrored.Filled.TrendingUp,
        label = "Insights & Professional dashboard",
        onClick = {
          onDismiss()
          onOpenDashboard()
        },
      )
      MenuSheetRow(
        icon = Icons.Outlined.PhotoLibrary,
        label = "Switch or add Instagram account",
        onClick = {
          onDismiss()
          onOpenAccountSwitcher()
        },
      )
      MenuSheetRow(
        icon = Icons.Outlined.Edit,
        label = "Edit profile & follower counts",
        onClick = {
          onDismiss()
          onEditProfile()
        },
      )
      MenuSheetRow(
        icon = Icons.Outlined.AddBox,
        label = "Add video / reel with custom insights",
        onClick = {
          onDismiss()
          onAddReel()
        },
      )
      MenuSheetRow(
        icon = if (isDarkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
        label = if (isDarkMode) "Switch to Light appearance" else "Switch to Dark appearance",
        onClick = {
          onToggleTheme()
          onDismiss()
        },
      )
      MenuSheetRow(
        icon = Icons.AutoMirrored.Outlined.HelpOutline,
        label = "Quick editor shortcuts",
        onClick = { showGuide = !showGuide },
      )
      if (showGuide) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 8.dp, vertical = 6.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(igColors.surfaceElevated)
              .padding(12.dp)
        ) {
          Text(
            text =
              "• Tap your username at the top to switch or add your own Instagram account.\n" +
                "• Tap 'Edit profile' or long-press your bio/stats to edit followers & avatar.\n" +
                "• Long-press any Reel on your grid, or tap '•••' inside Reel Insights to edit views, retention curves & graphs.",
            style = MaterialTheme.typography.bodySmall,
            color = igColors.textSecondary,
          )
        }
      }
      HorizontalDivider(thickness = 0.5.dp, color = igColors.divider, modifier = Modifier.padding(vertical = 4.dp))
      MenuSheetRow(
        icon = Icons.Outlined.RestartAlt,
        label = "Reset to sample creator data",
        tint = igColors.heartRed,
        onClick = {
          onResetDefaults()
          onDismiss()
        },
      )
    }
  }
}

@Composable
private fun MenuSheetRow(
  icon: ImageVector,
  label: String,
  tint: Color? = null,
  onClick: () -> Unit,
) {
  val igColors = LocalIgColors.current
  val effectiveTint = tint ?: igColors.textPrimary
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 13.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = effectiveTint, modifier = Modifier.size(22.dp))
    Spacer(modifier = Modifier.width(14.dp))
    Text(text = label, style = MaterialTheme.typography.bodyLarge, color = effectiveTint)
  }
}
