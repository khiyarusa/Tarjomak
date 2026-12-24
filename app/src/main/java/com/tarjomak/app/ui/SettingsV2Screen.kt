package com.tarjomak.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R
import com.tarjomak.app.data.SettingsStore
import com.tarjomak.app.ui.ds2.DsButton
import com.tarjomak.app.ui.ds2.DsButtonKind

@Composable
fun SettingsV2Screen(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    reducedMotion: Boolean,
    onReducedMotionChange: (Boolean) -> Unit,
    highContrast: Boolean,
    onHighContrastChange: (Boolean) -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenBatch: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenOnline: () -> Unit,
) {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    var query by remember { mutableStateOf("") }
    var helpOpen by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var historyEnabled by remember { mutableStateOf(store.historyEnabled) }
    var saveImages by remember { mutableStateOf(store.saveImagesInHistory) }
    var biometricLock by remember { mutableStateOf(store.biometricLock) }
    var hapticsEnabled by remember { mutableStateOf(store.hapticsEnabled) }

    if (helpOpen) {
        HelpScreen(onClose = { helpOpen = false })
        return
    }

    fun show(vararg texts: String): Boolean = SettingsSearch.matches(query, *texts)

    val showLanguages = show(
        stringResource(R.string.settings_section_languages),
        stringResource(R.string.settings_language),
        stringResource(R.string.settings_language_desc),
    )
    val showAccessibility = show(
        stringResource(R.string.settings_section_accessibility),
        stringResource(R.string.settings_appearance),
        stringResource(R.string.settings_reduced_motion),
        stringResource(R.string.settings_high_contrast),
        stringResource(R.string.settings_motion),
        stringResource(R.string.settings_haptics),
        stringResource(R.string.settings_haptics_desc),
    )
    val showScreenshot = show(
        stringResource(R.string.settings_screenshot_suggestion),
        stringResource(R.string.home_suggestion_title),
    )
    val showStorage = show(
        stringResource(R.string.settings_section_storage),
        stringResource(R.string.settings_models),
        stringResource(R.string.action_import_pack),
    )
    val showPrivacy = show(
        stringResource(R.string.settings_section_privacy),
        stringResource(R.string.settings_privacy),
        stringResource(R.string.settings_privacy_history),
        stringResource(R.string.settings_biometric),
        stringResource(R.string.settings_save_images),
    )
    val showTranslation = show(
        stringResource(R.string.settings_section_translation),
        stringResource(R.string.direction_en_fa),
        stringResource(R.string.online_title),
        stringResource(R.string.action_batch_import),
    )
    val showAdvanced = show(
        stringResource(R.string.settings_section_advanced),
        stringResource(R.string.settings_help),
        stringResource(R.string.settings_component_gallery),
        stringResource(R.string.settings_replay_onboarding),
    )
    val showAbout = show(
        stringResource(R.string.settings_section_about),
        stringResource(R.string.settings_about),
        stringResource(R.string.settings_about_licenses),
        stringResource(R.string.about_creator),
    )
    val anySectionVisible = showLanguages || showAccessibility || showScreenshot || showStorage ||
        showPrivacy || showTranslation || showAdvanced || showAbout

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.settings_search_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        if (!anySectionVisible) {
            Text(
                text = stringResource(R.string.settings_no_results),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (showLanguages) {
            SectionHeader(stringResource(R.string.settings_section_languages))
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.settings_language_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    AppLanguage.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLanguageChange(option) }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = option == language, onClick = { onLanguageChange(option) })
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(option.labelRes), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenLanguagePicker,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) { Text(stringResource(R.string.settings_all_languages)) }
                    Text(
                        text = stringResource(R.string.settings_russian_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
        }

        if (showAccessibility) {
            SectionHeader(stringResource(R.string.settings_section_accessibility))
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToggleRow(
                        title = stringResource(R.string.settings_reduced_motion),
                        description = stringResource(R.string.settings_reduced_motion_desc),
                        checked = reducedMotion,
                        onCheckedChange = onReducedMotionChange,
                    )
                    ToggleRow(
                        title = stringResource(R.string.settings_high_contrast),
                        description = stringResource(R.string.settings_high_contrast_desc),
                        checked = highContrast,
                        onCheckedChange = onHighContrastChange,
                    )
                    ToggleRow(
                        title = stringResource(R.string.settings_haptics),
                        description = stringResource(R.string.settings_haptics_desc),
                        checked = hapticsEnabled,
                        onCheckedChange = {
                            hapticsEnabled = it
                            store.hapticsEnabled = it
                        },
                    )
                }
            }
        }

        if (showScreenshot) {
            SectionHeader(stringResource(R.string.settings_screenshot_suggestion))
            ScreenshotSettingsSection()
        }

        if (showStorage) {
            SectionHeader(stringResource(R.string.settings_section_storage))
            PackSettingsSection()
        }

        if (showPrivacy) {
            SectionHeader(stringResource(R.string.settings_section_privacy))
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ToggleRow(
                        title = stringResource(R.string.settings_privacy_history),
                        description = stringResource(R.string.settings_history_desc),
                        checked = historyEnabled,
                        onCheckedChange = {
                            historyEnabled = it
                            store.historyEnabled = it
                        },
                    )
                    ToggleRow(
                        title = stringResource(R.string.settings_save_images),
                        description = stringResource(R.string.settings_save_images_desc),
                        checked = saveImages,
                        enabled = historyEnabled,
                        onCheckedChange = {
                            saveImages = it
                            store.saveImagesInHistory = it
                        },
                    )
                    ToggleRow(
                        title = stringResource(R.string.settings_biometric),
                        description = stringResource(R.string.settings_biometric_desc),
                        checked = biometricLock,
                        enabled = historyEnabled,
                        onCheckedChange = {
                            biometricLock = it
                            store.biometricLock = it
                        },
                    )
                    OutlinedButton(
                        onClick = onOpenPrivacy,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) { Text(stringResource(R.string.settings_privacy_dashboard)) }
                }
            }
        }

        if (showTranslation) {
            SectionHeader(stringResource(R.string.settings_section_translation))
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.settings_language_and_translation),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.quality_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = onOpenOnline,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) { Text(stringResource(R.string.settings_online_providers)) }
                    OutlinedButton(
                        onClick = onOpenBatch,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) { Text(stringResource(R.string.action_batch_import)) }
                }
            }
        }

        if (showAdvanced) {
            SectionHeader(stringResource(R.string.settings_section_advanced))
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { helpOpen = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) { Text(stringResource(R.string.settings_help)) }
                    OutlinedButton(
                        onClick = onOpenGallery,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) { Text(stringResource(R.string.settings_component_gallery)) }
                    OutlinedButton(
                        onClick = onReplayOnboarding,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                    ) { Text(stringResource(R.string.settings_replay_onboarding)) }
                }
            }
        }

        DsButton(
            text = stringResource(R.string.settings_reset),
            onClick = {
                store.reset()
                historyEnabled = false
                saveImages = false
                biometricLock = false
                hapticsEnabled = false
                onReducedMotionChange(false)
                onHighContrastChange(false)
                message = context.getString(R.string.settings_reset_done)
            },
            kind = DsButtonKind.SECONDARY,
            modifier = Modifier.fillMaxWidth(),
        )
        message?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        if (showAbout) {
            SectionHeader(stringResource(R.string.settings_section_about))
            Card(shape = RoundedCornerShape(24.dp)) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_about_version),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.settings_about_offline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.settings_about_licenses),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.quality_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = stringResource(R.string.about_creator),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.padding(top = 2.dp),
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun ToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, enabled = enabled, onCheckedChange = onCheckedChange)
    }
}
