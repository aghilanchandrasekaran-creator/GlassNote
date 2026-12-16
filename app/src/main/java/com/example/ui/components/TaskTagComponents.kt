package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.TaskTag
import com.example.ui.theme.glass

@Composable
fun CategoryFilterBar(
    selectedTag: TaskTag?,
    totalCount: Int,
    tagCounts: Map<TaskTag, Int>,
    themeAccent: Color,
    onSelectFilter: (TaskTag?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val filterOptions: List<TaskTag?> = remember {
        listOf(null) + TaskTag.entries
    }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            items = filterOptions,
            key = { it?.id ?: "all" },
        ) { tag ->
            val isSelected = selectedTag == tag
            val count = if (tag == null) totalCount else (tagCounts[tag] ?: 0)
            val chipColor = tag?.displayColor(palette.isLight) ?: themeAccent
            val label = tag?.displayName ?: "All"

            val borderColor by animateColorAsState(
                targetValue = if (isSelected) chipColor.copy(alpha = 0.85f) else palette.glassBorderSubtle,
                label = "filter_border_${tag?.id ?: "all"}",
            )
            val pillShape = remember { RoundedCornerShape(12.dp) }

            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(pillShape)
                    .clickable { onSelectFilter(tag) }
                    .testTag("filter_tag_${tag?.id ?: "all"}"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(pillShape)
                        .background(if (isSelected) chipColor.copy(alpha = 0.16f) else palette.pillBackground)
                        .border(if (isSelected) 1.25.dp else 1.dp, borderColor, pillShape)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (tag != null) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(chipColor),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = if (isSelected) palette.textPrimary else palette.textSecondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                    if (count > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (isSelected) chipColor else palette.textMuted,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskTagSelectorRow(
    selectedTag: TaskTag,
    onSelectTag: (TaskTag) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 4.dp),
) {
    val palette = MaterialTheme.glass
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            items = TaskTag.entries,
            key = { it.id },
        ) { tag ->
            val isSelected = selectedTag == tag
            val tagColor = tag.displayColor(palette.isLight)
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) tagColor else palette.glassBorderSubtle,
                label = "tag_pick_border_${tag.id}",
            )
            val pillShape = remember { RoundedCornerShape(11.dp) }

            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(pillShape)
                    .clickable { onSelectTag(tag) }
                    .testTag("${testTagPrefix}_${tag.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .height(32.dp)
                        .clip(pillShape)
                        .background(if (isSelected) tagColor.copy(alpha = 0.18f) else palette.pillBackground)
                        .border(if (isSelected) 1.25.dp else 1.dp, borderColor, pillShape)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(tagColor),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tag.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isSelected) palette.textPrimary else palette.textSecondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
fun TaskTagBadge(
    tag: TaskTag,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MaterialTheme.glass
    val isTagged = tag != TaskTag.NONE
    val tagColor = tag.displayColor(palette.isLight)
    val pillShape = remember { RoundedCornerShape(8.dp) }

    Row(
        modifier = modifier
            .clip(pillShape)
            .background(if (isTagged) tagColor.copy(alpha = 0.14f) else palette.pillBackground)
            .border(
                width = 0.8.dp,
                color = if (isTagged) tagColor.copy(alpha = 0.48f) else palette.glassBorderSubtle,
                shape = pillShape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isTagged) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(tagColor),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = tag.displayName,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = tagColor,
                maxLines = 1,
                softWrap = false,
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.Label,
                contentDescription = "Assign tag",
                tint = palette.textMuted,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Tag",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
