package com.example.psysupport.data.exercises

/** Ответы на шаги упражнения: ключ -> список значений (для одиночных полей один элемент). */
typealias Answers = Map<String, List<String>>

fun Answers.text(key: String): String = this[key]?.firstOrNull().orEmpty()
fun Answers.list(key: String): List<String> = this[key].orEmpty()

/** Метка «Другое» в списке выбранных вариантов; сам текст лежит в ключе «<шаг>.other». */
const val OTHER_MARK = "@other"

enum class RunStatus { DONE, SKIPPED }

enum class FieldType { TEXT, SCALE }

/** Цветовой тон карточки упражнения (сами цвета подбирает интерфейс). */
enum class Tone { LAV, MINT, SAND, GREEN }

/** Как показывать итог упражнения. */
enum class SummaryKind { TWO_LISTS, COMPASS, BARRIERS, EXPERIMENT, THOUGHT_CARDS, CHAIN }

/** Одно прохождение (или отказ) от упражнения. */
data class ExerciseRun(
    val id: Long,
    val exerciseId: String,
    val status: RunStatus,
    val answers: Answers = emptyMap(),
    val skipReason: String = "",
    val skipComment: String = "",
    val moodAfter: Int? = null,   // 1..5, спрашиваем после упражнения
    val noteAfter: String = "",
    val timestamp: Long
)

val SkipReasons = listOf("Нет сил", "Нет времени", "Не понимаю задание", "Плохо себя чувствую", "Другое")

val Weekdays = listOf(
    "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"
)

/** Поле на экране шага: текст или шкала 0..10. */
data class FieldDef(
    val key: String,
    val label: String,
    val placeholder: String = "",
    val type: FieldType = FieldType.TEXT,
    val required: Boolean = false,
    /** Подсказки-чипы подставляются в первое пустое поле с accepts = true. */
    val accepts: Boolean = false
)

data class ChoiceOption(val text: String, val sensitive: Boolean = false)

/**
 * Шаг упражнения. Если задан [repeatOver], шаг повторяется для каждого элемента списка-ответа
 * с таким ключом, а «{item}» в заголовке заменяется на этот элемент.
 */
sealed class Step {
    abstract val id: String
    abstract val title: String
    abstract val hint: String
    abstract val repeatOver: String?

    /** Короткий список записей (до [max] штук) с подсказками-чипами. */
    data class Entries(
        override val id: String,
        override val title: String,
        override val hint: String = "",
        val placeholder: String = "",
        val suggestions: List<String> = emptyList(),
        val min: Int = 1,
        val max: Int = 6,
        override val repeatOver: String? = null
    ) : Step()

    /** Несколько полей на одном экране. */
    data class Fields(
        override val id: String,
        override val title: String,
        override val hint: String = "",
        val fields: List<FieldDef>,
        val suggestions: List<String> = emptyList(),
        val shuffleLabel: String? = null,
        override val repeatOver: String? = null
    ) : Step()

    /** Выбор из вариантов. */
    data class Choose(
        override val id: String,
        override val title: String,
        override val hint: String = "",
        val options: List<ChoiceOption>,
        val single: Boolean = false,
        val required: Boolean = true,
        val otherLabel: String? = null,
        val preselectToday: Boolean = false,
        override val repeatOver: String? = null
    ) : Step()

    /** Последний экран: итог упражнения. */
    data class Summary(
        override val id: String = "summary",
        override val title: String,
        override val hint: String = "",
        override val repeatOver: String? = null
    ) : Step()
}

data class Exercise(
    val id: String,
    val title: String,
    val kind: String,
    val minutes: Int,
    val glyph: String,
    val tone: Tone,
    val intro: String,
    val steps: List<Step>,
    val summary: SummaryKind
) {
    val meta: String get() = "$kind · $minutes мин"
}

/** Шаги с учётом повторов: для «{item}»-шагов создаётся по копии на каждый элемент списка. */
fun Exercise.expandedSteps(answers: Answers): List<Step> = steps.flatMap { step ->
    val source = step.repeatOver
    if (source == null) {
        listOf(step)
    } else {
        answers.list(source).mapIndexed { i, item -> step.forItem(i, item) }
    }
}

private fun Step.forItem(i: Int, item: String): Step = when (this) {
    is Step.Entries -> copy(id = "$id#$i", title = title.replace("{item}", item), repeatOver = null)
    is Step.Fields -> copy(id = "$id#$i", title = title.replace("{item}", item), repeatOver = null)
    is Step.Choose -> copy(id = "$id#$i", title = title.replace("{item}", item), repeatOver = null)
    is Step.Summary -> this
}

/** Ключ ответа для поля [field] на шаге [step]. */
fun fieldKey(step: Step, field: FieldDef): String = "${step.id}.${field.key}"

/** Шаг заполнен настолько, чтобы идти дальше. */
fun isStepComplete(step: Step, answers: Answers): Boolean = when (step) {
    is Step.Entries -> answers.list(step.id).size >= step.min
    is Step.Fields -> step.fields.all { f ->
        !f.required || answers.text(fieldKey(step, f)).isNotBlank()
    }
    is Step.Choose -> !step.required || answers.list(step.id).any {
        it != OTHER_MARK || answers.text("${step.id}.other").isNotBlank()
    }
    is Step.Summary -> true
}
