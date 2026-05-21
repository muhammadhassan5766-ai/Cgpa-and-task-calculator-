package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    // ----------------------------------------------------
    // STATE: Courses / GPA
    // ----------------------------------------------------
    val courses: StateFlow<List<Course>> = repository.allCourses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _priorCGPA = MutableStateFlow<Float?>(null)
    val priorCGPA: StateFlow<Float?> = _priorCGPA.asStateFlow()

    private val _priorCredits = MutableStateFlow<Int?>(null)
    val priorCredits: StateFlow<Int?> = _priorCredits.asStateFlow()

    fun updatePriorCGPA(cgpa: Float?) {
        _priorCGPA.value = cgpa
    }

    fun updatePriorCredits(credits: Int?) {
        _priorCredits.value = credits
    }

    fun addCourse(name: String, creditHours: Int, gradeString: String, marks: Int) {
        viewModelScope.launch {
            val course = Course(
                name = name.ifBlank { "Subject ${courses.value.size + 1}" },
                creditHours = creditHours,
                grade = gradeString,
                marks = marks
            )
            repository.insertCourse(course)
        }
    }

    fun deleteCourse(course: Course) {
        viewModelScope.launch {
            repository.deleteCourse(course)
        }
    }

    fun clearAllCourses() {
        viewModelScope.launch {
            repository.clearAllCourses()
        }
    }

    // ----------------------------------------------------
    // STATE: Assignments & Quizzes
    // ----------------------------------------------------
    val assignments: StateFlow<List<Assignment>> = repository.allAssignments
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filter states
    private val _assignmentFilter = MutableStateFlow("All") // "All", "Pending", "Completed"
    val assignmentFilter: StateFlow<String> = _assignmentFilter.asStateFlow()

    private val _sortBy = MutableStateFlow("Due Date") // "Due Date", "Priority"
    val sortBy: StateFlow<String> = _sortBy.asStateFlow()

    val filteredAndSortedAssignments: StateFlow<List<Assignment>> = combine(
        assignments,
        _assignmentFilter,
        _sortBy
    ) { list, filter, sort ->
        var result = when (filter) {
            "Pending" -> list.filter { !it.isCompleted }
            "Completed" -> list.filter { it.isCompleted }
            else -> list
        }

        result = when (sort) {
            "Priority" -> {
                result.sortedWith(compareBy<Assignment> {
                    when (it.priority) {
                        "High" -> 1
                        "Medium" -> 2
                        "Low" -> 3
                        else -> 4
                    }
                }.thenBy { it.dueDate })
            }
            "Due Date" -> result.sortedBy { it.dueDate }
            else -> result
        }

        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setAssignmentFilter(filter: String) {
        _assignmentFilter.value = filter
    }

    fun setSortBy(sort: String) {
        _sortBy.value = sort
    }

    fun addAssignment(
        title: String,
        description: String,
        subject: String,
        dueDate: Long,
        priority: String,
        type: String
    ) {
        viewModelScope.launch {
            val assignment = Assignment(
                title = title.ifBlank { "Untitled $type" },
                description = description,
                subject = subject.ifBlank { "General" },
                dueDate = dueDate,
                priority = priority,
                isCompleted = false,
                type = type
            )
            repository.insertAssignment(assignment)
        }
    }

    fun updateAssignment(assignment: Assignment) {
        viewModelScope.launch {
            repository.updateAssignment(assignment)
        }
    }

    fun toggleAssignmentStatus(assignment: Assignment) {
        viewModelScope.launch {
            repository.updateAssignment(assignment.copy(isCompleted = !assignment.isCompleted))
        }
    }

    fun deleteAssignment(assignment: Assignment) {
        viewModelScope.launch {
            repository.deleteAssignment(assignment)
        }
    }

    // ----------------------------------------------------
    // Factory for production injection inside standard Activity
    // ----------------------------------------------------
    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
                val database = AppDatabase.getDatabase(application)
                val repository = AppRepository(database.courseDao(), database.assignmentDao())
                @Suppress("UNCHECKED_CAST")
                return AppViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
