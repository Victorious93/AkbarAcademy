package com.victorious.akbaracademy.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.victorious.akbaracademy.learn.LearnAssets
import com.victorious.akbaracademy.learn.LearnContent
import com.victorious.akbaracademy.learn.LearnProgressRepository
import com.victorious.akbaracademy.learn.MedinaAssets
import com.victorious.akbaracademy.learn.MedinaContent
import com.victorious.akbaracademy.learn.Question
import com.victorious.akbaracademy.learn.QuizEngine
import com.victorious.akbaracademy.learn.UnitProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface LearnPage {
    data object Hub : LearnPage
    data class Lesson(val unit: Int) : LearnPage
    data class Quiz(val unit: Int) : LearnPage
    data object MedinaGuide : LearnPage
    data class MedinaTopic(val id: String) : LearnPage
    data object Sadl : LearnPage
}

data class QuizState(
    val unit: Int,
    val questions: List<Question>,
    val index: Int = 0,
    /** Text of the option the learner picked for the current question, or null before answering. */
    val picked: String? = null,
    val correctCount: Int = 0,
    val finished: Boolean = false,
) {
    val current: Question? get() = questions.getOrNull(index)
    val percent: Int get() = QuizEngine.percent(correctCount, questions.size)
}

class LearnViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = LearnProgressRepository(app)

    private val _content = MutableStateFlow<LearnContent?>(null)
    val content: StateFlow<LearnContent?> = _content.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val progress: StateFlow<Map<Int, UnitProgress>> =
        repo.progress.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    private val _medina = MutableStateFlow<MedinaContent?>(null)
    val medina: StateFlow<MedinaContent?> = _medina.asStateFlow()

    private val _medinaError = MutableStateFlow<String?>(null)
    val medinaError: StateFlow<String?> = _medinaError.asStateFlow()

    private val _page = MutableStateFlow<LearnPage>(LearnPage.Hub)
    val page: StateFlow<LearnPage> = _page.asStateFlow()

    private val _quiz = MutableStateFlow<QuizState?>(null)
    val quiz: StateFlow<QuizState?> = _quiz.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                _content.value = LearnAssets.load(getApplication())
            } catch (e: Exception) {
                _error.value = "The lessons could not be read: ${e.message}"
            }
        }
        viewModelScope.launch {
            try {
                _medina.value = MedinaAssets.load(getApplication())
            } catch (e: Exception) {
                _medinaError.value = "The Medina guide could not be read: ${e.message}"
            }
        }
    }

    fun openMedinaGuide() { _page.value = LearnPage.MedinaGuide }
    fun openMedinaTopic(id: String) { _page.value = LearnPage.MedinaTopic(id) }
    fun openSadl() { _page.value = LearnPage.Sadl }

    fun openHub() {
        _page.value = LearnPage.Hub
        _quiz.value = null
    }

    fun openLesson(unit: Int) {
        _page.value = LearnPage.Lesson(unit)
        viewModelScope.launch { repo.markViewed(unit) }
    }

    fun startQuiz(unit: Int) {
        val c = _content.value ?: return
        _quiz.value = QuizState(unit, QuizEngine.draw(c.questions, unit))
        _page.value = LearnPage.Quiz(unit)
    }

    fun pick(optionText: String) {
        val q = _quiz.value ?: return
        if (q.picked != null || q.finished) return
        val right = q.current?.correctText == optionText
        _quiz.value = q.copy(picked = optionText, correctCount = q.correctCount + if (right) 1 else 0)
    }

    fun next() {
        val q = _quiz.value ?: return
        if (q.picked == null) return
        if (q.index + 1 >= q.questions.size) {
            _quiz.value = q.copy(finished = true)
            viewModelScope.launch { repo.recordQuiz(q.unit, q.percent) }
        } else {
            _quiz.value = q.copy(index = q.index + 1, picked = null)
        }
    }

    /** Goes back one step. Returns false when already at the hub, so the system back button can leave the app. */
    fun back(): Boolean = when (_page.value) {
        LearnPage.Hub -> false
        is LearnPage.Lesson -> { openHub(); true }
        is LearnPage.Quiz -> { _page.value = LearnPage.Lesson((_page.value as LearnPage.Quiz).unit); _quiz.value = null; true }
        LearnPage.MedinaGuide -> { openHub(); true }
        is LearnPage.MedinaTopic, LearnPage.Sadl -> { openMedinaGuide(); true }
    }
}
