package com.example.schday.ui.screens.edit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.core.graphics.toColorInt
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.schday.data.DataRepository
import com.example.schday.data.entity.Course
import com.example.schday.data.entity.ScheduleSlot
import com.example.schday.R
import com.example.schday.theme.GlowTheme
import com.example.schday.theme.MorandiColors
import com.example.schday.theme.getContrastingTextColor
import com.example.schday.theme.paperTexture
import com.example.schday.utils.DateUtils
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

data class SlotInput(
    val id: Int = 0,
    val dayOfWeek: Int = 1,
    val startPeriod: Int = 1,
    val endPeriod: Int = 2,
    val classroom: String = "",
    val activeWeeks: Set<Int> = (1..20).toSet()
)

/**
 * Pure logic for the period-range picker: given the current [currentStart]..[currentEnd] range
 * and the [tapped] period, returns the next range. Tapping outside extends toward the nearer
 * boundary; tapping a boundary shrinks inward; tapping strictly inside re-anchors to that
 * single period; tapping the only selected period is a no-op. Extracted so the state machine
 * is fully unit-testable.
 */
internal fun nextPeriodRange(currentStart: Int, currentEnd: Int, tapped: Int): Pair<Int, Int> = when {
    tapped < currentStart -> tapped to currentEnd
    tapped > currentEnd -> currentStart to tapped
    currentStart == currentEnd -> tapped to tapped
    tapped == currentStart -> (currentStart + 1) to currentEnd
    tapped == currentEnd -> currentStart to (currentEnd - 1)
    else -> tapped to tapped
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCourseScreen(
    repository: DataRepository,
    courseId: Int?,
    appTheme: GlowTheme,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val borderStroke = when (appTheme) {
        GlowTheme.AMOLED_POP -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        GlowTheme.DEEP_CHARCOAL -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        GlowTheme.VINTAGE_LIBRARY -> BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
        GlowTheme.ACADEMIC_SERENITY -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    }
    val currentSemester by repository.getCurrentSemester().collectAsStateWithLifecycle(initialValue = null)
    val totalWeeks = (currentSemester?.totalWeeks ?: 20).coerceIn(1, 20)

    // Load course if editing
    val courseFlow = remember(courseId) {
        if (courseId != null) repository.getCourseById(courseId)
        else flowOf(null)
    }
    val courseData by courseFlow.collectAsStateWithLifecycle(initialValue = null)

    // Form fields
    var name by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("") }
    var colorHex by remember { mutableStateOf(MorandiColors.first()) }
    var slots by remember { mutableStateOf(listOf(SlotInput())) }

    // Flag to ensure we only load data once from database
    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(courseData) {
        val data = courseData
        if (data != null && !isLoaded) {
            name = data.course.name
            teacher = data.course.teacher
            colorHex = data.course.colorHex
            slots = data.slots.map { slot ->
                SlotInput(
                    id = slot.id,
                    dayOfWeek = slot.dayOfWeek,
                    startPeriod = slot.startPeriod,
                    endPeriod = slot.endPeriod,
                    classroom = slot.classroom,
                    activeWeeks = DateUtils.parseActiveWeeks(slot.activeWeeks).toSet()
                )
            }
            if (slots.isEmpty()) {
                slots = listOf(SlotInput())
            }
            isLoaded = true
        }
    }

    // Dialog state for week selector
    var editingSlotIndex by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (courseId == null) stringResource(R.string.edit_add_course) else stringResource(R.string.edit_edit_course), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.edit_navigate_back))
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (name.isBlank()) {
                                return@IconButton
                            }
                            val semId = currentSemester?.id ?: return@IconButton
                            coroutineScope.launch {
                                val course = Course(
                                    id = courseId ?: 0,
                                    semesterId = semId,
                                    name = name,
                                    teacher = teacher,
                                    colorHex = colorHex
                                )
                                val dbSlots = slots.map { s ->
                                    ScheduleSlot(
                                        id = s.id,
                                        courseId = courseId ?: 0,
                                        dayOfWeek = s.dayOfWeek,
                                        startPeriod = s.startPeriod,
                                        endPeriod = s.endPeriod,
                                        classroom = s.classroom,
                                        activeWeeks = s.activeWeeks.sorted().joinToString(",")
                                    )
                                }
                                repository.saveCourseWithSlots(course, dbSlots)
                                onBack()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = stringResource(R.string.edit_save), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // 1. Basic Info
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .paperTexture(appTheme),
                shape = MaterialTheme.shapes.large,
                border = borderStroke,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(stringResource(R.string.edit_basic_info), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(R.string.edit_course_name_required)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )

                    OutlinedTextField(
                        value = teacher,
                        onValueChange = { teacher = it },
                        label = { Text(stringResource(R.string.edit_teacher)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium
                    )
                }
            }

            // 2. Color Selection
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .paperTexture(appTheme),
                shape = MaterialTheme.shapes.large,
                border = borderStroke,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(stringResource(R.string.edit_card_color), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MorandiColors.forEach { hex ->
                            val color = Color(hex.toColorInt())
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { colorHex = hex }
                                    .let {
                                        if (colorHex == hex) {
                                            it.border(BorderStroke(3.dp, MaterialTheme.colorScheme.primary), CircleShape)
                                        } else {
                                            it
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (colorHex == hex) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = getContrastingTextColor(hex, isSystemInDarkTheme()),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Time Slots Builder
            Text(stringResource(R.string.edit_time_and_classroom), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            slots.forEachIndexed { index, slot ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .paperTexture(appTheme),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    border = borderStroke
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(stringResource(R.string.edit_time_slot_label, index + 1), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            
                            if (slots.size > 1) {
                                IconButton(onClick = { slots = slots.filterIndexed { i, _ -> i != index } }) {
                                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.edit_delete_time_slot), tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        // Day of Week selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            (1..7).forEach { day ->
                                val isSelected = slot.dayOfWeek == day
                                Button(
                                    onClick = { 
                                        slots = slots.mapIndexed { i, s -> 
                                            if (i == index) s.copy(dayOfWeek = day) else s 
                                        } 
                                    },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 2.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text(DateUtils.getDayName(LocalContext.current, day), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Inline Horizontal Period Wheel
                        Text(stringResource(R.string.edit_period_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            (1..12).forEach { p ->
                                val isStart = p == slot.startPeriod
                                val isEnd = p == slot.endPeriod
                                val isInRange = p in slot.startPeriod..slot.endPeriod
                                
                                val containerCol = when {
                                    isStart || isEnd -> MaterialTheme.colorScheme.primary
                                    isInRange -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                val contentCol = when {
                                    isStart || isEnd -> MaterialTheme.colorScheme.onPrimary
                                    isInRange -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .size(height = 54.dp, width = 50.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(containerCol)
                                        .border(
                                            BorderStroke(
                                                width = if (isStart || isEnd) 2.dp else 1.dp,
                                                color = if (isInRange) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            MaterialTheme.shapes.medium
                                        )
                                        .clickable {
                                            val (ns, ne) = nextPeriodRange(slot.startPeriod, slot.endPeriod, p)
                                            slots = slots.mapIndexed { i, s ->
                                                if (i == index) s.copy(startPeriod = ns, endPeriod = ne) else s
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "$p", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = contentCol)
                                        Text(text = stringResource(R.string.edit_period_unit), fontSize = 9.sp, color = contentCol.copy(alpha = 0.7f))
                                    }
                                }
                            }
                        }

                        // Classroom TextField
                        OutlinedTextField(
                            value = slot.classroom,
                            onValueChange = { text ->
                                slots = slots.mapIndexed { i, s ->
                                    if (i == index) s.copy(classroom = text) else s
                                }
                            },
                            label = { Text(stringResource(R.string.edit_classroom_field)) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium
                        )

                        // Active Weeks trigger
                        OutlinedButton(
                            onClick = { editingSlotIndex = index },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            val activeWeeksCount = slot.activeWeeks.size
                            Text(
                                if (activeWeeksCount >= totalWeeks) stringResource(R.string.edit_weeks_all_selected)
                                else stringResource(R.string.edit_weeks_partial, activeWeeksCount)
                            )
                        }
                    }
                }
            }

            // Button to add another time slot
            Button(
                onClick = { slots = slots + SlotInput() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(stringResource(R.string.edit_add_time_slot), fontWeight = FontWeight.Bold)
            }

            // Delete Course Button (if editing)
            if (courseId != null && courseData != null) {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            courseData?.course?.let { repository.deleteCourse(it) }
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(stringResource(R.string.edit_delete_course), fontWeight = FontWeight.Bold)
                }
            } else {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // Week selector Dialog with 3D flip card selection animation
    if (editingSlotIndex != null) {
        val index = editingSlotIndex!!
        val slot = slots[index]
        var tempWeeks by remember(slot) { mutableStateOf(slot.activeWeeks) }

        AlertDialog(
            onDismissRequest = { editingSlotIndex = null },
            title = { Text(stringResource(R.string.edit_select_weeks), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Quick Preset Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { tempWeeks = (1..totalWeeks).toSet() },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(stringResource(R.string.edit_select_all), fontSize = 11.sp)
                        }
                        Button(
                            onClick = { tempWeeks = (1..totalWeeks).filter { it % 2 != 0 }.toSet() },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(stringResource(R.string.edit_odd_weeks), fontSize = 11.sp)
                        }
                        Button(
                            onClick = { tempWeeks = (1..totalWeeks).filter { it % 2 == 0 }.toSet() },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(stringResource(R.string.edit_even_weeks), fontSize = 11.sp)
                        }
                        Button(
                            onClick = { tempWeeks = emptySet() },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(stringResource(R.string.edit_clear), fontSize = 11.sp)
                        }
                    }

                    // 4x5 3D flip card grid for weeks 1..20
                    val density = LocalDensity.current.density
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (row in 0 until 5) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                              ) {
                                  for (col in 1..4) {
                                      val week = row * 4 + col
                                      val isChecked = tempWeeks.contains(week)
                                      
                                      // 3D rotation and scale animations
                                      val rotationY by animateFloatAsState(
                                          targetValue = if (isChecked) 180f else 0f,
                                          animationSpec = tween(durationMillis = 400)
                                      )
                                      val scale by animateFloatAsState(
                                          targetValue = if (isChecked) 1.06f else 0.94f,
                                          animationSpec = tween(durationMillis = 200)
                                      )
                                      
                                      Card(
                                          modifier = Modifier
                                              .weight(1f)
                                              .graphicsLayer {
                                                  this.rotationY = rotationY
                                                  this.scaleX = scale
                                                  this.scaleY = scale
                                                  // A generous camera distance keeps the 180° flip
                                                  // clean instead of fisheye-distorted.
                                                  this.cameraDistance = density * 1000f
                                              }
                                              .clickable {
                                                  tempWeeks = if (isChecked) tempWeeks - week else tempWeeks + week
                                              },
                                          colors = CardDefaults.cardColors(
                                              containerColor = if (rotationY > 90f) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                          ),
                                          shape = MaterialTheme.shapes.small,
                                          border = BorderStroke(
                                              width = 1.dp,
                                              color = if (rotationY > 90f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                          )
                                      ) {
                                          Box(
                                              modifier = Modifier
                                                  .fillMaxWidth()
                                                  .padding(vertical = 12.dp)
                                                  .graphicsLayer {
                                                      if (rotationY > 90f) {
                                                          this.rotationY = 180f
                                                      }
                                                  },
                                              contentAlignment = Alignment.Center
                                          ) {
                                              Text(
                                                  text = stringResource(R.string.edit_week_unit, week),
                                                  textAlign = TextAlign.Center,
                                                  fontSize = 11.sp,
                                                  fontWeight = if (isChecked) FontWeight.Black else FontWeight.Normal,
                                                  color = if (isChecked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                              )
                                          }
                                      }
                                  }
                              }
                          }
                      }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        slots = slots.mapIndexed { i, s ->
                            if (i == index) s.copy(activeWeeks = tempWeeks) else s
                        }
                        editingSlotIndex = null
                    }
                ) {
                    Text(stringResource(R.string.confirm), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSlotIndex = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
