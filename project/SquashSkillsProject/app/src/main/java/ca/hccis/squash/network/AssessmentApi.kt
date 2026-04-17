package ca.hccis.squash.network

import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical
import retrofit2.Response
import retrofit2.http.*

/**
 * Defines the contract for all network operations using Retrofit annotations.
 * 'suspend' indicates these functions are coroutine-friendly and perform non-blocking I/O.
 */
interface AssessmentApi {

    // Performs an HTTP GET request. The 'Response' wrapper allows us to
    // inspect status codes (like 200 OK or 404 Not Found) alongside the data.
    @GET("assessments")
    suspend fun getAllAssessments(): Response<List<SkillsAssessmentSquashTechnical>>

    // Uses @Path to dynamically swap the {id} in the URL with the provided parameter.
    // Example: getAssessmentById(5) hits "assessments/5"
    @GET("assessments/{id}")
    suspend fun getAssessmentById(@Path("id") id: Int): Response<SkillsAssessmentSquashTechnical>

    // Performs an HTTP POST request.
    // @Body tells Retrofit to serialize the Kotlin object into JSON for the request body.
    @POST("assessments")
    suspend fun createAssessment(@Body assessment: SkillsAssessmentSquashTechnical): Response<SkillsAssessmentSquashTechnical>

    // Performs an HTTP DELETE request.
    // Returns Response<Unit> because a delete operation often has an empty response body.
    @DELETE("assessments/{id}")
    suspend fun deleteAssessment(@Path("id") id: Int): Response<Unit>

    // Performs an HTTP PUT request for full updates.
    // Combines @Path (to identify the resource) and @Body (to provide the updated data).
    @PUT("assessments/{id}")
    suspend fun updateAssessment(@Path("id") id: Int, @Body assessment: SkillsAssessmentSquashTechnical): Response<SkillsAssessmentSquashTechnical>
}
