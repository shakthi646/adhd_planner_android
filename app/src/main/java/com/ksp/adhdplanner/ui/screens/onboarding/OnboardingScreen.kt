package com.ksp.adhdplanner.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ksp.adhdplanner.ui.theme.Dimens
import com.ksp.adhdplanner.ui.theme.GradientLavender
import com.ksp.adhdplanner.ui.theme.GradientMint
import com.ksp.adhdplanner.ui.theme.GradientSunset

private data class OnboardPage(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val brush: Brush
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val pages = listOf(
        OnboardPage(
            "\uD83C\uDF31", "Hello there",
            "A gentle planner shaped for the ADHD brain. No clutter. No guilt.",
            GradientSunset.brush()
        ),
        OnboardPage(
            "\uD83E\uDD79", "Tiny steps. Big wins.",
            "Brain-dump fast, focus deeply, build streaks one tap at a time.",
            GradientLavender.brush()
        ),
        OnboardPage(
            "\u2728", "What should we call you?",
            "Just a first name — we'll greet you each morning.",
            GradientMint.brush()
        )
    )
    var page by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(Dimens.SpaceL),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    (slideInHorizontally { it } + fadeIn() togetherWith
                        slideOutHorizontally { -it } + fadeOut())
                        .using(SizeTransform(clip = false))
                },
                label = "onboard"
            ) { p ->
                val data = pages[p]
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceL)
                ) {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape)
                            .background(data.brush),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = data.emoji, fontSize = 72.sp)
                    }
                    Text(
                        text = data.title,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = data.subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = Dimens.SpaceL)
                    )
                    if (p == pages.lastIndex) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            placeholder = { Text("Your name") },
                            singleLine = true,
                            shape = RoundedCornerShape(Dimens.CornerM),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.Space2XL),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.SpaceL, vertical = Dimens.SpaceS),
            horizontalArrangement = Arrangement.Center
        ) {
            pages.forEachIndexed { i, _ ->
                val w = if (i == page) 24.dp else 8.dp
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(8.dp)
                        .width(w)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (i == page) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.SpaceL),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (page > 0) {
                Text(
                    text = "Back",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { page-- }.padding(12.dp)
                )
            } else Spacer(Modifier.width(60.dp))

            Button(
                onClick = {
                    if (page < pages.lastIndex) {
                        page++
                    } else {
                        viewModel.complete(name)
                        onFinish()
                    }
                },
                modifier = Modifier.height(52.dp),
                shape = RoundedCornerShape(Dimens.CornerM),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(
                    text = if (page < pages.lastIndex) "Next" else "Let's go",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    }
}
