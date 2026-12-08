package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ArxtonThemeTokens

@Composable
fun AtelierScreen(
    newsletterFeedback: String?,
    onSubscribeEmail: (String) -> Unit,
    onClearNewsletterFeedback: () -> Unit,
    onOpenManageProducts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = ArxtonThemeTokens.colors
    var emailInput by rememberSaveable { mutableStateOf("") }
    var expandedFaqIndex by rememberSaveable { mutableStateOf<Int?>(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background),
    ) {
        // 1. Brand Story Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(tokens.stone)
                .padding(horizontal = 20.dp, vertical = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(id = R.string.story_title).uppercase(),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(id = R.string.story_p1),
                style = MaterialTheme.typography.bodyLarge,
                color = tokens.mid,
            )
            Text(
                text = stringResource(id = R.string.story_p2),
                style = MaterialTheme.typography.bodyLarge,
                color = tokens.mid,
            )

            Spacer(modifier = Modifier.height(6.dp))

            StoryFact(
                title = "Long-staple cotton and merino",
                detail = "Soft on day one, stronger after a hundred washes.",
            )
            StoryFact(
                title = "Small batches",
                detail = "No more than 300 pieces per regular style.",
            )
            StoryFact(
                title = "Free repairs for life",
                detail = "Send it back and we will fix it.",
            )
        }

        // 2. Help & FAQ Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 36.dp),
        ) {
            Text(
                text = stringResource(id = R.string.help_title).uppercase(),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(16.dp))

            val faqs = listOf(
                "Shipping" to "Orders over ₹5,000 ship free. Below that, shipping is charged at checkout. Orders are packed within 2 to 3 working days.",
                "Returns and exchanges" to "Return unworn pieces within 14 days for free. Limited Edition pieces can be exchanged for size only.",
                "Free repairs" to "If a seam fails or a button comes loose, send the piece back and we will repair it at no cost.",
                "Care guide" to "Each product page lists how to wash that piece. When in doubt, wash cold, dry flat and avoid direct sun.",
            )

            faqs.forEachIndexed { index, (question, answer) ->
                val expanded = expandedFaqIndex == index
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable {
                                expandedFaqIndex = if (expanded) null else index
                            }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = question,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = if (expanded) "Collapse $question" else "Expand $question",
                            tint = tokens.mid,
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Text(
                            text = answer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.mid,
                            modifier = Modifier.padding(bottom = 14.dp),
                        )
                    }
                    HorizontalDivider(color = tokens.line)
                }
            }

            // Size Guide Accordion
            val sizeExpanded = expandedFaqIndex == 4
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable {
                            expandedFaqIndex = if (sizeExpanded) null else 4
                        }
                        .padding(vertical = 12.dp)
                        .testTag("faq_size_guide"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Size guide",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Icon(
                        imageVector = if (sizeExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (sizeExpanded) "Collapse Size guide" else "Expand Size guide",
                        tint = tokens.mid,
                    )
                }
                AnimatedVisibility(visible = sizeExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                    ) {
                        SizeGuideTable()
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "These are body measurements. Between two sizes, choose the larger.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.mid,
                        )
                    }
                }
                HorizontalDivider(color = tokens.line)
            }
        }

        // 3. Newsletter / Drop List Signup
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(tokens.stone)
                .padding(horizontal = 20.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(id = R.string.join_title).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(id = R.string.join_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.mid,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = emailInput,
                onValueChange = {
                    emailInput = it
                    if (newsletterFeedback != null) onClearNewsletterFeedback()
                },
                placeholder = {
                    Text(
                        text = "Email address",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.mid,
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = MaterialTheme.shapes.small,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .testTag("newsletter_email_input"),
            )

            Button(
                onClick = {
                    val submitted = emailInput
                    onSubscribeEmail(submitted)
                    if (submitted.contains("@") && submitted.contains(".")) {
                        emailInput = ""
                    }
                },
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .heightIn(min = 48.dp)
                    .testTag("newsletter_submit_button"),
            ) {
                Text(
                    text = "JOIN THE LIST",
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            if (!newsletterFeedback.isNullOrBlank()) {
                Text(
                    text = newsletterFeedback,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("newsletter_feedback_text"),
                )
            }
        }

        // 4. Footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(tokens.footerBg)
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.arxton_monogram),
                    contentDescription = "Arxton monogram",
                    colorFilter = ColorFilter.tint(tokens.ltdInk),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(28.dp),
                )

                OutlinedButton(
                    onClick = onOpenManageProducts,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, tokens.footerInk),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("footer_manage_products_button"),
                ) {
                    Text(
                        text = "MANAGE PRODUCTS",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.ltdInk,
                    )
                }
            }

            Text(
                text = stringResource(id = R.string.footer_copy),
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.footerInk,
            )
        }
    }
}

@Composable
private fun StoryFact(
    title: String,
    detail: String,
) {
    val tokens = ArxtonThemeTokens.colors
    Row(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(48.dp)
                .background(MaterialTheme.colorScheme.primary),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.mid,
            )
        }
    }
}

@Composable
private fun SizeGuideTable() {
    val tokens = ArxtonThemeTokens.colors
    val rows = listOf(
        listOf("Size", "Chest (in)", "Waist (in)", "Hip (in)"),
        listOf("S", "36-38", "30-32", "36-38"),
        listOf("M", "38-40", "32-34", "38-40"),
        listOf("L", "40-42", "34-36", "40-42"),
        listOf("XL", "42-44", "36-38", "42-44"),
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, tokens.line)),
    ) {
        rows.forEachIndexed { rowIndex, cols ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (rowIndex == 0) tokens.stone else MaterialTheme.colorScheme.background),
            ) {
                cols.forEach { cell ->
                    Text(
                        text = cell,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (rowIndex == 0) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }
            if (rowIndex < rows.lastIndex) {
                HorizontalDivider(color = tokens.line)
            }
        }
    }
}
