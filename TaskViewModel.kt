package ir.forsat.app.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ir.forsat.app.data.*
import ir.forsat.app.util.JalaliDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class StepWithTasks(
    val step: ProjectStepEntity,
    val tasks: List<TaskEntity>
) {
    val totalTasks: Int get() = tasks.size
    val completedTasks: Int get() = tasks.count { it.isDone }
    val remainingTasks: Int get() = (totalTasks - completedTasks).coerceAtLeast(0)
    val isAllDone: Boolean get() = totalTasks > 0 && completedTasks == totalTasks
    val progress: Float get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks.toFloat()
}

data class ProjectWithSteps(
    val project: ProjectEntity,
    val steps: List<StepWithTasks>,
    val legacyTasks: List<TaskEntity> = emptyList()
) {
    val allTasks: List<TaskEntity> get() = steps.flatMap { it.tasks } + legacyTasks
    val totalSteps: Int get() = steps.size
    val completedSteps: Int get() = steps.count { it.isAllDone }
    val totalTasks: Int get() = allTasks.size
    val completedTasks: Int get() = allTasks.count { it.isDone }
    val remainingTasks: Int get() = (totalTasks - completedTasks).coerceAtLeast(0)
    val progress: Float get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks.toFloat()
    val progressPercent: Int get() = (progress * 100).toInt()
}

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(
    private val taskDao: TaskDao,
    private val projectDao: ProjectDao,
    private val projectStepDao: ProjectStepDao,
    private val countdownDao: CountdownDao
) : ViewModel() {

    val todayEpoch: Long = LocalDate.now().toEpochDay()

    val todayTasks: StateFlow<List<TaskEntity>> = taskDao
        .getTodayAndOverdueTasks(todayEpoch)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val projectsWithSteps: StateFlow<List<ProjectWithSteps>> = combine(
        projectDao.getAllProjects(),
        projectStepDao.getAllSteps(),
        taskDao.getAllProjectTasks()
    ) { projects, allSteps, allProjectTasks ->
        val stepsByProject = allSteps.groupBy { it.projectId }
        val tasksByProject = allProjectTasks.groupBy { it.projectId }

        projects.map { proj ->
            val projTasks = tasksByProject[proj.id].orEmpty()
            val tasksByStep = projTasks.filter { it.stepId != null }.groupBy { it.stepId }
            val stepItems = stepsByProject[proj.id].orEmpty()
                .sortedBy { it.stepOrder }
                .map { st ->
                    StepWithTasks(
                        step = st,
                        tasks = tasksByStep[st.id].orEmpty().sortedBy { it.stepOrder }
                    )
                }
            val legacy = projTasks.filter { it.stepId == null }.sortedBy { it.stepOrder }
            ProjectWithSteps(
                project = proj,
                steps = stepItems,
                legacyTasks = legacy
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val countdowns: StateFlow<List<CountdownEntity>> = countdownDao
        .getAllCountdowns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDateEpoch = MutableStateFlow(todayEpoch)
    val selectedDateEpoch: StateFlow<Long> = _selectedDateEpoch.asStateFlow()

    private val _visibleMonth = MutableStateFlow(JalaliDate.today().let { it.year to it.month })
    val visibleMonth: StateFlow<Pair<Int, Int>> = _visibleMonth.asStateFlow()

    private val _visibleYear = MutableStateFlow(JalaliDate.today().year)
    val visibleYear: StateFlow<Int> = _visibleYear.asStateFlow()

    val monthTasks: StateFlow<List<TaskEntity>> = _visibleMonth
        .flatMapLatest { (year, month) ->
            val start = JalaliDate(year, month, 1).toEpochDay()
            val end = JalaliDate(year, month, JalaliDate.daysInMonth(year, month)).toEpochDay()
            taskDao.getTasksInRange(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val yearTasks: StateFlow<List<TaskEntity>> = _visibleYear
        .flatMapLatest { year ->
            val start = JalaliDate(year, 1, 1).toEpochDay()
            val end = JalaliDate(year, 12, JalaliDate.daysInMonth(year, 12)).toEpochDay()
            taskDao.getTasksInRange(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedDayTasks: StateFlow<List<TaskEntity>> = _selectedDateEpoch
        .flatMapLatest { epoch -> taskDao.getTasksInRange(epoch, epoch) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectDate(epochDay: Long) {
        _selectedDateEpoch.value = epochDay
        val jDate = JalaliDate.fromEpochDay(epochDay)
        _visibleMonth.value = jDate.year to jDate.month
        _visibleYear.value = jDate.year
    }

    fun selectMonth(year: Int, month: Int) {
        _visibleMonth.value = year to month
        _visibleYear.value = year
        _selectedDateEpoch.value = JalaliDate(year, month, 1).toEpochDay()
    }

    fun shiftMonth(delta: Int) {
        val (y, m) = _visibleMonth.value
        val totalMonths = (y * 12 + (m - 1)) + delta
        val newY = totalMonths / 12
        val newM = (totalMonths % 12) + 1
        _visibleMonth.value = newY to newM
        _visibleYear.value = newY
    }

    fun shiftYear(delta: Int) {
        _visibleYear.value = (_visibleYear.value + delta).coerceIn(1350, 1500)
    }

    fun addTask(
        title: String,
        dateEpoch: Long = todayEpoch,
        timeMinutes: Int? = null,
        durationMinutes: Int = 60,
        colorIndex: Int = 0
    ) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            taskDao.insert(
                TaskEntity(
                    title = clean,
                    dateEpochDay = dateEpoch,
                    timeMinutes = timeMinutes,
                    durationMinutes = durationMinutes,
                    colorIndex = colorIndex,
                    isStepActive = true
                )
            )
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            val nowDone = !task.isDone
            taskDao.update(
                task.copy(
                    isDone = nowDone,
                    completedDateEpoch = if (nowDone) todayEpoch else null
                )
            )
        }
    }

    fun toggleTaskInToday(task: TaskEntity) {
        viewModelScope.launch {
            val showNow = !task.isStepActive
            taskDao.update(
                task.copy(
                    isStepActive = showNow,
                    dateEpochDay = if (showNow) todayEpoch else task.dateEpochDay
                )
            )
        }
    }

    fun postponeTask(taskId: Long, newEpochDay: Long) {
        viewModelScope.launch {
            taskDao.postponeTask(taskId, newEpochDay)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.delete(task)
        }
    }

    fun createProject(
        title: String,
        colorIndex: Int,
        stepTitles: List<String>,
        onCreated: (Long) -> Unit = {}
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val cleanSteps = stepTitles.map { it.trim() }.filter { it.isNotEmpty() }
        viewModelScope.launch {
            val projectId = projectDao.insert(
                ProjectEntity(title = cleanTitle, colorIndex = colorIndex)
            )
            val stepsToCreate = if (cleanSteps.isEmpty()) listOf("گام اول") else cleanSteps
            stepsToCreate.forEachIndexed { idx, stepName ->
                projectStepDao.insert(
                    ProjectStepEntity(
                        projectId = projectId,
                        title = stepName,
                        stepOrder = idx + 1
                    )
                )
            }
            onCreated(projectId)
        }
    }

    fun addStepToProject(projectId: Long, stepTitle: String) {
        val clean = stepTitle.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val existing = projectStepDao.getStepsForProjectOnce(projectId)
            val nextOrder = (existing.maxOfOrNull { it.stepOrder } ?: 0) + 1
            projectStepDao.insert(
                ProjectStepEntity(
                    projectId = projectId,
                    title = clean,
                    stepOrder = nextOrder
                )
            )
        }
    }

    fun deleteStep(step: ProjectStepEntity) {
        viewModelScope.launch {
            taskDao.deleteTasksForStep(step.id)
            projectStepDao.delete(step)
        }
    }

    fun addSubTaskToStep(
        projectId: Long,
        stepId: Long,
        taskTitle: String,
        colorIndex: Int,
        showInToday: Boolean = true
    ) {
        val clean = taskTitle.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val existing = taskDao.getTasksForProjectOnce(projectId).filter { it.stepId == stepId }
            val nextOrder = (existing.maxOfOrNull { it.stepOrder } ?: 0) + 1
            taskDao.insert(
                TaskEntity(
                    title = clean,
                    dateEpochDay = todayEpoch,
                    colorIndex = colorIndex,
                    projectId = projectId,
                    stepId = stepId,
                    stepOrder = nextOrder,
                    isStepActive = showInToday
                )
            )
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            taskDao.deleteTasksForProject(project.id)
            projectStepDao.deleteStepsByProject(project.id)
            projectDao.delete(project)
        }
    }

    fun addCountdown(title: String, jalaliDate: JalaliDate, isAnnual: Boolean) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            countdownDao.insert(
                CountdownEntity(
                    title = clean,
                    targetEpochDay = jalaliDate.toEpochDay(),
                    isAnnualJalali = isAnnual
                )
            )
        }
    }

    fun deleteCountdown(item: CountdownEntity) {
        viewModelScope.launch {
            countdownDao.delete(item)
        }
    }

    fun nextSaturdayEpoch(): Long =
        LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.SATURDAY)).toEpochDay()

    class Factory(
        private val taskDao: TaskDao,
        private val projectDao: ProjectDao,
        private val projectStepDao: ProjectStepDao,
        private val countdownDao: CountdownDao
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TaskViewModel(taskDao, projectDao, projectStepDao, countdownDao) as T
    }
}
