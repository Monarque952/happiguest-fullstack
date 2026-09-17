package com.happiguest.navigation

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happiguest.core.designsystem.theme.BorderSubtle
import com.happiguest.core.designsystem.theme.CharcoalMuted
import com.happiguest.core.designsystem.theme.DeepOlive
import com.happiguest.core.designsystem.theme.IvorySurface
import com.happiguest.core.designsystem.theme.IvorySurfaceAlt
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

                val shape = RoundedCornerShape(8.dp)
                val itemBg = if (isSelected) IvorySurfaceAlt else IvorySurface

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(itemBg, shape)
                        .clickable { onNavigateToRoute(item.screen.route) }
                        .padding(vertical = 8.dp)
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
                            tint = if (isSelected) DeepOlive else CharcoalMuted,
                            modifier = Modifier.size(22.dp)
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) DeepOlive else CharcoalMuted
                        )
                    }
                }
            }
        }
    }
}
