package com.duocomm.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.room.Room
import com.duocomm.app.R
import com.duocomm.app.data.local.DuoCommDatabase
import androidx.compose.ui.graphics.Color
import androidx.glance.layout.size
import androidx.glance.layout.Spacer

class StreakWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val database = Room.databaseBuilder(
            context.applicationContext,
            DuoCommDatabase::class.java,
            "duocomm_database"
        ).build()
        val progress = database.userProgressDao().getUserProgressSync()
        val streak = progress?.currentStreak ?: 0
        database.close()

        provideContent {
            StreakWidgetContent(streak)
        }
    }
}

@Composable
private fun StreakWidgetContent(streak: Int) {
    GlanceTheme {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(Color(0xFF1E1E1E))) // Modern dark surface
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🔥",
                style = TextStyle(fontSize = 32.sp)
            )
            Spacer(modifier = GlanceModifier.size(8.dp))
            Text(
                text = "$streak day streak!",
                style = TextStyle(
                    color = ColorProvider(Color(0xFF00E676)), // Neon green primary
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Tap to practice",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFB3B3B3)), // Text secondary
                    fontSize = 14.sp
                ),
                modifier = GlanceModifier.padding(top = 8.dp)
            )
        }
    }
}