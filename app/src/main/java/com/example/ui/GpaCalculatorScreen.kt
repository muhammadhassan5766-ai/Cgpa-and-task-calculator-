package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Course
import com.example.data.BahriaGrade

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun GpaCalculatorScreen(
    viewModel: AppViewModel,
    onAddSubjectClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val courses by viewModel.courses.collectAsState()
    val priorCGPA by viewModel.priorCGPA.collectAsState()
    val priorCredits by viewModel.priorCredits.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showGradingInfoDialog by remember { mutableStateOf(false) }

    // CGPA Calculation
    val totalCreditsCurrent = courses.sumOf { it.creditHours }
    val totalPointsCurrent = courses.sumOf { course ->
        val gradeObj = BahriaGrade.fromGradeString(course.grade)
        gradeObj.gp * course.creditHours
    }

    val semesterGpa = if (totalCreditsCurrent > 0) totalPointsCurrent / totalCreditsCurrent else 0.0

    // Overall Cumulative CGPA calculation
    val priorG = priorCGPA ?: 0f
    val priorC = priorCredits ?: 0
    val totalCreditsCumulative = priorC + totalCreditsCurrent
    val totalPointsCumulative = (priorG * priorC) + totalPointsCurrent
    val cumulativeCgpa = if (totalCreditsCumulative > 0) totalPointsCumulative / totalCreditsCumulative else 0.0

    var tempPriorCGPA by remember { mutableStateOf("") }
    var tempPriorCredits by remember { mutableStateOf("") }

    // Sync input fields with model
    LaunchedEffect(priorCGPA, priorCredits) {
        if (priorCGPA != null && tempPriorCGPA.isEmpty()) {
            tempPriorCGPA = priorCGPA.toString()
        }
        if (priorCredits != null && tempPriorCredits.isEmpty()) {
            tempPriorCredits = priorCredits.toString()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stat Indicator Panel
            item {
                GpaHeaderCard(
                    semesterGpa = semesterGpa,
                    totalCredits = totalCreditsCurrent,
                    coursesCount = courses.size,
                    onInfoClick = { showGradingInfoDialog = true }
                )
            }

            // CGPA Combined Calculator Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = "CGPA Icon",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Cumulative CGPA Estimator",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Text(
                            text = "Combine your previous GPA context with the current semester to determine overall CGPA.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = tempPriorCGPA,
                                onValueChange = {
                                    tempPriorCGPA = it
                                    val parsed = it.toFloatOrNull()
                                    if (parsed != null && parsed in 0f..4f) {
                                        viewModel.updatePriorCGPA(parsed)
                                    } else if (it.isEmpty()) {
                                        viewModel.updatePriorCGPA(null)
                                    }
                                },
                                label = { Text("Prior CGPA") },
                                placeholder = { Text("e.g. 3.4") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prior_cgpa_field"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                            )

                            OutlinedTextField(
                                value = tempPriorCredits,
                                onValueChange = {
                                    tempPriorCredits = it
                                    val parsed = it.toIntOrNull()
                                    if (parsed != null && parsed >= 0) {
                                        viewModel.updatePriorCredits(parsed)
                                    } else if (it.isEmpty()) {
                                        viewModel.updatePriorCredits(null)
                                    }
                                },
                                label = { Text("Prior Credit Hrs") },
                                placeholder = { Text("e.g. 45") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("prior_credits_field"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                            )
                        }

                        if (priorCGPA != null || priorCredits != null) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f),
                                thickness = 1.dp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Estimated Cumulative CGPA",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Based on $totalCreditsCumulative total credit hours",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = String.format("%.2f", cumulativeCgpa),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.testTag("cumulative_cgpa_text")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Enrolled Subjects List Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Enrolled Courses",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    if (courses.isNotEmpty()) {
                        TextButton(
                            onClick = { viewModel.clearAllCourses() },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Clear All", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clear All")
                        }
                    }
                }
            }

            if (courses.isEmpty()) {
                item {
                    EmptyCoursesCard(onAddClicked = { showAddDialog = true })
                }
            } else {
                items(courses, key = { it.id }) { course ->
                    CourseRowItem(course = course, onDelete = { viewModel.deleteCourse(course) })
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_course_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Course")
        }

        // Popups
        if (showAddDialog) {
            AddCourseDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, credits, grade, marks ->
                    viewModel.addCourse(name, credits, grade, marks)
                    showAddDialog = false
                }
            )
        }

        if (showGradingInfoDialog) {
            GradingReferenceDialog(onDismiss = { showGradingInfoDialog = false })
        }
    }
}

// --------------------------------------------------------------------------------------
// SUB-COMPOSABLES
// --------------------------------------------------------------------------------------

@Composable
fun GpaHeaderCard(
    semesterGpa: Double,
    totalCredits: Int,
    coursesCount: Int,
    onInfoClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "CURRENT SGPA",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = String.format("%.2f", semesterGpa),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("semester_gpa_text")
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Bahria BUIC",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    IconButton(
                        onClick = onInfoClick,
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Grading Guidelines",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // border-t divider
            HorizontalDivider(
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1.5f)) {
                    Text(
                        text = "TOTAL CREDITS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$totalCredits hrs",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                Column(modifier = Modifier.weight(1.5f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = "REGISTERED COURSES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$coursesCount Subject${if (coursesCount == 1) "" else "s"}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyCoursesCard(onAddClicked: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Book,
                    contentDescription = "No courses",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "No subjects added yet",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Add your Bahria University subjects to calculate your instant Semester GPA safely.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Button(
                onClick = onAddClicked,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Course")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Course")
            }
        }
    }
}

@Composable
fun CourseRowItem(course: Course, onDelete: () -> Unit) {
    val gradeObj = BahriaGrade.fromGradeString(course.grade)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("course_item_${course.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = course.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${course.creditHours} Credits",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (course.marks > 0) {
                        Text(
                            text = "${course.marks} Marks",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (gradeObj == BahriaGrade.F) MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = course.grade,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (gradeObj == BahriaGrade.F) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "${gradeObj.gp} GP",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Course")
                }
            }
        }
    }
}

@Composable
fun AddCourseDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, creditHours: Int, grade: String, marks: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var creditHrs by remember { mutableStateOf(3) }
    var inputModeIsMarks by remember { mutableStateOf(true) } // Marks or Grade point directly

    // If Marks Mode
    var marksInput by remember { mutableStateOf("") }

    // If Grade Mode
    var selectedGrade by remember { mutableStateOf(BahriaGrade.A) }
    var expandedGradeDropdown by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("add_course_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Add Course",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Course Name Field
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Course Name") },
                    placeholder = { Text("e.g. Computing Fundamentals") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("course_name_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                // Credit Hours Selector
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Credit Hours",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1, 2, 3, 4).forEach { credits ->
                            val isSelected = creditHrs == credits
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable { creditHrs = credits }
                                    .padding(vertical = 10.dp)
                                    .testTag("credit_hrs_$credits"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$credits",
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Input Modes (Marks vs Direct Letter Grade)
                TabRow(
                    selectedTabIndex = if (inputModeIsMarks) 0 else 1,
                    containerColor = Color.Transparent
                ) {
                    Tab(
                        selected = inputModeIsMarks,
                        onClick = { inputModeIsMarks = true },
                        text = { Text("Enter Marks") }
                    )
                    Tab(
                        selected = !inputModeIsMarks,
                        onClick = { inputModeIsMarks = false },
                        text = { Text("Select Grade") }
                    )
                }

                if (inputModeIsMarks) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(
                            value = marksInput,
                            onValueChange = { marksInput = it },
                            label = { Text("Obtained Marks (0-100)") },
                            placeholder = { Text("e.g. 87") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("marks_input_field"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Preview of calculated Bahria grade
                        val parsedMarks = marksInput.toIntOrNull()
                        if (parsedMarks != null && parsedMarks in 0..100) {
                            val derivedGrade = BahriaGrade.fromMarks(parsedMarks)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Derived Bahria Grade:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${derivedGrade.label} (${derivedGrade.gp} GP)",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                } else {
                    // Direct letter grade selector dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = "${selectedGrade.label} (${selectedGrade.gp} GP)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Academic Letter Grade") },
                            trailingIcon = {
                                IconButton(onClick = { expandedGradeDropdown = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedGradeDropdown = true }
                                .testTag("grade_dropdown_field"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        DropdownMenu(
                            expanded = expandedGradeDropdown,
                            onDismissRequest = { expandedGradeDropdown = false },
                            modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp)
                        ) {
                            BahriaGrade.values().forEach { g ->
                                DropdownMenuItem(
                                    text = { Text("${g.label} (${g.minMarks}-${g.maxMarks} Marks) \u2014 ${g.gp} GP") },
                                    onClick = {
                                        selectedGrade = g
                                        expandedGradeDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val finalGrade: String
                            val finalMarks: Int

                            if (inputModeIsMarks) {
                                val parsed = marksInput.toIntOrNull() ?: 85
                                val validated = parsed.coerceIn(0, 100)
                                finalMarks = validated
                                finalGrade = BahriaGrade.fromMarks(validated).label
                            } else {
                                finalGrade = selectedGrade.label
                                finalMarks = selectedGrade.minMarks // default to lowest mark for that grade bracket
                            }

                            onAdd(
                                name,
                                creditHrs,
                                finalGrade,
                                finalMarks
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("dialog_add_btn")
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}

@Composable
fun GradingReferenceDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bahria Islamabad Grading Model",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Clear, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.heightIn(max = 300.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Percentage Marks", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.5f))
                            Text("Grade", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text("GPA Value", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                        }
                    }

                    items(BahriaGrade.values()) { scale ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${scale.minMarks}\u2013${scale.maxMarks}", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1.5f))
                            Text(scale.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(String.format("%.2f", scale.gp), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("Got it")
                }
            }
        }
    }
}
