package com.tarjomak.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tarjomak.app.R

private data class HelpArticle(val titleRes: Int, val bodyRes: Int)

private val helpArticles = listOf(
    HelpArticle(R.string.settings_help_article_suggestion_title, R.string.settings_help_article_suggestion_body),
    HelpArticle(R.string.settings_help_article_packs_title, R.string.settings_help_article_packs_body),
    HelpArticle(R.string.settings_help_article_glossary_title, R.string.settings_help_article_glossary_body),
    HelpArticle(R.string.settings_help_article_privacy_title, R.string.settings_help_article_privacy_body),
)

@Composable
fun HelpScreen(onClose: () -> Unit) {
    var selected by remember { mutableStateOf<HelpArticle?>(null) }
    var query by remember { mutableStateOf("") }
    val current = selected
    BackHandler {
        if (current != null) selected = null else onClose()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (current != null) selected = null else onClose() }) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = stringResource(R.string.result_back))
            }
            Text(
                text = stringResource(R.string.settings_help_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        if (current == null) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(R.string.settings_help_search)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            val localized = helpArticles.map {
                Triple(it, stringResource(it.titleRes), stringResource(it.bodyRes))
            }
            localized.filter { SettingsSearch.matches(query, it.second, it.third) }.forEach { (article, title, body) ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { selected = article },
                    shape = RoundedCornerShape(22.dp),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                        )
                    }
                }
            }
        } else {
            Card(shape = RoundedCornerShape(22.dp)) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(current.titleRes),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = stringResource(current.bodyRes),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
