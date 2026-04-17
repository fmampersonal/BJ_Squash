//package ca.hccis.squash.utility
//
//import android.util.Log
//import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
//import com.google.gson.Gson
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.launch
//import org.json.JSONArray
//import java.io.OutputStreamWriter
//import java.net.HttpURLConnection
//import java.net.URL
//
//object ApiUtility {
//    private const val BASE_URL = "http://10.0.2.2:8081/api"
//    private const val URL_EXTRA = "/SASTService/v1/assessments"
//    private const val TAG: String = "BJM API"
//
//    /**
//     * Fetches entities from the REST API.
//     */
//    fun fetchAssessments(): List<SkillsAssessmentSquashTechnical> {
//        val url = URL("$BASE_URL$URL_EXTRA")
//        val connection = url.openConnection() as HttpURLConnection
//
//        try {
//            connection.requestMethod = "GET"
//            connection.setRequestProperty("Accept", "application/json")
//            connection.connect()
//
//            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
//                val response = connection.inputStream.bufferedReader().use { it.readText() }
//                return parseAssessments(response)
//            } else {
//                throw Exception("Failed to fetch entities: HTTP ${connection.responseCode}")
//            }
//        } finally {
//            connection.disconnect()
//        }
//    }
//
//    /**
//     * Parses the JSON response into a list of BusPass objects.
//     */
//    private fun parseAssessments(jsonResponse: String): List<SkillsAssessmentSquashTechnical> {
//        val assessmentList = mutableListOf<SkillsAssessmentSquashTechnical>()
//        val jsonArray = JSONArray(jsonResponse)
//
//        for (i in 0 until jsonArray.length()) {
//            val jsonObject = jsonArray.getJSONObject(i)
//            val assessment = SkillsAssessmentSquashTechnical(
//                id = jsonObject.optInt("id"),
//                assessmentDate = jsonObject.optString("assessmentDate"),
//                createdDateTime = jsonObject.optString("createdDateTime"),
//                athleteName = jsonObject.optString("athleteName"),
//                assessorName = jsonObject.optString("assessorName"),
//                forehandDrives = jsonObject.optInt("forehandDrives"),
//                backhandDrives = jsonObject.optInt("backhandDrives"),
//                forehandVolleyMax = jsonObject.optInt("forehandVolleyMax"),
//                forehandVolleySum = jsonObject.optInt("forehandVolleySum"),
//                backhandVolleyMax = jsonObject.optInt("backhandVolleyMax"),
//                backhandVolleySum = jsonObject.optInt("backhandVolleySum"),
//                technicalScore = jsonObject.optInt("technicalScore")
//            )
//            assessmentList.add(assessment)
//        }
//
//        return assessmentList
//    }
//
//    /**
//     * Add entity to REST API.
//     */
//    fun insert(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical) {
//        CoroutineScope(Dispatchers.IO).launch {
//            val url = URL("$BASE_URL$URL_EXTRA")
//            val connection = url.openConnection() as HttpURLConnection
//
//            try {
//                connection.requestMethod = "POST"
//                connection.setRequestProperty("Content-Type", "application/json")
//                connection.doOutput = true // Enables sending data
//
//                var gson = Gson()
//                var jsonString = gson.toJson(skillsAssessmentSquashTechnical)
//                CisUtility.log("BJM gson", jsonString)
//
//                // Write data to output stream
//                OutputStreamWriter(connection.outputStream).use { it.write(jsonString) }
//
//                connection.connect()
//
//                if (connection.responseCode == 201) {
//                    Log.d(TAG, "data is inserted in api")
//                }
//
//            } catch (e: Exception) {
//                e.printStackTrace()
//            } finally {
//                connection.disconnect()
//            }
//        }
//    }
//
//    /**
//     * DELETE
//     */
//    fun delete(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical) {
//        CoroutineScope(Dispatchers.IO).launch {
//            val url = URL("$BASE_URL$URL_EXTRA" + "/" + skillsAssessmentSquashTechnical.id)
//            val connection = url.openConnection() as HttpURLConnection
//
//            try {
//                connection.requestMethod = "DELETE"
//                connection.setRequestProperty("Content-Type", "application/json")
//                connection.connect()
//
//                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
//                    CisUtility.log(
//                        "DELETE",
//                        "Successfully deleted " + skillsAssessmentSquashTechnical.id
//                    )
//                } else {
//                    throw Exception("Failed to delete entity: HTTP ${connection.responseCode}")
//                }
//            } finally {
//                connection.disconnect()
//            }
//        }
//    }
//
//
//}
