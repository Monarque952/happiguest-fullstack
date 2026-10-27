package com.happiguest.navigation

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.HappiGuestBrand
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.HappiGuestBrandSoft
import com.happiguest.domain.model.UserRole

@Composable
fun AppBottomNavigationBar(
    currentRoute: String?,
    currentUserRole: UserRole?,
    onNavigateToRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleItems = remember(currentUserRole) {
        bottomNavItems.filter { item ->
            when (item.screen) {
                Screen.Dashboard, Screen.Scanner, Screen.Invitations -> true
                Screen.Tables -> currentUserRole?.canManageTables == true
                Screen.Audit -> currentUserRole?.canViewAudit == true
                else -> true
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(IvorySurface)
    ) {
        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            visibleItems.forEach { item ->
                val isSelected = currentRoute == item.screen.route
                val selectedProgress = animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = spring(stiffness = 520f),
                    label = "bottom-nav-selection",
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                        .background(HappiGuestBrandSoft.copy(alpha = 0.72f * selectedProgress.value))
                        .clickable(role = SemanticsRole.Tab, onClick = { onNavigateToRoute(item.screen.route) })
                        .padding(horizontal = 2.dp, vertical = 7.dp)
                        .animateContentSize()
                        .testTag(item.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            tint = if (isSelected) HappiGuestBrand else CharcoalMuted,
                            modifier = Modifier.size(22.dp)
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = item.title,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) HappiGuestBrand else CharcoalMuted
                        )
                    }
                }
            }
        }
    }
}
