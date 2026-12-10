package id.gurusobat.socraticmath.a2ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.gurusobat.socraticmath.data.SocraticGuardrailEngine
import id.gurusobat.socraticmath.ui.GuruSobatColors

/**
 * Native Jetpack Compose renderer for the `guru_sobat_math_v1` A2UI custom catalog.
 * Maps declarative A2UI surface nodes onto Guru-Sobat Material 3 components and
 * dispatches student interactions back to the ViewModel as [A2uiActionEvent]s.
 */
@Composable
fun A2uiSurfaceView(
    surface: A2uiSurface,
    enabled: Boolean,
    onAction: (A2uiActionEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val dataState = remember(surface.surfaceId, surface.dataModel) {
        mutableStateMapOf<String, String>().apply {
            putAll(surface.dataModel)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        A2uiNodeView(
            surface = surface,
            nodeId = surface.rootId,
            dataState = dataState,
            enabled = enabled,
            onAction = onAction,
            visited = emptySet()
        )
    }
}

@Composable
private fun A2uiNodeView(
    surface: A2uiSurface,
    nodeId: String,
    dataState: MutableMap<String, String>,
    enabled: Boolean,
    onAction: (A2uiActionEvent) -> Unit,
    visited: Set<String>
) {
    if (nodeId in visited) return
    val component = surface.components[nodeId] ?: return
    val nextVisited = visited + nodeId

    when (component) {
        is A2uiComponent.Column -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                component.children.forEach { childId ->
                    A2uiNodeView(surface, childId, dataState, enabled, onAction, nextVisited)
                }
            }
        }

        is A2uiComponent.Row -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                component.children.forEach { childId ->
                    Box(modifier = Modifier.weight(1f)) {
                        A2uiNodeView(surface, childId, dataState, enabled, onAction, nextVisited)
                    }
                }
            }
        }

        is A2uiComponent.MathKatexCard -> {
            MathKatexCardView(component)
        }

        is A2uiComponent.SocraticStepChoice -> {
            SocraticStepChoiceView(
                component = component,
                surfaceId = surface.surfaceId,
                enabled = enabled,
                onAction = onAction
            )
        }

        is A2uiComponent.EquationFillBlank -> {
            EquationFillBlankView(
                component = component,
                surfaceId = surface.surfaceId,
                dataState = dataState,
                enabled = enabled,
                onAction = onAction
            )
        }

        is A2uiComponent.HintAccordion -> {
            HintAccordionView(component)
        }
    }
}

@Composable
private fun MathKatexCardView(component: A2uiComponent.MathKatexCard) {
    val (bgColor, borderColor, accentColor) = when (component.tone) {
        "success" -> Triple(Color(0xFFECFDF5), Color(0xFFA7F3D0), GuruSobatColors.ZamrudNano)
        "warning" -> Triple(Color(0xFFFFFBEB), Color(0xFFFDE68A), GuruSobatColors.KunyitNusantara)
        else -> Triple(Color(0xFFEFF6FF), Color(0xFFBFDBFE), GuruSobatColors.BiruIndigo)
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!component.title.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Functions,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = component.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            }
            Text(
                text = SocraticGuardrailEngine.formatMathTextForDisplay(component.latex),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                color = GuruSobatColors.TintaSamudra
            )
            if (!component.caption.isNullOrBlank()) {
                Text(
                    text = SocraticGuardrailEngine.formatMathTextForDisplay(component.caption),
                    fontSize = 12.sp,
                    color = GuruSobatColors.SlateMuted
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SocraticStepChoiceView(
    component: A2uiComponent.SocraticStepChoice,
    surfaceId: String,
    enabled: Boolean,
    onAction: (A2uiActionEvent) -> Unit
) {
    var selectedId by remember(surfaceId, component.prompt) { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (component.prompt.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = GuruSobatColors.BiruIndigo,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = SocraticGuardrailEngine.formatMathTextForDisplay(component.prompt),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GuruSobatColors.TintaSamudra
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                component.options.forEach { option ->
                    val isSelected = selectedId == option.id
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) GuruSobatColors.BiruIndigo else Color.White,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) GuruSobatColors.BiruIndigo else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier.clickable(enabled = enabled && selectedId == null) {
                            selectedId = option.id
                            onAction(
                                A2uiActionEvent(
                                    surfaceId = surfaceId,
                                    actionName = component.actionName,
                                    userMessageText = option.label,
                                    payload = mapOf("optionId" to option.id, "label" to option.label)
                                )
                            )
                        }
                    ) {
                        Text(
                            text = SocraticGuardrailEngine.formatMathTextForDisplay(option.label),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSelected) Color.White else GuruSobatColors.TintaSamudra,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EquationFillBlankView(
    component: A2uiComponent.EquationFillBlank,
    surfaceId: String,
    dataState: MutableMap<String, String>,
    enabled: Boolean,
    onAction: (A2uiActionEvent) -> Unit
) {
    var submitted by remember(surfaceId, component.bindPath) { mutableStateOf(false) }
    val currentValue = dataState[component.bindPath].orEmpty()

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (component.prompt.isNotBlank()) {
                Text(
                    text = SocraticGuardrailEngine.formatMathTextForDisplay(component.prompt),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GuruSobatColors.TintaSamudra
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (component.prefix.isNotEmpty()) {
                    Text(
                        text = SocraticGuardrailEngine.formatMathTextForDisplay(component.prefix),
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                        color = GuruSobatColors.TintaSamudra
                    )
                }

                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .widthIn(min = 72.dp, max = 140.dp)
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    if (currentValue.isEmpty()) {
                        Text(
                            text = component.placeholder,
                            fontSize = 13.5.sp,
                            fontFamily = FontFamily.Monospace,
                            color = GuruSobatColors.SlateMuted
                        )
                    }
                    BasicTextField(
                        value = currentValue,
                        onValueChange = { if (!submitted) dataState[component.bindPath] = it },
                        enabled = enabled && !submitted,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 13.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            color = GuruSobatColors.BiruIndigo
                        )
                    )
                }

                if (component.suffix.isNotEmpty()) {
                    Text(
                        text = SocraticGuardrailEngine.formatMathTextForDisplay(component.suffix),
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                        color = GuruSobatColors.TintaSamudra
                    )
                }
            }

            Button(
                onClick = {
                    val trimmed = currentValue.trim()
                    if (trimmed.isNotEmpty() && !submitted) {
                        submitted = true
                        val assembled = "${component.prefix}$trimmed${component.suffix}".trim()
                        onAction(
                            A2uiActionEvent(
                                surfaceId = surfaceId,
                                actionName = component.actionName,
                                userMessageText = assembled,
                                payload = mapOf(component.bindPath to trimmed)
                            )
                        )
                    }
                },
                enabled = enabled && !submitted && currentValue.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GuruSobatColors.BiruIndigo),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = component.submitLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun HintAccordionView(component: A2uiComponent.HintAccordion) {
    var expanded by remember(component.title) { mutableStateOf(component.initiallyExpanded) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = GuruSobatColors.KunyitNusantara,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = component.title,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E)
                    )
                    if (!component.levelLabel.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color(0xFFFEF3C7)
                        ) {
                            Text(
                                text = component.levelLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color(0xFF92400E),
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Text(
                    text = SocraticGuardrailEngine.formatMathTextForDisplay(component.body),
                    fontSize = 12.5.sp,
                    color = GuruSobatColors.TintaSamudra,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
