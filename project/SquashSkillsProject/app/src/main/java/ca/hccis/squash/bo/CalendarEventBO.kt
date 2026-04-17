package ca.hccis.squash.bo

import android.content.Context
import android.util.Log
import ca.hccis.squash.contentprovider.CalendarProviderHelper
import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object CalendarEventBO {

    /**
     * Adds a Google Calendar event for the assessment created
     *
     * @param context The application context used to access system services.
     * @param assessment An instance of `SkillsAssessmentSquashTechnical`
     */
    fun addCalendarEvent(context: Context, assessment: SkillsAssessmentSquashTechnical) {
        // List of date formats to try while parsing the start date.
        val dateFormats = listOf("dd/MM/yyyy", "MM/dd/yyyy", "yyyy-MM-dd")
        var startDateMillis: Long? = null  // Variable to store the parsed start date in milliseconds.

        // Try parsing the start date using different formats to ensure flexibility.
        for (format in dateFormats) {
            try {
                val dateFormat = SimpleDateFormat(format, Locale.getDefault()) // Create a date formatter for the current format.
                startDateMillis = dateFormat.parse(assessment.assessmentDate)?.time // Attempt to parse the date.
            } catch (e: ParseException) {
                Log.e("CalendarEventBO", "Date parsing failed for format: $format with date: ${assessment.assessmentDate}")
            }
        }

        // If all parsing attempts fail, log an error and stop execution.
        if (startDateMillis == null) {
            Log.e("CalendarEventBO", "Failed to parse date: ${assessment.assessmentDate}. Event will not be added.")
            return
        }

        // Define the event title and description.
        val title = "Assessment Added for "+ assessment.athleteName
        val description = "Athlete: ${assessment.athleteName} Score: ${assessment.technicalScore}."

        // Log details of the reminder being added.
        Log.d("CalendarEventBO", "Adding event: $description")

        // Call the CalendarProviderHelper method to insert the event into Google Calendar.
        CalendarProviderHelper.addEventToCalendar(
            context,
            title,
            description,
            startDateMillis
        )
    }


}