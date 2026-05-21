package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val courseDao: CourseDao,
    private val assignmentDao: AssignmentDao
) {
    // Courses
    val allCourses: Flow<List<Course>> = courseDao.getAllCoursesFlow()

    suspend fun insertCourse(course: Course) {
        courseDao.insertCourse(course)
    }

    suspend fun updateCourse(course: Course) {
        courseDao.updateCourse(course)
    }

    suspend fun deleteCourse(course: Course) {
        courseDao.deleteCourse(course)
    }

    suspend fun clearAllCourses() {
        courseDao.deleteAllCourses()
    }

    // Assignments
    val allAssignments: Flow<List<Assignment>> = assignmentDao.getAllAssignmentsFlow()

    suspend fun insertAssignment(assignment: Assignment) {
        assignmentDao.insertAssignment(assignment)
    }

    suspend fun updateAssignment(assignment: Assignment) {
        assignmentDao.updateAssignment(assignment)
    }

    suspend fun deleteAssignment(assignment: Assignment) {
        assignmentDao.deleteAssignment(assignment)
    }

    suspend fun getAssignmentById(id: Int): Assignment? {
        return assignmentDao.getAssignmentById(id)
    }
}
