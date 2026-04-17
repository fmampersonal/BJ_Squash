package ca.hccis

import bo.SkillsAssessmentSquashTechnicalBO
import entity.SkillsAssessmentSquashTechnical
import utility.CisUtility
import kotlin.collections.ArrayList

//var busPasses:ArrayList<BusPass> = ArrayList()
var assessments:ArrayList<SkillsAssessmentSquashTechnical> = ArrayList()

fun main() {

    //Add some test data
    initialize()

    val name = "Squash Skills"

    println("Welcome to the  $name application!\n")

    val MENU: String = "\nMain Menu\nA-Add an assessment\nB-Show all assessments\nX-eXit"
    var option: String = ""
    do {
        option = CisUtility.getInputString(MENU)
        when (option.uppercase()) {
            "A" -> add()
            "B" -> show()
            "X" -> println("Goodbye")
            else -> println("Invalid")
        }
    } while (!option.equals("X", ignoreCase = true))

}

fun add(): SkillsAssessmentSquashTechnical {
    println("\nAdd an assessment")
    val skillsAssessment: SkillsAssessmentSquashTechnical = SkillsAssessmentSquashTechnical()
    skillsAssessment.getInformation()
    SkillsAssessmentSquashTechnicalBO.calculateTechnicalScore(skillsAssessment)
    println("")
    println(skillsAssessment.toString())
    println("")
    assessments.add(skillsAssessment)
    return skillsAssessment
}

fun show(): Unit {
    println("\nHere are the assessments:")
    for(assessment in assessments) {
        println(assessment.toString())
    }
}

fun initialize(){
    val assessment = SkillsAssessmentSquashTechnical(
        1,
        "2026-01-08",
        "2026-01-08T10:15",
        "Alex Smith",
        "Coach Lee",
        20,
        18,
        10,
        85,
        9,
        80,
        222
    )
    assessments.add(assessment)
    val assessment2 = SkillsAssessmentSquashTechnical(
        2,
        "2026-01-08",
        "2026-01-08T10:15",
        "Alex Smith2",
        "Coach Lee2",
        1,
        2,
        3,
        4,
        5,
        6,
        7
    )
    assessments.add(assessment2)
}