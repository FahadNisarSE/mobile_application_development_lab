package com.example.mobile_app_development

data class Student(
    val id: Int,
    val name: String,
    val program: String,
    val semester: Int
)

object StudentRepository {
    val students = listOf(
        Student(1, "Ayesha Nisar", "BS Software Engineering", 5),
        Student(2, "Fatima Khan", "BS Computer Science", 3),
        Student(3, "Hira Shah", "BS Software Engineering", 7),
        Student(4, "Bilal Ahmed", "BS Information Technology", 1),
        Student(5, "Usman Tariq", "BS Computer Science", 5),
    )

    fun find(id: Int): Student? = students.find { it.id == id }
}