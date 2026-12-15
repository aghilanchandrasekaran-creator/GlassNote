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
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CategoryFilterBar(
    selectedTag: TaskTag?,
    totalCount: Int,
    tagCounts: Map<TaskTag, Int>,
    themeAccent: Color,
    onSelectFilter: (TaskTag?) -> Unit,
    modifier: Modifier = Modifier,
) {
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
            val chipColor = tag?.color ?: themeAccent
            val label = tag?.displayName ?: "All"

            val borderColor by animateColorAsState(
                targetValue = if (isSelected) chipColor.copy(alpha = 0.85f) else GlassBorderSubtle,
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
                        .background(if (isSelected) chipColor.copy(alpha = 0.18f) else Color(0x12FFFFFF))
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
                        color = if (isSelected) TextPrimary else TextSecondary,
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
                            color = if (isSelected) chipColor else TextMuted,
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
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) tag.color else GlassBorderSubtle,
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
                        .background(if (isSelected) tag.color.copy(alpha = 0.2f) else Color(0x14FFFFFF))
                        .border(if (isSelected) 1.25.dp else 1.dp, borderColor, pillShape)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(tag.color),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tag.displayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isSelected) TextPrimary else TextSecondary,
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
    val isTagged = tag != TaskTag.NONE
    val pillShape = remember { RoundedCornerShape(8.dp) }

    Row(
        modifier = modifier
            .clip(pillShape)
            .background(if (isTagged) tag.color.copy(alpha = 0.16f) else Color(0x10FFFFFF))
            .border(
                width = 0.8.dp,
                color = if (isTagged) tag.color.copy(alpha = 0.5f) else GlassBorderSubtle,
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
                    .background(tag.color),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = tag.displayName,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = tag.color,
                maxLines = 1,
                softWrap = false,
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.Label,
                contentDescription = "Assign tag",
                tint = TextMuted,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Tag",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
