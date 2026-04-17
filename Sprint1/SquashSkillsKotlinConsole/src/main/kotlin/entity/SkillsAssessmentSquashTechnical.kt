package entity

import java.util.*

class SkillsAssessmentSquashTechnical {
    var id: Int? = 0
    var assessmentDate: String? = null
    var createdDateTime: String? = null
    var athleteName: String? = null
    var assessorName: String? = null
    var forehandDrives: Int? = null
    var backhandDrives: Int? = null
    var forehandVolleyMax: Int? = null
    var forehandVolleySum: Int? = null
    var backhandVolleyMax: Int? = null
    var backhandVolleySum: Int? = null
    var technicalScore: Int? = null

    // ✅ No-arg constructor
    constructor()

    //Custom constructor
    constructor(
        id: Int?,
        assessmentDate: String?,
        createdDateTime: String?,
        athleteName: String?,
        assessorName: String?,
        forehandDrives: Int?,
        backhandDrives: Int?,
        forehandVolleyMax: Int?,
        forehandVolleySum: Int?,
        backhandVolleyMax: Int?,
        backhandVolleySum: Int?,
        technicalScore: Int?
    ) {
        this.id = id
        this.assessmentDate = assessmentDate
        this.createdDateTime = createdDateTime
        this.athleteName = athleteName
        this.assessorName = assessorName
        this.forehandDrives = forehandDrives
        this.backhandDrives = backhandDrives
        this.forehandVolleyMax = forehandVolleyMax
        this.forehandVolleySum = forehandVolleySum
        this.backhandVolleyMax = backhandVolleyMax
        this.backhandVolleySum = backhandVolleySum
        this.technicalScore = technicalScore
    }

    fun getInformation(): Unit {
        val input = Scanner(System.`in`)

        print("Enter assessment date (YYYY-MM-DD): ")
        assessmentDate = input.nextLine()

        print("Enter created date/time (YYYY-MM-DD HH:MM): ")
        createdDateTime = input.nextLine()

        print("Enter athlete name: ")
        athleteName = input.nextLine()

        print("Enter assessor name: ")
        assessorName = input.nextLine()

        print("Enter forehand drives: ")
        forehandDrives = input.nextLine().toInt()

        print("Enter backhand drives: ")
        backhandDrives = input.nextLine().toInt()

        print("Enter forehand volley max: ")
        forehandVolleyMax = input.nextLine().toInt()

        print("Enter forehand volley sum: ")
        forehandVolleySum = input.nextLine().toInt()

        print("Enter backhand volley max: ")
        backhandVolleyMax = input.nextLine().toInt()

        print("Enter backhand volley sum: ")
        backhandVolleySum = input.nextLine().toInt()
    }


    override fun toString(): String {
        return "SkillsAssessmentSquashTechnical\n" +
                "    assessmentDate     = '" + assessmentDate + "',\n" +
                "    createdDateTime    = '" + createdDateTime + "',\n" +
                "    athleteName        = '" + athleteName + "',\n" +
                "    assessorName       = '" + assessorName + "',\n" +
                "    forehandDrives     = " + forehandDrives + ",\n" +
                "    backhandDrives     = " + backhandDrives + ",\n" +
                "    forehandVolleyMax  = " + forehandVolleyMax + ",\n" +
                "    forehandVolleySum  = " + forehandVolleySum + ",\n" +
                "    backhandVolleyMax  = " + backhandVolleyMax + ",\n" +
                "    backhandVolleySum  = " + backhandVolleySum + ",\n" +
                "    technicalScore     = " + technicalScore + "\n"
    }

    override fun equals(o: Any?): Boolean {
        if (o !is SkillsAssessmentSquashTechnical) return false
        val that = o
        return this.id == that.id
    }

    override fun hashCode(): Int {
        return Objects.hashCode(this.id)
    }
}