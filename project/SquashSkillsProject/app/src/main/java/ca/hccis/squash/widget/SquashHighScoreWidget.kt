import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import ca.hccis.squash.MainActivity
import ca.hccis.squash.db.SquashSkillsDatabase
import ca.hccis.squash.db.SquashSkillsRepository
import ca.hccis.squash.network.ApiClient
import ca.hccis.squash.utility.CisUtility

class SquashHighScoreWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {

        val database = SquashSkillsDatabase.getInstance(context)
        val repository = SquashSkillsRepository(
            database.squashSkillsDao,
            ApiClient.api
        )
        val highestDetails = repository.getHighest()

        CisUtility.log("BJTEST", "In provideGlance, set the higest to:$highestDetails")

        provideContent {
            MyContent(highestDetails)
        }
    }

    @Composable
    private fun MyContent(highestDetails: String) {

        CisUtility.log("BJTEST highest in widget", "Highest-->" + highestDetails);

        val YELLOW = Color(0xFFFFEB3B)

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(
                    ColorProvider(
                        day = YELLOW,
                        night = Color.Black
                    )
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$highestDetails",
                style = TextStyle(color = ColorProvider(day = Color.Black, night = YELLOW))
            )

            Row(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    text = "GO",
                    style = TextStyle(
                        color = ColorProvider(day = YELLOW, night = Color.Black)
                    ),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = ColorProvider(day = Color.Black, night = YELLOW)
                    ),
                    modifier = GlanceModifier.padding(8.dp),
                    onClick = actionStartActivity<MainActivity>()
                )
            }
        }
    }
}