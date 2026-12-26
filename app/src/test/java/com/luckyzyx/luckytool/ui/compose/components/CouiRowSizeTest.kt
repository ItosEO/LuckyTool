package com.luckyzyx.luckytool.ui.compose.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import com.luckyzyx.luckytool.ui.compose.ComposeGestureHost
import com.luckyzyx.luckytool.ui.theme.AppSettings
import com.luckyzyx.luckytool.ui.theme.AppTheme
import com.luckyzyx.luckytool.ui.theme.UiMode
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** 多项卡片的首尾留白属于可点击区域，动态显隐后按仍可见的行重新计算。 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "zh-rCN-w411dp-h880dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CouiRowSizeTest {
    @Test
    fun `only visible first and last rows gain two dp of clickable height`() {
        ComposeGestureHost().use { host ->
            var visible by mutableStateOf(1..3)
            host.setContent {
                AppTheme(appSettings = AppSettings(), uiMode = UiMode.Coui) {
                    Column {
                        CouiRowsColumn((0..4).map { index ->
                            PrefCardRow(key = index, visible = index in visible) {
                                AppListItem(onClick = {}, headlineContent = { Text("项目 $index") })
                            }
                        })
                    }
                }
            }

            // xhdpi 下从点击语义节点量取行高，确保没有把留白加在点击范围外面。
            fun heights() = host.nodes()
                .filter { it.config.getOrNull(SemanticsActions.OnClick) != null }
                .map { it.boundsInRoot.height / 2f }

            assertEquals(listOf(50f, 48f, 50f), heights())
            visible = 2..3
            host.advance()
            assertEquals(listOf(50f, 50f), heights())
            visible = 2..2
            host.advance()
            assertEquals(listOf(48f), heights())
        }
    }
}