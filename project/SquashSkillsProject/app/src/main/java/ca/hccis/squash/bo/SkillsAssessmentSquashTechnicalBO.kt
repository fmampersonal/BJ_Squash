package ca.hccis.squash.bo

import ca.hccis.squash.entity.SkillsAssessmentSquashTechnical

object SkillsAssessmentSquashTechnicalBO {
    const val POINTS_FOREHAND_DRIVES: Int = 15
    const val POINTS_BACKHAND_DRIVES: Int = 15
    const val POINTS_VOLLEY_SUM: Int = 5
    const val POINTS_VOLLEY_MAX: Int = 8

    /**
     * Calculate the score based on attribute skill values
     *
     * @return the technical score
     * @author BJM
     * @since 20250915
     */
    fun calculateTechnicalScore(skillsAssessmentSquashTechnical: SkillsAssessmentSquashTechnical): Int {
        var score = skillsAssessmentSquashTechnical.forehandDrives!! * POINTS_FOREHAND_DRIVES
        score += skillsAssessmentSquashTechnical.backhandDrives!! * POINTS_BACKHAND_DRIVES
        score += skillsAssessmentSquashTechnical.forehandVolleyMax!! * POINTS_VOLLEY_MAX
        score += skillsAssessmentSquashTechnical.backhandVolleyMax!! * POINTS_VOLLEY_MAX
        score += skillsAssessmentSquashTechnical.forehandVolleySum!! * POINTS_VOLLEY_SUM
        score += skillsAssessmentSquashTechnical.backhandVolleySum!! * POINTS_VOLLEY_SUM
        skillsAssessmentSquashTechnical.technicalScore = score
        return score
    }
}
